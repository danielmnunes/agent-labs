package com.example.javaapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SpringBootApplication
public class JavaAppApplication {

	@GetMapping("/")
	String home() {
		return "Hello from java-app";
	}

	public static void main(String[] args) {
		SpringApplication.run(JavaAppApplication.class, args);
	}

}
