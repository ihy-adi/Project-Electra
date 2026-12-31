package io.github.ihyadi.electra;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class ElectraApplicationTests {

	@Test
	void contextLoads() {
	}

}
