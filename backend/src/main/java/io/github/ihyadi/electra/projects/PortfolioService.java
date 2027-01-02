package io.github.ihyadi.electra.projects;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.List;

import org.springframework.core.io.Resource;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

/**
 * The users' own projects. Every method starts with {@link #owned} or {@link #shared}, the only two ways to reach a
 * project. Both say "not found" when the answer is no, so nobody learns that a hidden project exists.
 */
@Service
class PortfolioService {

	private static final int MAX_PHOTOS = 10;

	private static final int TOKEN_BYTES = 32;

	private final SecureRandom random = new SecureRandom();

	private final PortfolioRepository repository;

	private final PhotoStorage photos;

	PortfolioService(PortfolioRepository repository, PhotoStorage photos) {
		this.repository = repository;
		this.photos = photos;
	}

	List<ProjectSummary> findAll(long userId) {
		return repository.findAll(userId);
	}

	PortfolioProject find(long id, long userId) {
		return repository.load(owned(id, userId));
	}

	SharedProject findShared(String token) {
		PortfolioProject project = repository.load(shared(token));
		return new SharedProject(project.title(), project.description(), project.parts(), project.photoIds());
	}

	@Transactional
	long create(long userId, ProjectDetails details) {
		long id = repository.add(userId, details.title().strip(), details.description().strip());
		addParts(id, details);
		return id;
	}

	@Transactional
	void change(long id, long userId, ProjectDetails details) {
		owned(id, userId);
		repository.update(id, details.title().strip(), details.description().strip());
		repository.removeParts(id);
		addParts(id, details);
	}

	/** The database goes first: a leftover file is harmless, a project with missing pictures is not. */
	void delete(long id, long userId) {
		List<String> keys = repository.findPhotoKeys(owned(id, userId));
		repository.delete(id);
		keys.forEach(photos::delete);
	}

	String share(long id, long userId) {
		byte[] token = new byte[TOKEN_BYTES];
		random.nextBytes(token);
		return repository.share(owned(id, userId), Base64.getUrlEncoder().withoutPadding().encodeToString(token));
	}

	void unshare(long id, long userId) {
		repository.unshare(owned(id, userId));
	}

	long addPhoto(long id, long userId, byte[] upload) {
		if (repository.findPhotoKeys(owned(id, userId)).size() >= MAX_PHOTOS) {
			throw new ResponseStatusException(HttpStatus.CONFLICT, "A project can have " + MAX_PHOTOS + " photos");
		}
		return repository.addPhoto(id, photos.save(upload));
	}

	void deletePhoto(long id, long photoId, long userId) {
		String key = photoKey(owned(id, userId), photoId);
		repository.deletePhoto(photoId);
		photos.delete(key);
	}

	Resource findPhoto(long id, long photoId, long userId) {
		return photos.load(photoKey(owned(id, userId), photoId));
	}

	Resource findSharedPhoto(String token, long photoId) {
		return photos.load(photoKey(shared(token), photoId));
	}

	private long owned(long id, long userId) {
		return repository.findOwnedId(id, userId).orElseThrow(PortfolioService::notFound);
	}

	private long shared(String token) {
		return repository.findSharedId(token).orElseThrow(PortfolioService::notFound);
	}

	private String photoKey(long id, long photoId) {
		return repository.findPhotoKey(id, photoId).orElseThrow(PortfolioService::notFound);
	}

	private void addParts(long id, ProjectDetails details) {
		for (ProjectDetails.UsedPart part : details.parts()) {
			if (!repository.addPart(id, part.partId(), part.quantity())) {
				throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "A part is unknown or listed twice");
			}
		}
	}

	private static ResponseStatusException notFound() {
		return new ResponseStatusException(HttpStatus.NOT_FOUND, "No such project");
	}

}
