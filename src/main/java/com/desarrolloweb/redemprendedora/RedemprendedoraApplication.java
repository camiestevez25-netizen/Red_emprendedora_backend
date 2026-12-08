package com.desarrolloweb.redemprendedora;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync //los mails se mandan en segundo plano para no frenar las respuestas
public class RedemprendedoraApplication {

	public static void main(String[] args) {
		SpringApplication.run(RedemprendedoraApplication.class, args);
	}

}