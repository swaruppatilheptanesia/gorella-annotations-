package com.heptanesia.gorealla;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
public class GoreallaApplication {

	public static void main(String[] args) {
		SpringApplication.run(GoreallaApplication.class, args);
	}

}
