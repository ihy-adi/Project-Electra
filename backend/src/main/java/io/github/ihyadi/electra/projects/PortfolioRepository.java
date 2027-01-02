package io.github.ihyadi.electra.projects;

import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The users' own projects. Who may see one is decided in {@link PortfolioService}. */
@Repository
class PortfolioRepository {

	private final JdbcClient jdbc;

	PortfolioRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** Newest first, in one query: the cover comes along instead of costing one more query per project. */
	List<ProjectSummary> findAll(long ownerId) {
		return jdbc.sql("""
				SELECT p.id, p.title, p.description, p.share_token IS NOT NULL AS shared, min(f.id) AS cover_photo_id
				FROM projects p LEFT JOIN project_photos f ON f.project_id = p.id
				WHERE p.owner_id = :ownerId
				GROUP BY p.id ORDER BY p.id DESC""").param("ownerId", ownerId).query(ProjectSummary.class).list();
	}

	Optional<Long> findOwnedId(long id, long ownerId) {
		return jdbc.sql("SELECT id FROM projects WHERE id = :id AND owner_id = :ownerId")
			.param("id", id)
			.param("ownerId", ownerId)
			.query(Long.class)
			.optional();
	}

	Optional<Long> findSharedId(String token) {
		return jdbc.sql("SELECT id FROM projects WHERE share_token = :token")
			.param("token", token)
			.query(Long.class)
			.optional();
	}

	PortfolioProject load(long id) {
		List<NeededPart> parts = jdbc.sql("""
				SELECT t.id AS part_id, t.name, n.quantity
				FROM project_parts n JOIN part_types t ON t.id = n.part_type_id
				WHERE n.project_id = :id ORDER BY lower(t.name)""").param("id", id).query(NeededPart.class).list();
		List<Long> photoIds = jdbc.sql("SELECT id FROM project_photos WHERE project_id = :id ORDER BY id")
			.param("id", id)
			.query(Long.class)
			.list();
		return jdbc.sql("SELECT id, title, description, share_token FROM projects WHERE id = :id")
			.param("id", id)
			.query((row, number) -> new PortfolioProject(row.getLong("id"), row.getString("title"),
					row.getString("description"), row.getString("share_token"), parts, photoIds))
			.single();
	}

	long add(long ownerId, String title, String description) {
		return jdbc.sql("""
				INSERT INTO projects (owner_id, title, description) VALUES (:ownerId, :title, :description)
				RETURNING id""")
			.param("ownerId", ownerId)
			.param("title", title)
			.param("description", description)
			.query(Long.class)
			.single();
	}

	void update(long id, String title, String description) {
		jdbc.sql("UPDATE projects SET title = :title, description = :description WHERE id = :id")
			.param("id", id)
			.param("title", title)
			.param("description", description)
			.update();
	}

	void delete(long id) {
		jdbc.sql("DELETE FROM projects WHERE id = :id").param("id", id).update();
	}

	void removeParts(long id) {
		jdbc.sql("DELETE FROM project_parts WHERE project_id = :id").param("id", id).update();
	}

	/** @return false when there is no such part, or the project already lists it */
	boolean addPart(long id, long partId, int quantity) {
		return jdbc.sql("""
				INSERT INTO project_parts (project_id, part_type_id, quantity)
				SELECT :id, t.id, :quantity FROM part_types t WHERE t.id = :partId
				ON CONFLICT (project_id, part_type_id) DO NOTHING""")
			.param("id", id)
			.param("partId", partId)
			.param("quantity", quantity)
			.update() == 1;
	}

	/** Keeps the token when the project is already shared, so a link that was sent keeps working. */
	String share(long id, String newToken) {
		return jdbc.sql("""
				UPDATE projects SET share_token = coalesce(share_token, :token) WHERE id = :id
				RETURNING share_token""").param("id", id).param("token", newToken).query(String.class).single();
	}

	void unshare(long id) {
		jdbc.sql("UPDATE projects SET share_token = NULL WHERE id = :id").param("id", id).update();
	}

	List<String> findPhotoKeys(long id) {
		return jdbc.sql("SELECT storage_key FROM project_photos WHERE project_id = :id")
			.param("id", id)
			.query(String.class)
			.list();
	}

	/** Only finds a photo that belongs to this project. */
	Optional<String> findPhotoKey(long id, long photoId) {
		return jdbc.sql("SELECT storage_key FROM project_photos WHERE id = :photoId AND project_id = :id")
			.param("id", id)
			.param("photoId", photoId)
			.query(String.class)
			.optional();
	}

	long addPhoto(long id, String key) {
		return jdbc.sql("INSERT INTO project_photos (project_id, storage_key) VALUES (:id, :key) RETURNING id")
			.param("id", id)
			.param("key", key)
			.query(Long.class)
			.single();
	}

	void deletePhoto(long photoId) {
		jdbc.sql("DELETE FROM project_photos WHERE id = :photoId").param("photoId", photoId).update();
	}

}
