package io.github.ihyadi.electra.parts;

import java.util.List;

/** Families come separately, so the page can ask "which one?" when one is picked. */
public record PartSearchResult(List<PartFamily> families, List<Part> parts) {

	static final PartSearchResult EMPTY = new PartSearchResult(List.of(), List.of());

	boolean isEmpty() {
		return families.isEmpty() && parts.isEmpty();
	}

}
