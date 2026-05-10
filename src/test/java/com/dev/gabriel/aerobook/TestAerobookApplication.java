package com.dev.gabriel.aerobook;

import org.springframework.boot.SpringApplication;

import com.dev.gabriel.aerobook.config.TestcontainersConfiguration;

public class TestAerobookApplication {

	public static void main(String[] args) {
		SpringApplication.from(AerobookApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
