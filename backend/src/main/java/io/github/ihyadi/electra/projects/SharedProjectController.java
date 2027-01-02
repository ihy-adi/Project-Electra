package io.github.ihyadi.electra.projects;

import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** One project for anyone with its link, no login needed. Read only, and search engines are asked not to list it. */
@RestController
@RequestMapping("/api/shared/{token}")
class SharedProjectController {

	private static final String NOT_FOR_SEARCH_ENGINES = "noindex";

	private final PortfolioService service;

	SharedProjectController(PortfolioService service) {
		this.service = service;
	}

	@GetMapping
	ResponseEntity<SharedProject> find(@PathVariable("token") String token) {
		return ResponseEntity.ok().header("X-Robots-Tag", NOT_FOR_SEARCH_ENGINES).body(service.findShared(token));
	}

	@GetMapping("/photos/{photoId}")
	ResponseEntity<Resource> photo(@PathVariable("token") String token, @PathVariable("photoId") long photoId) {
		return ResponseEntity.ok()
			.header("X-Robots-Tag", NOT_FOR_SEARCH_ENGINES)
			.contentType(MediaType.IMAGE_JPEG)
			.body(service.findSharedPhoto(token, photoId));
	}

}
