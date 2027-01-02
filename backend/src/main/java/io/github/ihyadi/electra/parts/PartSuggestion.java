package io.github.ihyadi.electra.parts;

/** A part somebody misses in the catalogue, waiting for an admin. */
record PartSuggestion(long id, String name, String note, String suggestedBy) {
}
