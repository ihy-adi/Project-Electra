package io.github.ihyadi.electra.projects;

import java.util.List;

/** What somebody with the link sees: this one project, and nothing about its owner. */
record SharedProject(String title, String description, List<NeededPart> parts, List<Long> photoIds) {
}
