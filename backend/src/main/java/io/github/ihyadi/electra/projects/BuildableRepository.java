package io.github.ihyadi.electra.projects;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import io.github.ihyadi.electra.projects.BuildableProject.MissingPart;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Answers "What should I build next?" by comparing what projects need with what the user has. */
@Repository
class BuildableRepository {

	/**
	 * The LEFT JOIN keeps parts the user does not have, and counts them as 0. The window function puts the number of
	 * short parts on every row, so one query can both filter on it and list them.
	 */
	private static final String COMPARE = """
			WITH compared AS (
				SELECT p.id, p.title, p.description, p.owner_id = :userId AS mine,
					t.id AS part_id, t.name AS part_name, n.quantity AS needed, coalesce(u.quantity, 0) AS owned,
					count(*) FILTER (WHERE coalesce(u.quantity, 0) < n.quantity) OVER (PARTITION BY p.id) AS short
				FROM projects p
				JOIN users o ON o.id = p.owner_id AND (o.id = :userId OR o.email = :electra)
				JOIN project_parts n ON n.project_id = p.id
				JOIN part_types t ON t.id = n.part_type_id
				LEFT JOIN user_parts u ON u.part_type_id = n.part_type_id AND u.user_id = :userId)
			SELECT id, title, description, mine, part_id, part_name, needed, owned FROM compared
			WHERE short <= :maxMissing
			ORDER BY short, lower(title), id, lower(part_name)""";

	private final JdbcClient jdbc;

	BuildableRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	/** The fewest missing parts first. A project that lists no parts never appears. */
	List<BuildableProject> find(long userId, int maxMissing) {
		Map<Long, BuildableProject> projects = new LinkedHashMap<>();
		for (Row row : jdbc.sql(COMPARE)
			.param("userId", userId)
			.param("electra", ProjectRepository.ELECTRA)
			.param("maxMissing", maxMissing)
			.query(Row.class)
			.list()) {
			BuildableProject project = projects.computeIfAbsent(row.id(),
					id -> new BuildableProject(id, row.title(), row.description(), row.mine(), new ArrayList<>()));
			if (row.owned() < row.needed()) {
				project.missing().add(new MissingPart(row.partId(), row.partName(), row.needed(), row.owned()));
			}
		}
		return List.copyOf(projects.values());
	}

	private record Row(long id, String title, String description, boolean mine, long partId, String partName,
			int needed, int owned) {
	}

}
