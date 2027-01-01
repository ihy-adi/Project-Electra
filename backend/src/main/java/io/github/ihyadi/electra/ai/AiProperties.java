package io.github.ihyadi.electra.ai;

import org.springframework.boot.context.properties.ConfigurationProperties;

/** The {@code electra.ai} settings. Keys come from {@code .env}. */
@ConfigurationProperties("electra.ai")
record AiProperties(boolean enabled, String claudeApiKey, String claudeModel, String pineconeApiKey,
		String pineconeIndex) {

	/** Leaves the keys out, so they cannot end up in a log. */
	@Override
	public String toString() {
		return "AiProperties[enabled=" + enabled + ", claudeModel=" + claudeModel + ", pineconeIndex=" + pineconeIndex
				+ "]";
	}

}
