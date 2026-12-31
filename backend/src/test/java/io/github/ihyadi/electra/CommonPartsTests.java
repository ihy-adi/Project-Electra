package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

/** Checks the parts that every new database starts with. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
class CommonPartsTests {

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void typingLeFindsLedAndLeadWire() {
		assertThat(names("SELECT name FROM part_types WHERE lower(name) LIKE 'le%'")).contains("LED", "Lead wire");
	}

	@Test
	void misspelledLedIsFound() {
		assertThat(names("SELECT name FROM part_types WHERE lower(name) % 'ledd'")).contains("LED");
	}

	@Test
	void espAsksWhichOne() {
		assertThat(names("""
				SELECT t.name FROM part_types t JOIN part_families f ON f.id = t.family_id
				WHERE f.name = 'ESP boards'"""))
			.containsExactlyInAnyOrder("ESP32 DevKit", "ESP32-CAM", "ESP8266 NodeMCU");
	}

	@Test
	void everyFamilyOffersAChoice() {
		assertThat(names("""
				SELECT f.name FROM part_families f LEFT JOIN part_types t ON t.family_id = f.id
				GROUP BY f.id HAVING count(t.id) < 2"""))
			.isEmpty();
	}

	private List<String> names(String sql) {
		return jdbc.queryForList(sql, String.class);
	}

}
