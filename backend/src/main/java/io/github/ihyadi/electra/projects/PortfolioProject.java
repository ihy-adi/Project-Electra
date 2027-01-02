package io.github.ihyadi.electra.projects;

import java.util.List;

/** One of the user's own projects. {@code shareToken} is null when it is not shared. */
record PortfolioProject(long id, String title, String description, String shareToken, List<NeededPart> parts,
		List<Long> photoIds) {
}
