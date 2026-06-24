package com.wardiusz.atiperatask;

import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;

@Component
public final class GithubClient {

    private final RestClient githubRestClient;

    GithubClient(RestClient githubRestClient) {
        this.githubRestClient = githubRestClient;
    }

    List<RepoDto> fetchUserRepos(String username) {
        try {
            return githubRestClient.get()
                    .uri("/users/{username}/repos", username)
                    .retrieve()
                    .body(new ParameterizedTypeReference<>(){});
        } catch (HttpClientErrorException.NotFound exception) {
            throw new UserNotFoundException(username);
        }
    }

    List<BranchDto> fetchRepoBranches(String owner, String repository) {
        return githubRestClient.get()
                .uri("/repos/{owner}/{repository}/branches", owner, repository)
                .retrieve()
                .body(new ParameterizedTypeReference<>() {});
    }
}
