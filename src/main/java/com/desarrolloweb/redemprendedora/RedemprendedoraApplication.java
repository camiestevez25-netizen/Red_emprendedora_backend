package com.desarrolloweb.redemprendedora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling // libera las reservas cuyo plazo de pago venció
public class RedemprendedoraApplication {

	public static void main(String[] args) {
		SpringApplication.run(RedemprendedoraApplication.class, args);
	}

}