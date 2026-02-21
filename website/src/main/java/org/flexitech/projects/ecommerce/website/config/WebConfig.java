package org.flexitech.projects.ecommerce.website.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer{

	@Value("${image.path}")
	private String imagePath;
	
	@Value("${image.context.path}")
	private String imageContextPath;
	
	@Override
	public void addResourceHandlers(ResourceHandlerRegistry registry) {
		registry.addResourceHandler(imageContextPath + "**")
		.addResourceLocations("file:" + imagePath + "/");
	}
	
	@Bean
	public String imagePath(){
		return imagePath;
	}
	
	@Bean
	public String imageContextPath(){
		return imageContextPath;
	}
}
