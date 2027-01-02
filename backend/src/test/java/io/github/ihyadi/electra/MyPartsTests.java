package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.empty;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

/** Changes are rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MyPartsTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	private AccountUser adi;

	private AccountUser bea;

	private long led;

	@BeforeEach
	void addAccounts() {
		adi = TestAccounts.user(jdbc, "Adi");
		bea = TestAccounts.user(jdbc, "Bea");
		led = jdbc.queryForObject("SELECT id FROM part_types WHERE name = 'LED'", Long.class);
	}

	@Test
	void savesChangesAndRemovesAPart() throws Exception {
		save(adi, led, 5).andExpect(status().isNoContent());
		save(adi, led, 7).andExpect(status().isNoContent());

		list(adi).andExpect(jsonPath("$.length()").value(1))
			.andExpect(jsonPath("$[0].part.name").value("LED"))
			.andExpect(jsonPath("$[0].quantity").value(7));

		mvc.perform(delete("/api/my/parts/" + led).with(user(adi)).with(csrf())).andExpect(status().isNoContent());
		list(adi).andExpect(jsonPath("$", empty()));
	}

	@Test
	void nobodyCanSeeOrChangeSomeoneElsesParts() throws Exception {
		save(adi, led, 5);

		list(bea).andExpect(jsonPath("$", empty()));
		save(bea, led, 99);
		mvc.perform(delete("/api/my/parts/" + led).with(user(bea)).with(csrf()));

		list(adi).andExpect(jsonPath("$[0].quantity").value(5));
		assertThat(jdbc.queryForObject("SELECT count(*) FROM user_parts WHERE user_id = ?", Long.class, bea.getId()))
			.isZero();
	}

	@ParameterizedTest
	@ValueSource(ints = { 0, -1, 1000 })
	void refusesAnImpossibleQuantity(int quantity) throws Exception {
		save(adi, led, quantity).andExpect(status().isBadRequest());
	}

	@Test
	void refusesAnUnknownPart() throws Exception {
		save(adi, 999999, 1).andExpect(status().isNotFound());
	}

	private ResultActions save(AccountUser who, long partId, int quantity) throws Exception {
		return mvc.perform(put("/api/my/parts/" + partId).with(user(who))
			.with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"quantity\": " + quantity + "}"));
	}

	private ResultActions list(AccountUser who) throws Exception {
		return mvc.perform(get("/api/my/parts").with(user(who))).andExpect(status().isOk());
	}

}
