package io.github.ihyadi.electra;

import org.springframework.boot.SpringApplication;

public class TestElectraApplication {

	public static void main(String[] args) {
		SpringApplication.from(ElectraApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
