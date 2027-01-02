package io.github.ihyadi.electra;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import io.github.ihyadi.electra.auth.AccountUser;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

/** The app must start and work without any AI keys. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest(properties = "electra.ai.enabled=false")
@AutoConfigureMockMvc
class AiSwitchedOffTests {

	@Autowired
	private MockMvc mvc;

	@Test
	void saysThatAiIsSwitchedOff() throws Exception {
		mvc.perform(post("/api/ai/build-requests").with(user(new AccountUser(1, "adi@example.com", "", "Adi", false)))
			.with(csrf())
			.contentType(MediaType.APPLICATION_JSON)
			.content("{\"wish\": \"a plant waterer\"}"))
			.andExpect(status().isServiceUnavailable())
			.andExpect(jsonPath("$.detail").value("AI suggestions are switched off"));
	}

}
