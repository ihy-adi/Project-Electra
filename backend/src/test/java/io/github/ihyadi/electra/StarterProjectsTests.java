package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Checks the project tables and the projects every new database starts with. Changes are rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class StarterProjectsTests {

	private static final String PLANT_PROJECT = "SELECT id FROM projects WHERE title = 'Automatic plant watering system'";

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void thereAreEnoughProjectsToSearch() {
		assertThat(jdbc.queryForObject("SELECT count(*) FROM projects", Integer.class)).isBetween(20, 40);
	}

	@Test
	void everyProjectNeedsAtLeastTwoParts() {
		assertThat(jdbc.queryForList("""
				SELECT p.title FROM projects p LEFT JOIN project_parts n ON n.project_id = p.id
				GROUP BY p.id HAVING count(n.part_type_id) < 2""", String.class))
			.isEmpty();
	}

	@Test
	void aProjectListsItsPartsAndQuantities() {
		List<String> parts = jdbc.queryForList("""
				SELECT n.quantity || ' x ' || t.name FROM project_parts n
				JOIN part_types t ON t.id = n.part_type_id
				WHERE n.project_id = (%s)""".formatted(PLANT_PROJECT), String.class);

		assertThat(parts).containsExactlyInAnyOrder("1 x Arduino Uno", "1 x Soil moisture sensor", "1 x Relay module 5V",
				"1 x Water pump 5V", "3 x AA battery");
	}

	@Test
	void deletingAProjectDeletesItsPartsList() {
		Long id = jdbc.queryForObject(PLANT_PROJECT, Long.class);

		jdbc.update("DELETE FROM projects WHERE id = ?", id);

		assertThat(jdbc.queryForObject("SELECT count(*) FROM project_parts WHERE project_id = ?", Integer.class, id))
			.isZero();
	}

	@Test
	void aPartThatAProjectUsesCannotBeDeleted() {
		assertThatThrownBy(() -> jdbc.update("DELETE FROM part_types WHERE name = 'Water pump 5V'"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void quantityMustBeAboveZero() {
		assertThatThrownBy(() -> jdbc.update("UPDATE project_parts SET quantity = 0"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

}
