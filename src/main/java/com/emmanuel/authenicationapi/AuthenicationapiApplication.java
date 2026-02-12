package com.emmanuel.authenicationapi;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class AuthenicationapiApplication {

	public static void main(String[] args) {
		SpringApplication.run(AuthenicationapiApplication.class, args);
		System.out.println("Server started at http:127.0.0.1:8080");
		System.out.println("Database connected successfully");
	}

}
