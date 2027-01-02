package io.github.ihyadi.electra.parts;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

@Repository
class PartSuggestionRepository {

	private static final int MAX_WAITING = 100;

	private final JdbcClient jdbc;

	PartSuggestionRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** @return false when this user already has the same name waiting */
	boolean add(long userId, String name, String note) {
		return jdbc.sql("""
				INSERT INTO part_suggestions (user_id, name, note) VALUES (:userId, :name, :note)
				ON CONFLICT (user_id, lower(name)) WHERE status = 'pending' DO NOTHING""")
			.param("userId", userId)
			.param("name", name)
			.param("note", note)
			.update() == 1;
	}

	/** Oldest first. The rest appear once these are decided. */
	List<PartSuggestion> findWaiting() {
		return jdbc.sql("""
				SELECT s.id, s.name, s.note, u.display_name AS suggested_by
				FROM part_suggestions s JOIN users u ON u.id = s.user_id
				WHERE s.status = 'pending' ORDER BY s.id LIMIT :max""")
			.param("max", MAX_WAITING)
			.query(PartSuggestion.class)
			.list();
	}

	/** Locks the row, so two admins cannot decide the same suggestion at once. */
	Optional<String> lockWaiting(long id) {
		return jdbc.sql("SELECT name FROM part_suggestions WHERE id = :id AND status = 'pending' FOR UPDATE")
			.param("id", id)
			.query(String.class)
			.optional();
	}

	void approve(long id, long partId) {
		jdbc.sql("UPDATE part_suggestions SET status = 'approved', part_type_id = :partId WHERE id = :id")
			.param("id", id)
			.param("partId", partId)
			.update();
	}

	void reject(long id) {
		jdbc.sql("UPDATE part_suggestions SET status = 'rejected' WHERE id = :id").param("id", id).update();
	}

}
