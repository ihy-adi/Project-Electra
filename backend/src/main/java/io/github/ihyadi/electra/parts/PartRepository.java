package io.github.ihyadi.electra.parts;

import java.sql.Types;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** The catalogue. Search text must already be in lower case. */
@Repository
class PartRepository {

	private static final int MAX_FAMILIES = 5;

	private static final int MAX_PARTS = 20;

	/** Shorter text must start a word. Anywhere else, "le" would match "module". */
	private static final int MIN_LETTERS_INSIDE_WORDS = 3;

	private final JdbcClient jdbc;

	PartRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	List<PartFamily> findFamiliesContaining(String text) {
		return jdbc.sql("""
				SELECT id, name FROM part_families
				WHERE lower(name) LIKE :contains
					AND (:insideWords OR ' ' || translate(lower(name), '-', ' ') LIKE :wordStartsWith)
				ORDER BY CASE WHEN lower(name) LIKE :startsWith THEN 0 ELSE 1 END, lower(name)
				LIMIT :max""")
			.param("contains", "%" + escapeLike(text) + "%")
			.param("startsWith", escapeLike(text) + "%")
			.param("wordStartsWith", "% " + escapeLike(text) + "%")
			.param("insideWords", text.length() >= MIN_LETTERS_INSIDE_WORDS)
			.param("max", MAX_FAMILIES)
			.query(PartFamily.class)
			.list();
	}

	/** Best matches first: name starts with the text, other name does, a word in the name does, anywhere. */
	List<Part> findPartsContaining(String text) {
		return jdbc.sql("""
				SELECT t.id, t.name, t.category, t.description, t.family_id
				FROM part_types t LEFT JOIN part_aliases a ON a.part_type_id = t.id
				WHERE (lower(t.name) LIKE :contains
						AND (:insideWords OR ' ' || translate(lower(t.name), '-', ' ') LIKE :wordStartsWith))
					OR (lower(a.alias) LIKE :contains
						AND (:insideWords OR ' ' || translate(lower(a.alias), '-', ' ') LIKE :wordStartsWith))
				GROUP BY t.id
				ORDER BY min(CASE
						WHEN lower(t.name) LIKE :startsWith THEN 0
						WHEN lower(a.alias) LIKE :startsWith THEN 1
						WHEN lower(t.name) LIKE :wordStartsWith THEN 2
						ELSE 3 END), lower(t.name)
				LIMIT :max""")
			.param("contains", "%" + escapeLike(text) + "%")
			.param("startsWith", escapeLike(text) + "%")
			.param("wordStartsWith", "% " + escapeLike(text) + "%")
			.param("insideWords", text.length() >= MIN_LETTERS_INSIDE_WORDS)
			.param("max", MAX_PARTS)
			.query(Part.class)
			.list();
	}

	/**
	 * Ignores spaces and hyphens, so "esp 32" finds "ESP32". The text must have none itself. Matches only from the
	 * start of a name: anywhere else, "ledd" would match "OLED display". This reads the whole catalogue, which is fine
	 * for a few thousand parts.
	 */
	List<Part> findPartsIgnoringSpacing(String text) {
		return jdbc.sql("""
				SELECT t.id, t.name, t.category, t.description, t.family_id
				FROM part_types t LEFT JOIN part_aliases a ON a.part_type_id = t.id
				WHERE translate(lower(t.name), ' -', '') LIKE :startsWith
					OR translate(lower(a.alias), ' -', '') LIKE :startsWith
				GROUP BY t.id
				ORDER BY lower(t.name)
				LIMIT :max""")
			.param("startsWith", escapeLike(text) + "%")
			.param("max", MAX_PARTS)
			.query(Part.class)
			.list();
	}

	/** Close spellings. {@code %} compares with the whole name, {@code <%} with the closest part of it. */
	List<Part> findPartsSpelledLike(String text) {
		return jdbc.sql("""
				SELECT t.id, t.name, t.category, t.description, t.family_id
				FROM part_types t LEFT JOIN part_aliases a ON a.part_type_id = t.id
				WHERE lower(t.name) % :text OR :text <% lower(t.name)
					OR lower(a.alias) % :text OR :text <% lower(a.alias)
				GROUP BY t.id
				ORDER BY max(greatest(similarity(lower(t.name), :text), word_similarity(:text, lower(t.name)),
						similarity(lower(a.alias), :text), word_similarity(:text, lower(a.alias)))) DESC, lower(t.name)
				LIMIT :max""")
			.param("text", text)
			.param("max", MAX_PARTS)
			.query(Part.class)
			.list();
	}

	List<Part> findPartsNamed(Collection<String> names) {
		if (names.isEmpty()) {
			return List.of();
		}
		return jdbc.sql("""
				SELECT id, name, category, description, family_id FROM part_types
				WHERE lower(name) IN (:names)""")
			.param("names", names)
			.query(Part.class)
			.list();
	}

	Optional<PartFamily> findFamily(long id) {
		return jdbc.sql("SELECT id, name FROM part_families WHERE id = :id")
			.param("id", id)
			.query(PartFamily.class)
			.optional();
	}

	List<Part> findPartsInFamily(long familyId) {
		return jdbc.sql("""
				SELECT id, name, category, description, family_id FROM part_types
				WHERE family_id = :familyId ORDER BY lower(name)""")
			.param("familyId", familyId)
			.query(Part.class)
			.list();
	}

	boolean exists(long id) {
		return jdbc.sql("SELECT EXISTS (SELECT 1 FROM part_types WHERE id = :id)")
			.param("id", id)
			.query(Boolean.class)
			.single();
	}

	/** The name of the part that is already known by this exact name, ignoring case. */
	Optional<String> findNameOrAlias(String name) {
		return jdbc.sql("""
				SELECT t.name FROM part_types t
				WHERE lower(t.name) = lower(:name)
					OR EXISTS (SELECT 1 FROM part_aliases a WHERE a.part_type_id = t.id AND lower(a.alias) = lower(:name))
				ORDER BY t.id LIMIT 1""")
			.param("name", name)
			.query(String.class)
			.optional();
	}

	List<String> findCategories() {
		return jdbc.sql("SELECT DISTINCT category FROM part_types ORDER BY category").query(String.class).list();
	}

	List<PartFamily> findFamilies() {
		return jdbc.sql("SELECT id, name FROM part_families ORDER BY lower(name)").query(PartFamily.class).list();
	}

	/** Returns the new id, or nothing when the name is taken. */
	Optional<Long> addPart(String name, String category, String description, Long familyId) {
		return jdbc.sql("""
				INSERT INTO part_types (name, category, description, family_id)
				VALUES (:name, :category, :description, :familyId)
				ON CONFLICT (lower(name)) DO NOTHING RETURNING id""")
			.param("name", name)
			.param("category", category)
			.param("description", description)
			.param("familyId", familyId, Types.BIGINT)
			.query(Long.class)
			.optional();
	}

	void addAlias(long partId, String alias) {
		jdbc.sql("""
				INSERT INTO part_aliases (part_type_id, alias) VALUES (:partId, :alias)
				ON CONFLICT (part_type_id, lower(alias)) DO NOTHING""")
			.param("partId", partId)
			.param("alias", alias)
			.update();
	}

	/** Makes % and _ count as ordinary characters instead of wildcards. */
	private static String escapeLike(String text) {
		return text.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_");
	}

}
