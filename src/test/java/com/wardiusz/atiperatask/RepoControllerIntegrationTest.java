package com.wardiusz.atiperatask;

import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import static com.github.tomakehurst.wiremock.client.WireMock.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "github.api.base-url=http://localhost:2137")
class RepoControllerIntegrationTest {

    private static final WireMockServer githubApi = new WireMockServer(2137);

    @Value("${local.server.port}")
    private int port;

    @BeforeAll
    static void startWireMock() {
        githubApi.start();
    }

    @AfterAll
    static void stopWireMock() {
        githubApi.stop();
    }

    @BeforeEach
    void resetWireMock() {
        githubApi.resetAll();
    }

    @Test
    void shouldListNonForkRepositoriesWithTheirBranches() {
        githubApi.stubFor(get(urlEqualTo("/users/julian/repos"))
                .willReturn(okJson("""
                        [
                          { "name": "spring-app", "fork": false, "owner": { "login": "julian" } },
                          { "name": "forked-lib", "fork": true,  "owner": { "login": "julian" } }
                        ]
                        """)));

        githubApi.stubFor(get(urlEqualTo("/repos/julian/spring-app/branches"))
                .willReturn(okJson("""
                        [
                          { "name": "main", "commit": { "sha": "a1b2c3" } },
                          { "name": "develop", "commit": { "sha": "d4e5f6" } }
                        ]
                        """)));

        RepoResponse[] repos = RestClient.create()
                .get()
                .uri("http://localhost:{port}/api/v1/repos/julian", port)
                .retrieve()
                .body(RepoResponse[].class);


        assertEquals(1, repos.length);
        assertEquals("spring-app", repos[0].repositoryName());
        assertEquals("julian", repos[0].ownerLogin());

        assertEquals(2, repos[0].branches().size());
        assertEquals("main", repos[0].branches().get(0).name());
        assertEquals("a1b2c3", repos[0].branches().get(0).lastCommitSha());
        assertEquals("develop", repos[0].branches().get(1).name());
        assertEquals("d4e5f6", repos[0].branches().get(1).lastCommitSha());
    }

    @Test
    void shouldReturn404WhenGithubUserDoesNotExist() {
        githubApi.stubFor(get(urlEqualTo("/users/moris/repos"))
                .willReturn(aResponse()
                        .withStatus(404)
                        .withHeader("Content-Type", "application/json")
                        .withBody("{ \"message\": \"Not Found\" }")));

        HttpClientErrorException exception = assertThrows(HttpClientErrorException.class, () ->
                RestClient.create()
                        .get()
                        .uri("http://localhost:{port}/api/v1/repos/moris", port)
                        .retrieve()
                        .body(String.class));

        assertEquals(404, exception.getStatusCode().value());
        assertTrue(exception.getResponseBodyAsString().contains("not found"));
    }
}