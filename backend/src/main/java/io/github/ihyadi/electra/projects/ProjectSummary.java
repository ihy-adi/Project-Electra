package io.github.ihyadi.electra.projects;

/** A project in the portfolio list. {@code coverPhotoId} is null when it has no photos. */
record ProjectSummary(long id, String title, String description, boolean shared, Long coverPhotoId) {
}
