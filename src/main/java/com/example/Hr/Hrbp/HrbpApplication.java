package com.example.Hr.Hrbp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.scheduling.annotation.EnableScheduling;


@SpringBootApplication(scanBasePackages = {"com.example.GlobalException", "com.example.Hr.Hrbp"})
@ComponentScan(excludeFilters = @ComponentScan.Filter(
		type = FilterType.ASSIGNABLE_TYPE,
		classes = {com.example.Hr.Hrbp.emailOTPverification.UserController.class}
))
@EnableScheduling
public class HrbpApplication extends SpringBootServletInitializer{
     
	
	@Override
	protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
		return application.sources(HrbpApplication.class);
	}
	public static void main(String[] args) {
		SpringApplication.run(HrbpApplication.class, args);
	}

}
