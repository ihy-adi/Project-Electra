package io.github.ihyadi.electra.parts;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import io.github.ihyadi.electra.auth.AccountUser;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Everything under /api/admin is closed to normal users by the security settings. */
@RestController
@RequestMapping("/api")
class PartSuggestionController {

	private final PartSuggestionService service;

	private final PartRepository parts;

	PartSuggestionController(PartSuggestionService service, PartRepository parts) {
		this.service = service;
		this.parts = parts;
	}

	@PostMapping("/part-suggestions")
	@ResponseStatus(HttpStatus.CREATED)
	void suggest(@AuthenticationPrincipal AccountUser user, @Valid @RequestBody NewSuggestion body) {
		service.suggest(user.getId(), body.name().strip(), body.note().strip());
	}

	@GetMapping("/admin/part-suggestions")
	WaitingSuggestions waiting() {
		return new WaitingSuggestions(service.findWaiting(), parts.findCategories(), parts.findFamilies());
	}

	@PostMapping("/admin/part-suggestions/{id}/approve")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void approve(@PathVariable("id") long id, @Valid @RequestBody NewPart part) {
		service.approve(id, part.name().strip(), part.category().strip(), part.description().strip(), part.familyId());
	}

	@PostMapping("/admin/part-suggestions/{id}/link")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void link(@PathVariable("id") long id, @Valid @RequestBody ExistingPart part) {
		service.link(id, part.partId());
	}

	@PostMapping("/admin/part-suggestions/{id}/reject")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void reject(@PathVariable("id") long id) {
		service.reject(id);
	}

	record NewSuggestion(@NotBlank @Size(max = 100) String name, @NotNull @Size(max = 500) String note) {
	}

	record NewPart(@NotBlank @Size(max = 100) String name, @NotBlank @Size(max = 50) String category,
			@NotNull @Size(max = 200) String description, Long familyId) {
	}

	record ExistingPart(@NotNull Long partId) {
	}

	/** The categories and families are the choices on the approval form. */
	record WaitingSuggestions(List<PartSuggestion> suggestions, List<String> categories, List<PartFamily> families) {
	}

}
