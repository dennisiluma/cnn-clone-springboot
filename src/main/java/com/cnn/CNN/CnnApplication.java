package com.cnn.CNN;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
public class CnnApplication {

	public static void main(String[] args) {
		SpringApplication.run(CnnApplication.class, args);
	}

}
