package io.github.ihyadi.electra.parts;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;

@Service
public class PartService {

	private static final int MIN_LETTERS = 2;

	private final PartRepository repository;

	PartService(PartRepository repository) {
		this.repository = repository;
	}

	/** Tries the text as typed, then without spaces and hyphens, then close spellings, and stops at the first that matches. */
	public PartSearchResult search(String query) {
		String text = query.strip().toLowerCase(Locale.ROOT);
		if (text.length() < MIN_LETTERS) {
			return PartSearchResult.EMPTY;
		}
		PartSearchResult exact = new PartSearchResult(repository.findFamiliesContaining(text),
				repository.findPartsContaining(text));
		if (!exact.isEmpty()) {
			return exact;
		}
		String joined = text.replaceAll("[ -]", "");
		List<Part> parts = joined.length() < MIN_LETTERS ? List.of() : repository.findPartsIgnoringSpacing(joined);
		return new PartSearchResult(List.of(), parts.isEmpty() ? repository.findPartsSpelledLike(text) : parts);
	}

	public Optional<PartFamilyDetails> findFamily(long id) {
		return repository.findFamily(id)
			.map(family -> new PartFamilyDetails(family.id(), family.name(), repository.findPartsInFamily(id)));
	}

}
