package io.github.ihyadi.electra.ai;

import java.time.Duration;

import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.model.embedding.onnx.allminilml6v2.AllMiniLmL6V2EmbeddingModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeEmbeddingStore;
import dev.langchain4j.store.embedding.pinecone.PineconeServerlessIndexConfig;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;

/**
 * The three AI tools the app uses. Everything else sees only LangChain4j's interfaces, so changing the model or the
 * store means changing this class. Pinecone and Gemini are created on first use: a missing key or an outage there must
 * not stop the rest of the site from starting.
 */
@Configuration(proxyBeanMethods = false)
@ConditionalOnBooleanProperty("electra.ai.enabled")
@EnableConfigurationProperties(AiProperties.class)
class AiConfig {

	/** Turns text into 384 numbers that represent its meaning. Runs inside the app, so it is free. */
	@Bean
	EmbeddingModel embeddingModel() {
		return new AllMiniLmL6V2EmbeddingModel();
	}

	/** Stores those numbers and finds the closest ones. Creates the index the first time. */
	@Bean
	@Lazy
	EmbeddingStore<TextSegment> projectStore(AiProperties properties, EmbeddingModel embeddingModel) {
		return PineconeEmbeddingStore.builder()
			.apiKey(properties.pineconeApiKey())
			.index(properties.pineconeIndex())
			.createIndex(PineconeServerlessIndexConfig.builder()
				.cloud("AWS")
				.region("us-east-1")
				.dimension(embeddingModel.dimension())
				.build())
			.build();
	}

	/** Writes the answer. The token limit includes the model's own thinking. */
	@Bean
	@Lazy
	ChatModel chatModel(AiProperties properties) {
		return GoogleAiGeminiChatModel.builder()
			.apiKey(properties.geminiApiKey())
			.modelName(properties.geminiModel())
			.maxOutputTokens(4000)
			// Unless this is set, thinking text would be mixed into the JSON answer.
			.returnThinking(false)
			.timeout(Duration.ofSeconds(60))
			.maxRetries(1)
			.build();
	}

}
