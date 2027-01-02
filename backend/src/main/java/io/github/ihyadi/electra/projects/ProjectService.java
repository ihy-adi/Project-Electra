package io.github.ihyadi.electra.projects;

import java.util.Comparator;
import java.util.List;

import org.springframework.stereotype.Service;

@Service
public class ProjectService {

	private final ProjectRepository repository;

	ProjectService(ProjectRepository repository) {
		this.repository = repository;
	}

	/** The projects every user may see. */
	public List<Project> findStarterProjects() {
		return repository.findStarterProjects();
	}

	/** Those of the given projects that every user may see, in the order of the ids. */
	public List<Project> findStarterProjects(List<Long> ids) {
		return repository.findStarterProjects(ids)
			.stream()
			.sorted(Comparator.comparingInt(project -> ids.indexOf(project.id())))
			.toList();
	}

}
