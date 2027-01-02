package io.github.ihyadi.electra.parts;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

import io.github.ihyadi.electra.auth.AccountUser;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

/** The user always comes from the session, never from the request, so nobody can ask for someone else's parts. */
@RestController
@RequestMapping("/api/my/parts")
class MyPartController {

	private final MyPartService service;

	MyPartController(MyPartService service) {
		this.service = service;
	}

	@GetMapping
	List<OwnedPart> list(@AuthenticationPrincipal AccountUser user) {
		return service.findAll(user.getId());
	}

	@PutMapping("/{partId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void save(@AuthenticationPrincipal AccountUser user, @PathVariable("partId") long partId,
			@Valid @RequestBody Quantity body) {
		if (!service.save(user.getId(), partId, body.quantity())) {
			throw new ResponseStatusException(HttpStatus.NOT_FOUND, "No such part");
		}
	}

	@DeleteMapping("/{partId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@AuthenticationPrincipal AccountUser user, @PathVariable("partId") long partId) {
		service.delete(user.getId(), partId);
	}

	record Quantity(@Min(1) @Max(999) int quantity) {
	}

}
