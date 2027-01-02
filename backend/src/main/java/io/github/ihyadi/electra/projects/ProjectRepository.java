package io.github.ihyadi.electra.projects;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;

/** Reads the starter projects. They belong to the built-in Electra account. */
@Repository
class ProjectRepository {

	/** The built-in account's email. */
	static final String ELECTRA = "starter-projects@electra.invalid";

	/** One query for projects and parts together, instead of one more query for each project. */
	private static final String STARTER_PROJECTS = """
			SELECT p.id, p.title, p.description, t.id AS part_id, t.name AS part_name, n.quantity
			FROM projects p
			JOIN users u ON u.id = p.owner_id AND u.email = '%s'
			JOIN project_parts n ON n.project_id = p.id
			JOIN part_types t ON t.id = n.part_type_id
			""".formatted(ELECTRA);

	private final JdbcClient jdbc;

	ProjectRepository(JdbcClient jdbc) {
		this.jdbc = jdbc;
	}

	List<Project> findStarterProjects() {
		return group(jdbc.sql(STARTER_PROJECTS + "ORDER BY p.id, t.name").query(Row.class).list());
	}

	List<Project> findStarterProjects(Collection<Long> ids) {
		if (ids.isEmpty()) {
			return List.of();
		}
		return group(jdbc.sql(STARTER_PROJECTS + "WHERE p.id IN (:ids) ORDER BY p.id, t.name")
			.param("ids", ids)
			.query(Row.class)
			.list());
	}

	private static List<Project> group(List<Row> rows) {
		Map<Long, Project> projects = new LinkedHashMap<>();
		for (Row row : rows) {
			projects.computeIfAbsent(row.id(), id -> new Project(id, row.title(), row.description(), new ArrayList<>()))
				.parts()
				.add(new NeededPart(row.partId(), row.partName(), row.quantity()));
		}
		return List.copyOf(projects.values());
	}

	private record Row(long id, String title, String description, long partId, String partName, int quantity) {
	}

}
