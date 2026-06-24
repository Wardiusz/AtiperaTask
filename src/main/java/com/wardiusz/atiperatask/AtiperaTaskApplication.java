package com.wardiusz.atiperatask;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

@SpringBootApplication
public class AtiperaTaskApplication {

    static void main(String[] args) {
        SpringApplication.run(AtiperaTaskApplication.class, args);
    }

    @Bean
    RestClient githubRestClient(@Value("${github.api.base-url}") String baseUrl) {
        return RestClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.ACCEPT, "application/vnd.github+json")
                .defaultHeader(HttpHeaders.USER_AGENT, "github-repositories-app")
                .build();
    }
}
