package org.flexitech.projects.ecommerce.admin;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;

@SpringBootApplication(scanBasePackages = "org.flexitech.projects.ecommerce")
@EntityScan(basePackages = "org.flexitech.projects.ecommerce.persistence.entities")
@EnableJpaRepositories(basePackages = "org.flexitech.projects.ecommerce.persistence.repositories")
public class AdminApplication {

	public static void main(String[] args) {
		SpringApplication.run(AdminApplication.class, args);
	}

}
