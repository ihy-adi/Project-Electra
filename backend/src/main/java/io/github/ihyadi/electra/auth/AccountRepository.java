package io.github.ihyadi.electra.auth;

import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class AccountRepository {

	private final JdbcClient jdbc;

	AccountRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	Optional<AccountUser> findByEmail(String email) {
		return jdbc
			.sql("SELECT id, email, password_hash, display_name, role FROM users WHERE lower(email) = lower(:email)")
			.param("email", email)
			.query((row, number) -> new AccountUser(row.getLong("id"), row.getString("email"),
					row.getString("password_hash"), row.getString("display_name"), "admin".equals(row.getString("role"))))
			.optional();
	}

	/**
	 * The first person to register becomes the admin. The built-in Electra account, whose hash is "!", does not count.
	 * @return false when the email is taken
	 */
	boolean add(String email, String passwordHash, String displayName) {
		return jdbc.sql("""
				INSERT INTO users (email, password_hash, display_name, role)
				VALUES (:email, :passwordHash, :displayName,
					CASE WHEN EXISTS (SELECT 1 FROM users WHERE password_hash <> '!') THEN 'user' ELSE 'admin' END)
				ON CONFLICT (lower(email)) DO NOTHING""")
			.param("email", email)
			.param("passwordHash", passwordHash)
			.param("displayName", displayName)
			.update() == 1;
	}

}
