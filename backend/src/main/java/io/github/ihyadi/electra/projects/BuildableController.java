package io.github.ihyadi.electra.projects;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import io.github.ihyadi.electra.auth.AccountUser;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
class BuildableController {

	private final BuildableRepository repository;

	BuildableController(BuildableRepository repository) {
		this.repository = repository;
	}

	@GetMapping("/api/my/buildable")
	List<BuildableProject> find(@AuthenticationPrincipal AccountUser user,
			@RequestParam(name = "maxMissing", defaultValue = "2") @Min(0) @Max(5) int maxMissing) {
		return repository.find(user.getId(), maxMissing);
	}

}
