package io.github.ihyadi.electra.ai;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import io.github.ihyadi.electra.auth.AccountUser;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/ai")
class BuildRequestController {

	private static final Logger log = LoggerFactory.getLogger(BuildRequestController.class);

	/** Empty when AI is switched off. */
	private final ObjectProvider<BuildRequestService> service;

	BuildRequestController(ObjectProvider<BuildRequestService> service) {
		this.service = service;
	}

	@PostMapping("/build-requests")
	BuildSuggestion suggest(@AuthenticationPrincipal AccountUser user, @Valid @RequestBody BuildRequest request) {
		BuildRequestService available = service.getIfAvailable();
		if (available == null) {
			throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "AI suggestions are switched off");
		}
		try {
			return available.suggest(request.wish().strip(), user.getId());
		}
		catch (AiFailedException ex) {
			log.error("Could not answer a build request", ex);
			throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "AI suggestions are not working right now");
		}
	}

	record BuildRequest(@NotBlank @Size(min = 3, max = 500) String wish) {
	}

}
