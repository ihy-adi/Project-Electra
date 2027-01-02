package io.github.ihyadi.electra;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.contains;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.empty;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import javax.imageio.ImageIO;

import io.github.ihyadi.electra.auth.AccountUser;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import org.springframework.test.web.servlet.request.AbstractMockHttpServletRequestBuilder;
import org.springframework.transaction.annotation.Transactional;

import com.jayway.jsonpath.JsonPath;

import tools.jackson.databind.json.JsonMapper;

/** Who can see and change a project, its photos and its share link. Changes are rolled back. */
@Import(TestcontainersConfiguration.class)
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class PortfolioTests {

	@TempDir
	static Path photoFolder;

	@Autowired
	private MockMvc mvc;

	@Autowired
	private JdbcTemplate jdbc;

	@Autowired
	private JsonMapper json;

	private AccountUser adi;

	private AccountUser bea;

	private String project;

	@DynamicPropertySource
	static void photoFolder(DynamicPropertyRegistry registry) {
		registry.add("electra.photos.folder", photoFolder::toString);
	}

	@BeforeEach
	void addProject() throws Exception {
		adi = TestAccounts.user(jdbc, "Adi");
		bea = TestAccounts.user(jdbc, "Bea");
		project = "/api/my/projects/" + create(adi, "Desk lamp", part("LED", 3), part("Arduino Uno", 1));
	}

	@Test
	void createsChangesAndDeletesAProject() throws Exception {
		as(adi, get(project)).andExpect(jsonPath("$.title").value("Desk lamp"))
			.andExpect(jsonPath("$.parts[*].name", contains("Arduino Uno", "LED")))
			.andExpect(jsonPath("$.parts[*].quantity", contains(1, 3)))
			.andExpect(jsonPath("$.shareToken").isEmpty());

		as(adi, body(put(project), details("Night lamp", part("LED", 1)))).andExpect(status().isNoContent());
		as(adi, get("/api/my/projects")).andExpect(jsonPath("$[*].title", contains("Night lamp")));
		as(adi, get(project)).andExpect(jsonPath("$.parts[*].name", contains("LED")));

		as(adi, delete(project)).andExpect(status().isNoContent());
		as(adi, get(project)).andExpect(status().isNotFound());
	}

	@Test
	void refusesUnknownAndRepeatedPartsAndAnEmptyTitle() throws Exception {
		Map<String, Object> unknown = Map.of("partId", 999999, "quantity", 1);
		as(adi, body(post("/api/my/projects"), details("Lamp", unknown))).andExpect(status().isBadRequest());
		as(adi, body(post("/api/my/projects"), details("Lamp", part("LED", 1), part("LED", 2))))
			.andExpect(status().isBadRequest());
		as(adi, body(post("/api/my/projects"), details("  "))).andExpect(status().isBadRequest());
	}

	@Test
	void anotherUserGetsNotFoundForEverything() throws Exception {
		long photo = addPhoto(adi, picture("jpg", 40, 20));

		for (AbstractMockHttpServletRequestBuilder<?> request : List.of(get(project),
				body(put(project), details("Stolen")), delete(project), post(project + "/share-link"),
				delete(project + "/share-link"), get(project + "/photos/" + photo),
				delete(project + "/photos/" + photo),
				multipart(project + "/photos").file(upload(picture("jpg", 40, 20))))) {
			as(bea, request).andExpect(status().isNotFound());
		}
		as(bea, get("/api/my/projects")).andExpect(jsonPath("$", empty()));
		as(adi, get(project)).andExpect(jsonPath("$.title").value("Desk lamp"))
			.andExpect(jsonPath("$.photoIds.length()").value(1));
	}

	@Test
	void someoneWithoutAnAccountMustLogIn() throws Exception {
		mvc.perform(get(project)).andExpect(status().isUnauthorized());
		mvc.perform(delete(project).with(csrf())).andExpect(status().isUnauthorized());
	}

	@Test
	void theLinkShowsThatOneProjectToAnyone() throws Exception {
		long photo = addPhoto(adi, picture("jpg", 40, 20));
		String shared = "/api/shared/" + share();

		mvc.perform(get(shared))
			.andExpect(status().isOk())
			.andExpect(header().string("X-Robots-Tag", "noindex"))
			.andExpect(jsonPath("$.keys()", containsInAnyOrder("title", "description", "parts", "photoIds")))
			.andExpect(jsonPath("$.title").value("Desk lamp"));
		mvc.perform(get(shared + "/photos/" + photo)).andExpect(status().isOk());
		as(bea, get(shared)).andExpect(status().isOk());

		// The link opens nothing else.
		mvc.perform(get(project)).andExpect(status().isUnauthorized());
		mvc.perform(get("/api/my/projects")).andExpect(status().isUnauthorized());
	}

	@Test
	void aLinkDoesNotOpenPhotosOfAnotherProject() throws Exception {
		String shared = "/api/shared/" + share();
		project = "/api/my/projects/" + create(adi, "Secret project");
		long secretPhoto = addPhoto(adi, picture("jpg", 40, 20));

		mvc.perform(get(shared + "/photos/" + secretPhoto)).andExpect(status().isNotFound());
	}

	@Test
	void aLinkThatIsSwitchedOffStopsWorkingForGood() throws Exception {
		String first = share();
		assertThat(share()).as("sharing twice keeps the link").isEqualTo(first);

		as(adi, delete(project + "/share-link")).andExpect(status().isNoContent());
		mvc.perform(get("/api/shared/" + first)).andExpect(status().isNotFound());

		assertThat(share()).isNotEqualTo(first);
		mvc.perform(get("/api/shared/" + first)).andExpect(status().isNotFound());
		mvc.perform(get("/api/shared/made-up")).andExpect(status().isNotFound());
	}

	@Test
	void aPhotoIsTurnedUprightAndLosesItsHiddenDetails() throws Exception {
		byte[] original = withExif(picture("jpg", 40, 20));
		assertThat(hasText(original, "GPS-SECRET")).isTrue();

		byte[] stored = as(adi, get(project + "/photos/" + addPhoto(adi, original))).andReturn()
			.getResponse()
			.getContentAsByteArray();

		assertThat(hasText(stored, "GPS-SECRET")).isFalse();
		assertThat(hasText(stored, "Exif")).isFalse();
		BufferedImage picture = ImageIO.read(new ByteArrayInputStream(stored));
		assertThat(picture.getWidth()).isEqualTo(20);
		assertThat(picture.getHeight()).isEqualTo(40);
	}

	@Test
	void aBigPhotoIsMadeSmaller() throws Exception {
		byte[] stored = as(adi, get(project + "/photos/" + addPhoto(adi, picture("png", 3200, 1000)))).andReturn()
			.getResponse()
			.getContentAsByteArray();

		assertThat(ImageIO.read(new ByteArrayInputStream(stored)).getWidth()).isEqualTo(1600);
	}

	@Test
	void refusesFilesThatAreNotPhotos() throws Exception {
		for (byte[] file : List.of("<script>alert(1)</script>".getBytes(StandardCharsets.UTF_8), new byte[0],
				picture("gif", 10, 10), Arrays.copyOf(picture("jpg", 400, 400), 300))) {
			as(adi, multipart(project + "/photos").file(upload(file))).andExpect(status().isBadRequest());
		}
	}

	@Test
	void refusesAnEleventhPhoto() throws Exception {
		for (int i = 0; i < 10; i++) {
			addPhoto(adi, picture("jpg", 10, 10));
		}
		as(adi, multipart(project + "/photos").file(upload(picture("jpg", 10, 10)))).andExpect(status().isConflict());
	}

	@Test
	void deletingAlsoRemovesTheFiles() throws Exception {
		long filesBefore = countFiles();
		long first = addPhoto(adi, picture("jpg", 10, 10));
		addPhoto(adi, picture("jpg", 10, 10));
		assertThat(countFiles()).isEqualTo(filesBefore + 2);

		as(adi, delete(project + "/photos/" + first)).andExpect(status().isNoContent());
		assertThat(countFiles()).isEqualTo(filesBefore + 1);
		as(adi, delete(project));
		assertThat(countFiles()).isEqualTo(filesBefore);
	}

	private long create(AccountUser who, String title, Object... parts) throws Exception {
		return id(as(who, body(post("/api/my/projects"), details(title, parts))));
	}

	private long addPhoto(AccountUser who, byte[] picture) throws Exception {
		return id(as(who, multipart(project + "/photos").file(upload(picture))));
	}

	private static long id(ResultActions created) throws Exception {
		String response = created.andExpect(status().isCreated()).andReturn().getResponse().getContentAsString();
		return JsonPath.<Number>read(response, "$.id").longValue();
	}

	private String share() throws Exception {
		return JsonPath.read(as(adi, post(project + "/share-link")).andReturn().getResponse().getContentAsString(),
				"$.token");
	}

	private Map<String, Object> part(String name, int quantity) {
		return Map.of("partId", jdbc.queryForObject("SELECT id FROM part_types WHERE name = ?", Long.class, name),
				"quantity", quantity);
	}

	private static Map<String, Object> details(String title, Object... parts) {
		return Map.of("title", title, "description", "", "parts", List.of(parts));
	}

	private AbstractMockHttpServletRequestBuilder<?> body(AbstractMockHttpServletRequestBuilder<?> request,
			Object body) {
		return request.contentType(MediaType.APPLICATION_JSON).content(json.writeValueAsString(body));
	}

	private ResultActions as(AccountUser who, AbstractMockHttpServletRequestBuilder<?> request) throws Exception {
		return mvc.perform(request.with(user(who)).with(csrf()));
	}

	private static MockMultipartFile upload(byte[] file) {
		return new MockMultipartFile("photo", "../../photo.jpg", "image/jpeg", file);
	}

	private static byte[] picture(String format, int width, int height) throws IOException {
		ByteArrayOutputStream file = new ByteArrayOutputStream();
		ImageIO.write(new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB), format, file);
		return file.toByteArray();
	}

	/** Adds what a phone adds: "held sideways" (orientation 6), and some text standing in for the location. */
	private static byte[] withExif(byte[] jpeg) throws IOException {
		byte[] secret = "GPS-SECRET".getBytes(StandardCharsets.US_ASCII);
		ByteArrayOutputStream exif = new ByteArrayOutputStream();
		exif.write("Exif\0\0".getBytes(StandardCharsets.US_ASCII));
		exif.write(new byte[] { 'M', 'M', 0, 42, 0, 0, 0, 8, 0, 1, 1, 0x12, 0, 3, 0, 0, 0, 1, 0, 6, 0, 0, 0, 0, 0, 0 });
		exif.write(secret);
		ByteArrayOutputStream file = new ByteArrayOutputStream();
		file.write(jpeg, 0, 2);
		file.write(new byte[] { (byte) 0xFF, (byte) 0xE1, 0, (byte) (exif.size() + 2) });
		file.write(exif.toByteArray());
		file.write(jpeg, 2, jpeg.length - 2);
		return file.toByteArray();
	}

	private static boolean hasText(byte[] file, String text) {
		return new String(file, StandardCharsets.ISO_8859_1).contains(text);
	}

	private static long countFiles() throws IOException {
		try (Stream<Path> files = Files.list(photoFolder)) {
			return files.count();
		}
	}

}
