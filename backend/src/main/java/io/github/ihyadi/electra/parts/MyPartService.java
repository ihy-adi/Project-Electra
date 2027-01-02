package io.github.ihyadi.electra.parts;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;

@Service
public class MyPartService {

	private final MyPartRepository repository;

	MyPartService(MyPartRepository repository) {
		this.repository = repository;
	}

	public List<OwnedPart> findAll(long userId) {
		return repository.findAll(userId);
	}

	/** How many of each part the user has, by part id. Parts they do not have are missing. */
	public Map<Long, Integer> quantities(long userId) {
		return findAll(userId).stream().collect(Collectors.toMap(owned -> owned.part().id(), OwnedPart::quantity));
	}

	boolean save(long userId, long partId, int quantity) {
		return repository.save(userId, partId, quantity);
	}

	void delete(long userId, long partId) {
		repository.delete(userId, partId);
	}

}
