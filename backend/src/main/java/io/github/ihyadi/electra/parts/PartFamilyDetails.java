package io.github.ihyadi.electra.parts;

import java.util.List;

/** A family with the parts to choose from. */
public record PartFamilyDetails(long id, String name, List<Part> parts) {
}
