package io.github.ihyadi.electra.projects;

import java.util.List;

/** A project the user could build. {@code missing} is empty when they have everything. */
record BuildableProject(long id, String title, String description, boolean mine, List<MissingPart> missing) {

	record MissingPart(long partId, String name, int needed, int owned) {
	}

}
