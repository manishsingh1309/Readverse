package com.readverse;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

/**
 * Main entry point for ReadVerse
 * A smart platform for discovering, reviewing, and sharing literary masterpieces
 * 
 * @author Manish Singh Chouhan
 * @version 2.0
 * @since January 2026
 */
@SpringBootApplication
@EnableJpaAuditing
public class ReadVerseApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReadVerseApplication.class, args);
		System.out.println("==============================================");
		System.out.println("ReadVerse Platform Started Successfully");
		System.out.println("Access API Documentation at: http://localhost:8080/swagger-ui.html");
		System.out.println("==============================================");
	}
}
