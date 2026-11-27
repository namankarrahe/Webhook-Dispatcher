package com.webhook.dispatcher.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.web.client.RestClient;

import java.net.http.HttpClient;
import java.time.Duration;
import java.util.concurrent.Executors;

@Configuration
public class RestClientConfig {

    @Bean
    public RestClient webhookRestClient() {
        // 1. Create a Java 21 HttpClient explicitly backed by a Virtual Thread Executor
        HttpClient httpClient = HttpClient.newBuilder()
                .executor(Executors.newVirtualThreadPerTaskExecutor())
                .connectTimeout(Duration.ofSeconds(5)) // Don't wait forever to connect
                .build();

        // 2. Wrap it for Spring
        JdkClientHttpRequestFactory factory = new JdkClientHttpRequestFactory(httpClient);
        factory.setReadTimeout(Duration.ofSeconds(10)); // Max time to wait for a response

        // 3. Build the Spring RestClient
        return RestClient.builder()
                .requestFactory(factory)
                .build();
    }
}