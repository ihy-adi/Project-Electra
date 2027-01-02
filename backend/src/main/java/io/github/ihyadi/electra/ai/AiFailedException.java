package io.github.ihyadi.electra.ai;

/** Pinecone or Gemini did not answer, or the answer could not be used. */
class AiFailedException extends RuntimeException {

	AiFailedException(String message) {
		super(message);
	}

	AiFailedException(String message, Throwable cause) {
		super(message, cause);
	}

}
