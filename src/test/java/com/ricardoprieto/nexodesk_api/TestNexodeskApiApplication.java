package com.ricardoprieto.nexodesk_api;

import org.springframework.boot.SpringApplication;

public class TestNexodeskApiApplication {

	public static void main(String[] args) {
		SpringApplication.from(NexodeskApiApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
