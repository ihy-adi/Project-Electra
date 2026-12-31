package io.github.ihyadi.electra.parts;

/** One exact kind of part. {@code familyId} is null when the part stands on its own. */
public record Part(long id, String name, String category, String description, Long familyId) {
}
