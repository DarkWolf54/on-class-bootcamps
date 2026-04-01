package com.training.on_class.infrastructure.adapters.external.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Value("${microservices.capacities.url}")
    private String capacityWebClient;

    @Bean
    public WebClient capacityWebClient() {
        return WebClient.builder()
          .baseUrl(capacityWebClient)
          .build();
    }
}