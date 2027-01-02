package io.github.ihyadi.electra;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Map;

import io.github.ihyadi.electra.auth.AccountUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.transaction.annotation.Transactional;

import tools.jackson.databind.json.JsonMapper;

/** Changes are rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PartSuggestionTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JsonMapper json;

	private AccountUser adi;

	private AccountUser admin;

	@BeforeEach
	void addAccounts() {
		adi = TestAccounts.user(jdbc, "Adi");
		admin = TestAccounts.admin(jdbc, "Boss");
	}

	@Test
	void aSuggestedPartIsFoundOnlyAfterApproval() throws Exception {
		suggest("zx81 gizmo").andExpect(status().isCreated());
		search("gizmo").andExpect(jsonPath("$.parts", empty()));

		approve(waitingId(), "ZX81 Gizmo").andExpect(status().isNoContent());

		search("gizmo").andExpect(jsonPath("$.parts[*].name", contains("ZX81 Gizmo")));
		waiting().andExpect(jsonPath("$.suggestions", empty()));
	}

	@Test
	void linkingMakesTheNameFindAPartThatExists() throws Exception {
		suggest("blinkenlicht");
		long led = jdbc.queryForObject("SELECT id FROM part_types WHERE name = 'LED'", Long.class);

		decide(admin, waitingId(), "link", Map.of("partId", led)).andExpect(status().isNoContent());

		search("blinkenlicht").andExpect(jsonPath("$.parts[*].name", contains("LED")));
	}

	@Test
	void aRejectedPartNeverAppears() throws Exception {
		suggest("zx81 gizmo");
		long id = waitingId();

		decide(admin, id, "reject", Map.of()).andExpect(status().isNoContent());

		search("gizmo").andExpect(jsonPath("$.parts", empty()));
		approve(id, "ZX81 Gizmo").andExpect(status().isNotFound());
	}

	@Test
	void anApprovalCannotCreateADuplicatePart() throws Exception {
		suggest("zx81 gizmo");
		long id = waitingId();

		approve(id, "led").andExpect(status().isConflict());

		waiting().andExpect(jsonPath("$.suggestions[*].name", hasItem("zx81 gizmo")));
	}

	@ParameterizedTest
	@ValueSource(strings = { "led", "NEOPIXEL" })
	void refusesAPartThatIsKnownByThatName(String name) throws Exception {
		suggest(name).andExpect(status().isConflict());
	}

	@Test
	void refusesTheSameSuggestionTwice() throws Exception {
		suggest("zx81 gizmo").andExpect(status().isCreated());
		suggest("ZX81 Gizmo").andExpect(status().isConflict());
	}

	@Test
	void aNormalUserCannotDecide() throws Exception {
		suggest("zx81 gizmo");
		long id = waitingId();

		mvc.perform(get("/api/admin/part-suggestions").with(user(adi))).andExpect(status().isForbidden());
		for (String decision : new String[] { "approve", "link", "reject" }) {
			decide(adi, id, decision, Map.of()).andExpect(status().isForbidden());
		}
		waiting().andExpect(jsonPath("$.suggestions.length()").value(1));
	}

	private ResultActions suggest(String name) throws Exception {
		return send(adi, "/api/part-suggestions", Map.of("name", name, "note", ""));
	}

	private ResultActions approve(long id, String name) throws Exception {
		return decide(admin, id, "approve", Map.of("name", name, "category", "Modules", "description", ""));
	}

	private ResultActions decide(AccountUser who, long id, String decision, Map<String, ?> body) throws Exception {
		return send(who, "/api/admin/part-suggestions/" + id + "/" + decision, body);
	}

	private ResultActions send(AccountUser who, String url, Map<String, ?> body) throws Exception {
		return mvc.perform(post(url).with(user(who))
			.with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content(json.writeValueAsString(body)));
	}

	private ResultActions waiting() throws Exception {
		return mvc.perform(get("/api/admin/part-suggestions").with(user(admin))).andExpect(status().isOk());
	}

	private ResultActions search(String text) throws Exception {
		return mvc.perform(get("/api/parts").param("q", text).with(user(adi))).andExpect(status().isOk());
	}

	private long waitingId() {
		return jdbc.queryForObject("SELECT id FROM part_suggestions WHERE status = 'pending'", Long.class);
	}

}
