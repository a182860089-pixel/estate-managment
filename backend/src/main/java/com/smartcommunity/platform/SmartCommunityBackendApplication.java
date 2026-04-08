package com.smartcommunity.platform;

import com.smartcommunity.platform.config.AppProperties;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.EnableConfigurationProperties;

@SpringBootApplication
@EnableConfigurationProperties(AppProperties.class)
public class SmartCommunityBackendApplication {

	public static void main(String[] args) {
		SpringApplication.run(SmartCommunityBackendApplication.class, args);
	}

}

