package io.github.ihyadi.electra.ai;

import java.util.List;

import dev.langchain4j.data.document.Metadata;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingStore;

import io.github.ihyadi.electra.projects.Project;
import io.github.ihyadi.electra.projects.ProjectService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

/** Puts the starter projects into the search index each time the app starts. */
@Component
@ConditionalOnBooleanProperty("electra.ai.enabled")
class ProjectIndexer implements ApplicationRunner {

	static final String PROJECT_ID = "projectId";

	private static final Logger log = LoggerFactory.getLogger(ProjectIndexer.class);

	private final ProjectService projects;

	private final EmbeddingModel embeddingModel;

	private final EmbeddingStore<TextSegment> store;

	ProjectIndexer(ProjectService projects, EmbeddingModel embeddingModel, @Lazy EmbeddingStore<TextSegment> store) {
		this.projects = projects;
		this.embeddingModel = embeddingModel;
		this.store = store;
	}

	@Override
	public void run(ApplicationArguments args) {
		try {
			log.info("Stored {} projects in the search index", indexAll());
		}
		catch (RuntimeException ex) {
			log.error("Could not store the projects in the search index. The rest of the site still works.", ex);
		}
	}

	/** Every project keeps the same id in the index, so running this again replaces entries instead of adding copies. */
	int indexAll() {
		List<Project> all = projects.findStarterProjects();
		List<String> ids = all.stream().map(project -> "project-" + project.id()).toList();
		List<TextSegment> texts = all.stream()
			.map(project -> TextSegment.from(project.title() + ". " + project.description(),
					Metadata.from(PROJECT_ID, String.valueOf(project.id()))))
			.toList();
		store.addAll(ids, embeddingModel.embedAll(texts).content(), texts);
		return all.size();
	}

}
