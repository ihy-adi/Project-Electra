package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;

import dev.langchain4j.data.message.AiMessage;
import dev.langchain4j.data.message.UserMessage;
import dev.langchain4j.data.segment.TextSegment;
import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.chat.request.ChatRequest;
import dev.langchain4j.model.chat.response.ChatResponse;
import dev.langchain4j.model.embedding.EmbeddingModel;
import dev.langchain4j.store.embedding.EmbeddingMatch;
import dev.langchain4j.store.embedding.EmbeddingSearchRequest;
import dev.langchain4j.store.embedding.EmbeddingStore;
import dev.langchain4j.store.embedding.inmemory.InMemoryEmbeddingStore;

import io.github.ihyadi.electra.auth.AccountUser;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.bean.override.convention.TestBean;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import tools.jackson.databind.json.JsonMapper;

/**
 * Real embeddings and database, with stand-ins for Pinecone and Gemini, so the tests need no keys and cost nothing.
 */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "electra.ai.enabled=true")
@AutoConfigureMockMvc
class BuildRequestTests {

	private static final String PLANT_WISH = "something to stop my plants dying";

	@TestBean
	private EmbeddingStore<TextSegment> projectStore;

	@MockitoBean
	private ChatModel chatModel;

	@Autowired
	private EmbeddingModel embeddingModel;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JsonMapper json;

	private AccountUser adi;

	@BeforeEach
	void addAccount() {
		adi = TestAccounts.user(jdbc, "Adi");
	}

	@AfterEach
	void removeAccount() {
		jdbc.update("DELETE FROM users WHERE id = ?", adi.getId());
	}

	static EmbeddingStore<TextSegment> projectStore() {
		return new InMemoryEmbeddingStore<>();
	}

	@ParameterizedTest
	@CsvSource(delimiter = '|', textBlock = """
			something to stop my plants dying        | Automatic plant watering system
			I want to know who comes to my door      | Motion activated security camera
			feed my cat while I am on holiday        | Automatic pet feeder
			""")
	void findsTheRightProjectByMeaning(String wish, String expectedTitle) throws Exception {
		modelAnswers("{\"projectIds\": [], \"explanation\": \"\", \"parts\": []}");

		ask(wish);

		assertThat(textSentToModel()).contains(expectedTitle);
	}

	@Test
	void answersWithTheProjectAndItsCatalogueParts() throws Exception {
		long project = projectId("Automatic plant watering system");
		modelAnswers("""
				{"projectIds": [%d], "explanation": "It waters your plants for you.",
				 "parts": [{"name": "arduino uno", "quantity": 1}, {"name": "Flux capacitor", "quantity": 2}]}"""
			.formatted(project));

		ask(PLANT_WISH).andExpect(status().isOk())
			.andExpect(jsonPath("$.found").value(true))
			.andExpect(jsonPath("$.explanation").value("It waters your plants for you."))
			.andExpect(jsonPath("$.projects[*].title", contains("Automatic plant watering system")))
			.andExpect(jsonPath("$.parts[0].name").value("Arduino Uno"))
			.andExpect(jsonPath("$.parts[0].partId").isNumber())
			.andExpect(jsonPath("$.parts[1].name").value("Flux capacitor"))
			.andExpect(jsonPath("$.parts[1].partId").isEmpty());
	}

	@Test
	void saysHowManyOfEachPartTheUserHas() throws Exception {
		jdbc.update("INSERT INTO user_parts SELECT ?, id, 3 FROM part_types WHERE name = 'AA battery'", adi.getId());
		modelAnswers("""
				{"projectIds": [%d], "explanation": "It waters your plants for you.",
				 "parts": [{"name": "AA battery", "quantity": 4}, {"name": "Arduino Uno", "quantity": 1}]}"""
			.formatted(projectId("Automatic plant watering system")));

		ask(PLANT_WISH).andExpect(jsonPath("$.parts[*].owned", contains(3, 0)));
	}

	@Test
	void ignoresProjectsThatWereNotOffered() throws Exception {
		modelAnswers("{\"projectIds\": [%d, 999999], \"explanation\": \"Try this.\", \"parts\": []}"
			.formatted(projectId("Mini piano")));

		ask(PLANT_WISH).andExpect(status().isOk())
			.andExpect(jsonPath("$.found").value(false))
			.andExpect(jsonPath("$.projects", empty()));
	}

	@Test
	void doesNotAskTheModelWhenNothingIsClose() throws Exception {
		ask("a nuclear submarine").andExpect(status().isOk()).andExpect(jsonPath("$.found").value(false));

		verify(chatModel, never()).chat(any(ChatRequest.class));
	}

	@Test
	void reportsAFailureWithoutDetails() throws Exception {
		given(chatModel.chat(any(ChatRequest.class))).willThrow(new IllegalStateException("secret detail"));

		ask(PLANT_WISH).andExpect(status().isBadGateway())
			.andExpect(jsonPath("$.detail").value("AI suggestions are not working right now"));
	}

	@Test
	void reportsAnAnswerThatIsNotJson() throws Exception {
		modelAnswers("Sure! Here is an idea");

		ask(PLANT_WISH).andExpect(status().isBadGateway());
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "  ", "ab" })
	void refusesAnEmptyWish(String wish) throws Exception {
		ask(wish).andExpect(status().isBadRequest());
	}

	@Test
	void refusesAVeryLongWish() throws Exception {
		ask("a".repeat(501)).andExpect(status().isBadRequest());
	}

	@Test
	void everyProjectIsStoredOnce() {
		List<EmbeddingMatch<TextSegment>> stored = projectStore
			.search(EmbeddingSearchRequest.builder()
				.queryEmbedding(embeddingModel.embed("anything").content())
				.maxResults(1000)
				.build())
			.matches();

		assertThat(stored).hasSize(jdbc.queryForObject("SELECT count(*) FROM projects", Integer.class));
		assertThat(stored).extracting(EmbeddingMatch::embeddingId).doesNotHaveDuplicates();
	}

	private ResultActions ask(String wish) throws Exception {
		return mvc.perform(post("/api/ai/build-requests").with(user(adi))
			.with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content(json.writeValueAsString(java.util.Map.of("wish", wish))));
	}

	private void modelAnswers(String text) {
		given(chatModel.chat(any(ChatRequest.class)))
			.willReturn(ChatResponse.builder().aiMessage(AiMessage.from(text)).build());
	}

	private String textSentToModel() {
		ArgumentCaptor<ChatRequest> sent = ArgumentCaptor.forClass(ChatRequest.class);
		verify(chatModel).chat(sent.capture());
		return ((UserMessage) sent.getValue().messages().get(1)).singleText();
	}

	private long projectId(String title) {
		return jdbc.queryForObject("SELECT id FROM projects WHERE title = ?", Long.class, title);
	}

}
