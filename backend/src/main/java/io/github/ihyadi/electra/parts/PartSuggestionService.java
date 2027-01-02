package io.github.ihyadi.electra.parts;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/** Users suggest, an admin decides. That keeps one entry per real part, which comparing parts depends on. */
@Service
class PartSuggestionService {

	private final PartSuggestionRepository suggestions;

	private final PartRepository parts;

	PartSuggestionService(PartSuggestionRepository suggestions, PartRepository parts) {
		this.suggestions = suggestions;
		this.parts = parts;
	}

	void suggest(long userId, String name, String note) {
		parts.findNameOrAlias(name).ifPresent(existing -> {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "We already have that: " + existing);
		});
		if (!suggestions.add(userId, name, note)) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "You already suggested that");
		}
	}

	List<PartSuggestion> findWaiting() {
		return suggestions.findWaiting();
	}

	/** Adds a new part to the catalogue. The admin may correct the name first. */
	@Transactional
	void approve(long id, String name, String category, String description, Long familyId) {
		lock(id);
		if (familyId != null && parts.findFamily(familyId).isEmpty()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No such part family");
		}
		long partId = parts.addPart(name, category, description, familyId)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.CONFLICT, "The catalogue already has that name"));
		suggestions.approve(id, partId);
	}

	/** The part exists under another name, so the suggested name becomes one more way to find it. */
	@Transactional
	void link(long id, long partId) {
		String name = lock(id);
		if (!parts.exists(partId)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No such part");
		}
		parts.addAlias(partId, name);
		suggestions.approve(id, partId);
	}

	@Transactional
	void reject(long id) {
		lock(id);
		suggestions.reject(id);
	}

	private String lock(long id) {
		return suggestions.lockWaiting(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such waiting suggestion"));
	}

}
