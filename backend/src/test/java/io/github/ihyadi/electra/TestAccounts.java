package io.github.ihyadi.electra;

import io.github.ihyadi.electra.auth.AccountUser;

import org.springframework.jdbc.core.JdbcTemplate;

/** Puts accounts in the database for tests. */
final class TestAccounts {

	private TestAccounts() {
	}

	static AccountUser user(JdbcTemplate jdbc, String name) {
		return add(jdbc, name, "user");
	}

	static AccountUser admin(JdbcTemplate jdbc, String name) {
		return add(jdbc, name, "admin");
	}

	private static AccountUser add(JdbcTemplate jdbc, String name, String role) {
		String email = name.toLowerCase() + "@example.com";
		Long id = jdbc.queryForObject("""
				INSERT INTO users (email, password_hash, display_name, role) VALUES (?, 'not a real hash', ?, ?)
				RETURNING id""", Long.class, email, name, role);
		return new AccountUser(id, email, "not a real hash", name, "admin".equals(role));
	}

}
