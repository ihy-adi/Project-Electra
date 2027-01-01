package io.github.ihyadi.electra.projects;

import java.util.List;

public record Project(long id, String title, String description, List<NeededPart> parts) {
}
