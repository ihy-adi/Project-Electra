package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/** Checks the catalogue's database rules. Each test's rows are rolled back afterwards. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@Transactional
class PartCatalogueMigrationTests {

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void samePartNameIsRefusedWhateverTheCase() {
		addPart("Test widget");

		assertThatThrownBy(() -> addPart("TEST WIDGET")).isInstanceOf(DuplicateKeyException.class);
	}

	@Test
	void partCannotBelongToAFamilyThatDoesNotExist() {
		assertThatThrownBy(() -> jdbc.update(
				"INSERT INTO part_types (family_id, name, category) VALUES (-1, 'Test widget', 'Test')"))
			.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void misspelledNameIsStillFound() {
		addPart("Zorblatt");

		assertThat(jdbc.queryForList("SELECT name FROM part_types WHERE lower(name) % 'zorblat'", String.class))
			.containsExactly("Zorblatt");
	}

	@Test
	void deletingAPartDeletesItsAliases() {
		long id = addPart("Test widget");
		jdbc.update("INSERT INTO part_aliases (part_type_id, alias) VALUES (?, 'Test nickname')", id);

		jdbc.update("DELETE FROM part_types WHERE id = ?", id);

		assertThat(jdbc.queryForObject("SELECT count(*) FROM part_aliases WHERE part_type_id = ?", Long.class, id))
			.isZero();
	}

	private long addPart(String name) {
		return jdbc.queryForObject("INSERT INTO part_types (name, category) VALUES (?, 'Test') RETURNING id",
				Long.class, name);
	}

}
