package com.example.system_zarzadzania_wydarzeniami;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Główna klasa uruchamiająca aplikację System Zarządzania Wydarzeniami.
 * <p>
 * Adnotacja {@link SpringBootApplication} oznacza konfigurację aplikacji Spring Boot.
 * Adnotacja {@link EnableScheduling} włącza obsługę planowanych zadań (schedulerów).
 */
@EnableScheduling
@SpringBootApplication
public class SystemZarzadzaniaWydarzeniamiApplication {

	/**
	 * Punkt startowy aplikacji.
	 *
	 * @param args argumenty linii komend
	 */
	public static void main(String[] args) {
		SpringApplication.run(SystemZarzadzaniaWydarzeniamiApplication.class, args);
	}
}

