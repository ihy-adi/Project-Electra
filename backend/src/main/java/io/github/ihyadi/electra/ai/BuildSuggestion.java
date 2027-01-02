package io.github.ihyadi.electra.ai;

import java.util.List;

/** The answer to "I want to build X". When {@code found} is false, the lists are empty. */
public record BuildSuggestion(boolean found, String explanation, List<UsedProject> projects, List<SuggestedPart> parts) {

	/** A stored project that the suggestion is based on. */
	public record UsedProject(long id, String title, String description) {
	}

	/**
	 * {@code partId} is null when the model named a part that is not in our catalogue. {@code owned} is how many the
	 * user has; it comes from the database, not from the model.
	 */
	public record SuggestedPart(Long partId, String name, int quantity, int owned) {
	}

	static BuildSuggestion nothingFound() {
		return new BuildSuggestion(false, "We have no project close enough to that yet.", List.of(), List.of());
	}

}
