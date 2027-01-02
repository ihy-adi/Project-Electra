package io.github.ihyadi.electra.projects;

import java.io.IOException;
import java.util.List;

import jakarta.validation.Valid;

import io.github.ihyadi.electra.auth.AccountUser;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/** The user's own projects. The user always comes from the session, never from the request. */
@RestController
@RequestMapping("/api/my/projects")
class PortfolioController {

	private final PortfolioService service;

	PortfolioController(PortfolioService service) {
		this.service = service;
	}

	@GetMapping
	List<ProjectSummary> list(@AuthenticationPrincipal AccountUser user) {
		return service.findAll(user.getId());
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	Created create(@AuthenticationPrincipal AccountUser user, @Valid @RequestBody ProjectDetails details) {
		return new Created(service.create(user.getId(), details));
	}

	@GetMapping("/{id}")
	PortfolioProject find(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id) {
		return service.find(id, user.getId());
	}

	@PutMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void change(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id,
			@Valid @RequestBody ProjectDetails details) {
		service.change(id, user.getId(), details);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void delete(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id) {
		service.delete(id, user.getId());
	}

	@PostMapping("/{id}/share-link")
	ShareLink share(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id) {
		return new ShareLink(service.share(id, user.getId()));
	}

	@DeleteMapping("/{id}/share-link")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void unshare(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id) {
		service.unshare(id, user.getId());
	}

	@PostMapping("/{id}/photos")
	@ResponseStatus(HttpStatus.CREATED)
	Created addPhoto(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id,
			@RequestParam("photo") MultipartFile photo) throws IOException {
		return new Created(service.addPhoto(id, user.getId(), photo.getBytes()));
	}

	@GetMapping("/{id}/photos/{photoId}")
	ResponseEntity<Resource> photo(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id,
			@PathVariable("photoId") long photoId) {
		return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(service.findPhoto(id, photoId, user.getId()));
	}

	@DeleteMapping("/{id}/photos/{photoId}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	void deletePhoto(@AuthenticationPrincipal AccountUser user, @PathVariable("id") long id,
			@PathVariable("photoId") long photoId) {
		service.deletePhoto(id, photoId, user.getId());
	}

	record Created(long id) {
	}

	record ShareLink(String token) {
	}

}
