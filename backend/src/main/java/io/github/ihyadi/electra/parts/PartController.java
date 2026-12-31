package io.github.ihyadi.electra.parts;

import jakarta.validation.constraints.Size;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
class PartController {

	private final PartService service;

	PartController(PartService service) {
		this.service = service;
	}

	@GetMapping("/parts")
	PartSearchResult search(@RequestParam("q") @Size(max = 100) String query) {
		return service.search(query);
	}

	@GetMapping("/part-families/{id}")
	PartFamilyDetails family(@PathVariable("id") long id) {
		return service.findFamily(id)
			.orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No such part family"));
	}

}
