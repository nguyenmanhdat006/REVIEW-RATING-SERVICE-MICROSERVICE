package com.ecommerce.review_rating;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class ReviewRatingApplication {

	public static void main(String[] args) {
		SpringApplication.run(ReviewRatingApplication.class, args);
	}

}
