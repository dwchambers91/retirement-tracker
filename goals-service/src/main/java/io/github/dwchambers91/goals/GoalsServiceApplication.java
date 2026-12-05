package io.github.dwchambers91.goals;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

// starting point for the whole service
// SpringBootApplication turns on three things
// component scanning finds my Service RestController etc in this package and below
// auto configuration sets up tomcat jpa h2 hikari etc based on whats in the pom
// and it marks this class as the configuration class
@SpringBootApplication
public class GoalsServiceApplication {

	// starts spring and the embedded tomcat server on port 8081
	public static void main(String[] args) {
		SpringApplication.run(GoalsServiceApplication.class, args);
	}

}
