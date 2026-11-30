package com.skillup.api.rest;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Componente class que implementa Api Skillup Application en la API SkillUp.
 *
 * <p>Forma parte de la arquitectura modular del backend de SkillUp (Spring Boot / Azure SQL).</p>
 */
@SpringBootApplication
public class ApiSkillupApplication {

	/**
	 * Main.
	 * @param args parámetro de entrada (args).
	 */
	public static void main(String[] args) {
		SpringApplication.run(ApiSkillupApplication.class, args);
	}

}
