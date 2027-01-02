package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.Map;

import io.github.ihyadi.electra.auth.AccountUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

/** "What should I build next?" Changes are rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class BuildableTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	private AccountUser adi;

	private AccountUser bea;

	@BeforeEach
	void addAccounts() {
		adi = TestAccounts.user(jdbc, "Adi");
		bea = TestAccounts.user(jdbc, "Bea");
	}

	@Test
	void everythingOwnedMeansBuildableAndComesFirst() throws Exception {
		own(adi, "Arduino Uno", 1);
		own(adi, "LED", 1);
		own(adi, "Resistor 220 ohm", 1);

		assertThat(missing(adi, "Blinking LED")).isEmpty();
		assertThat(JsonPath.<String>read(answer(adi), "$[0].title")).isEqualTo("Blinking LED");
	}

	@Test
	void tooFewOfAPartCountsAsShort() throws Exception {
		own(adi, "Arduino Uno", 1);
		own(adi, "LED", 2);
		own(adi, "Resistor 220 ohm", 3);

		assertThat(missing(adi, "Traffic light")).containsExactly("LED 2/3");
	}

	@Test
	void aPartThatIsNotOwnedCountsAsZero() throws Exception {
		own(adi, "Arduino Uno", 1);
		own(adi, "LED", 1);

		assertThat(missing(adi, "Blinking LED")).containsExactly("Resistor 220 ohm 0/1");
	}

	@Test
	void leavesOutProjectsThatAreShortOfMore() throws Exception {
		assertThat(missing(adi, "Blinking LED")).isNull();
		assertThat(missing(adi, "Check the room temperature from your phone")).hasSize(2);
	}

	@Test
	void leavesOutProjectsWithoutParts() throws Exception {
		addProject(adi, "Just an idea");

		assertThat(missing(adi, "Just an idea")).isNull();
	}

	@Test
	void ignoresOtherPeoplesPartsAndProjects() throws Exception {
		own(bea, "ESP32 DevKit", 1);
		own(bea, "DHT11 sensor", 1);
		long secret = addProject(bea, "Secret project");
		jdbc.update("INSERT INTO project_parts SELECT ?, id, 1 FROM part_types WHERE name = 'LED'", secret);

		assertThat(missing(adi, "Check the room temperature from your phone")).hasSize(2);
		assertThat(missing(adi, "Secret project")).isNull();
		assertThat(missing(bea, "Secret project")).containsExactly("LED 0/1");
	}

	/** What the user is short of, such as "LED 2/3", or null when the project is not suggested. */
	private List<String> missing(AccountUser who, String title) throws Exception {
		List<Map<String, Object>> found = JsonPath.read(answer(who), "$[?(@.title == '" + title + "')]");
		if (found.isEmpty()) {
			return null;
		}
		List<Map<String, Object>> missing = JsonPath.read(found.getFirst(), "$.missing");
		return missing.stream()
			.map(part -> part.get("name") + " " + part.get("owned") + "/" + part.get("needed"))
			.toList();
	}

	private String answer(AccountUser who) throws Exception {
		return mvc.perform(get("/api/my/buildable").with(user(who)))
			.andExpect(status().isOk())
			.andReturn()
			.getResponse()
			.getContentAsString();
	}

	private void own(AccountUser who, String part, int quantity) {
		jdbc.update("INSERT INTO user_parts SELECT ?, id, ? FROM part_types WHERE name = ?", who.getId(), quantity,
				part);
	}

	private long addProject(AccountUser who, String title) {
		return jdbc.queryForObject("INSERT INTO projects (owner_id, title, description) VALUES (?, ?, '') RETURNING id",
				Long.class, who.getId(), title);
	}

}
