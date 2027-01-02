package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.cookie;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/** Sign-up, login and logout through the real security settings. Changes are rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "electra.auth.invite-code=let-me-in")
@AutoConfigureMockMvc
@Transactional
class AccountTests {

	private static final String PASSWORD = "a long password";

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JsonMapper json;

	@Test
	void registerLogInAndLogOut() throws Exception {
		register("let-me-in", "Adi@example.com", PASSWORD).andExpect(status().isCreated());

		MockHttpSession session = new MockHttpSession();
		logIn(session, "adi@EXAMPLE.com", PASSWORD).andExpect(status().isNoContent());
		mvc.perform(get("/api/auth/me").session(session))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.displayName").value("Adi"))
			.andExpect(jsonPath("$.length()").value(2));

		mvc.perform(post("/api/auth/logout").session(session).with(csrf())).andExpect(status().isNoContent());
		assertThat(session.isInvalid()).isTrue();
	}

	@Test
	void onlyTheFirstAccountIsAnAdmin() throws Exception {
		register("let-me-in", "first@example.com", PASSWORD).andExpect(status().isCreated());
		register("let-me-in", "second@example.com", PASSWORD).andExpect(status().isCreated());

		assertThat(role("first@example.com")).isEqualTo("admin");
		assertThat(role("second@example.com")).isEqualTo("user");
	}

	@Test
	void thePasswordIsStoredAsAHash() throws Exception {
		register("let-me-in", "adi@example.com", PASSWORD);

		assertThat(jdbc.queryForObject("SELECT password_hash FROM users WHERE email = 'adi@example.com'", String.class))
			.startsWith("$2a$")
			.doesNotContain(PASSWORD);
	}

	@Test
	void refusesAWrongInviteCode() throws Exception {
		register("guess", "adi@example.com", PASSWORD).andExpect(status().isForbidden());
	}

	@Test
	void refusesAnEmailThatIsTaken() throws Exception {
		register("let-me-in", "adi@example.com", PASSWORD).andExpect(status().isCreated());
		register("let-me-in", "ADI@example.com", PASSWORD).andExpect(status().isConflict());
	}

	@ParameterizedTest
	@CsvSource({ "not-an-email, a long password", "adi@example.com, short",
			// 26 letters, but 78 bytes: BCrypt would ignore the end.
			"adi@example.com, €€€€€€€€€€€€€€€€€€€€€€€€€€" })
	void refusesABadEmailOrPassword(String email, String password) throws Exception {
		register("let-me-in", email, password).andExpect(status().isBadRequest());
	}

	@Test
	void aWrongPasswordAndAnUnknownEmailLookTheSame() throws Exception {
		register("let-me-in", "adi@example.com", PASSWORD);

		String wrongPassword = logIn(new MockHttpSession(), "adi@example.com", "wrong password")
			.andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
		String unknownEmail = logIn(new MockHttpSession(), "nobody@example.com", PASSWORD)
			.andExpect(status().isUnauthorized()).andReturn().getResponse().getContentAsString();
		assertThat(wrongPassword).isEqualTo(unknownEmail);
	}

	@Test
	void nobodyCanLogInAsTheBuiltInAccount() throws Exception {
		logIn(new MockHttpSession(), "starter-projects@electra.invalid", "!").andExpect(status().isUnauthorized());
	}

	@ParameterizedTest
	@ValueSource(strings = { "/api/auth/me", "/api/parts?q=led", "/api/part-families/1", "/api/my/parts",
			"/api/my/projects", "/api/my/buildable", "/api/admin/part-suggestions" })
	void everythingElseNeedsALogin(String url) throws Exception {
		mvc.perform(get(url)).andExpect(status().isUnauthorized());
	}

	@Test
	void aChangeWithoutTheTokenIsRefused() throws Exception {
		mvc.perform(post("/api/auth/logout")).andExpect(status().isForbidden());
	}

	@Test
	void theTokenCookieIsSentBeforeLogin() throws Exception {
		mvc.perform(get("/api/auth/me")).andExpect(cookie().exists("XSRF-TOKEN"));
	}

	private ResultActions register(String inviteCode, String email, String password) throws Exception {
		return mvc.perform(post("/api/auth/register").with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content(json.writeValueAsString(
					Map.of("inviteCode", inviteCode, "email", email, "password", password, "displayName", "Adi"))));
	}

	private ResultActions logIn(MockHttpSession session, String email, String password) throws Exception {
		return mvc.perform(post("/api/auth/login").session(session)
			.with(csrf())
			.param("email", email)
			.param("password", password));
	}

	private String role(String email) {
		return jdbc.queryForObject("SELECT role FROM users WHERE email = ?", String.class, email);
	}

}
