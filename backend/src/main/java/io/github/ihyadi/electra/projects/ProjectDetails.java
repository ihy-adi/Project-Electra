package io.github.ihyadi.electra.projects;

import java.util.List;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** What the user fills in when creating or changing a project. */
record ProjectDetails(@NotBlank @Size(max = 100) String title, @NotNull @Size(max = 5000) String description,
		@NotNull @Size(max = 100) List<@NotNull @Valid UsedPart> parts) {

	record UsedPart(long partId, @Min(1) @Max(999) int quantity) {
	}

}
