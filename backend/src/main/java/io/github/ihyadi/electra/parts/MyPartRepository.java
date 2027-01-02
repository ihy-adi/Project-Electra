package io.github.ihyadi.electra.parts;

import java.util.List;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The parts each user owns. Every query is limited to one user. */
@Repository
class MyPartRepository {

	private final JdbcClient jdbc;

	MyPartRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	List<OwnedPart> findAll(long userId) {
		return jdbc.sql("""
				SELECT t.id, t.name, t.category, t.description, t.family_id, u.quantity
				FROM user_parts u JOIN part_types t ON t.id = u.part_type_id
				WHERE u.user_id = :userId
				ORDER BY lower(t.name)""")
			.param("userId", userId)
			.query((row, number) -> new OwnedPart(
					new Part(row.getLong("id"), row.getString("name"), row.getString("category"),
							row.getString("description"), row.getObject("family_id", Long.class)),
					row.getInt("quantity")))
			.list();
	}

	/** @return false when there is no such part */
	boolean save(long userId, long partId, int quantity) {
		return jdbc.sql("""
				INSERT INTO user_parts (user_id, part_type_id, quantity)
				SELECT :userId, id, :quantity FROM part_types WHERE id = :partId
				ON CONFLICT (user_id, part_type_id) DO UPDATE SET quantity = excluded.quantity""")
			.param("userId", userId)
			.param("partId", partId)
			.param("quantity", quantity)
			.update() == 1;
	}

	void delete(long userId, long partId) {
		jdbc.sql("DELETE FROM user_parts WHERE user_id = :userId AND part_type_id = :partId")
			.param("userId", userId)
			.param("partId", partId)
			.update();
	}

}
