package com.curetrace.cure_trace_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient cpicRestClient() {
        return RestClient.builder()
                .baseUrl("https://api.cpicpgx.org/v1")
                .build();
    }
}