package io.github.ihyadi.electra.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The {@code electra.ai} settings. Keys come from {@code .env}. */
@ConfigurationProperties("electra.ai")
record AiProperties(boolean enabled, String geminiApiKey, String geminiModel, String pineconeApiKey,
		String pineconeIndex) {

	/** Leaves the keys out, so they cannot end up in a log. */
	@Override
	public String toString() {
		return "AiProperties[enabled=" + enabled + ", geminiModel=" + geminiModel + ", pineconeIndex=" + pineconeIndex
				+ "]";
	}

}
