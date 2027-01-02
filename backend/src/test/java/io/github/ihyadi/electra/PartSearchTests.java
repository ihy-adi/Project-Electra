package io.github.ihyadi.electra;

import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.empty;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser
class PartSearchTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Test
	void partsStartingWithTheTextComeFirst() throws Exception {
		search("LE").andExpect(status().isOk())
			.andExpect(jsonPath("$.parts[0].name").value("Lead wire"))
			.andExpect(jsonPath("$.parts[1].name").value("LED"))
			.andExpect(jsonPath("$.parts[2].name").value("RGB LED"));
	}

	@ParameterizedTest
	@CsvSource({ "ledd, LED", "ardino, Arduino Uno", "esp 32, ESP32 DevKit", "hcsr04, HC-SR04 ultrasonic sensor", "LE-, LED", "bredboard, Breadboard",
			"NodeMCU, ESP8266 NodeMCU", "neopixel, WS2812B LED strip", "'  led  ', LED" })
	void findsThePartDespiteTyposOtherNamesAndSpaces(String typed, String expected) throws Exception {
		search(typed).andExpect(status().isOk()).andExpect(jsonPath("$.parts[*].name", hasItem(expected)));
	}

	@Test
	void twoLettersMatchOnlyTheStartOfWords() throws Exception {
		search("le").andExpect(jsonPath("$.parts[*].name", contains("Lead wire", "LED", "RGB LED", "WS2812B LED strip")));
		search("ca").andExpect(jsonPath("$.parts[*].name", hasItem("ESP32-CAM")));
		search("re").andExpect(jsonPath("$.families[*].name", contains("Resistors")));
	}

	@Test
	void threeLettersMatchInsideWords() throws Exception {
		search("meg").andExpect(jsonPath("$.parts[*].name", hasItem("Arduino Mega 2560")));
		search("oard").andExpect(jsonPath("$.parts[*].name", hasItem("Breadboard")));
	}

	@Test
	void espOffersItsFamily() throws Exception {
		search("esp").andExpect(jsonPath("$.families[*].name", contains("ESP boards")));
	}

	@ParameterizedTest
	@ValueSource(strings = { "", "l", "   ", "%%", "__", "--", "\\\\", "zzzzqqqq", "'; DROP TABLE part_types; --" })
	void findsNothingForTooShortOrMeaninglessText(String typed) throws Exception {
		search(typed).andExpect(status().isOk())
			.andExpect(jsonPath("$.families", empty()))
			.andExpect(jsonPath("$.parts", empty()));
	}

	@Test
	void refusesMissingOrVeryLongText() throws Exception {
		mvc.perform(get("/api/parts")).andExpect(status().isBadRequest());
		search("a".repeat(101)).andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void familyListsItsParts() throws Exception {
		Long id = jdbc.queryForObject("SELECT id FROM part_families WHERE name = 'ESP boards'", Long.class);

		mvc.perform(get("/api/part-families/{id}", id))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.name").value("ESP boards"))
			.andExpect(jsonPath("$.parts[*].name", contains("ESP32 DevKit", "ESP32-CAM", "ESP8266 NodeMCU")));
	}

	@Test
	void unknownFamilyIsNotFound() throws Exception {
		mvc.perform(get("/api/part-families/999999"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("No such part family"));
	}

	private ResultActions search(String typed) throws Exception {
		return mvc.perform(get("/api/parts").param("q", typed));
	}

}
