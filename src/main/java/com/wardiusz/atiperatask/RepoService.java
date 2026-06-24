package com.wardiusz.atiperatask;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RepoService {
    private final GithubClient githubClient;

    public RepoService(GithubClient githubClient) {
        this.githubClient = githubClient;
    }

    public List<RepoResponse> getUserRepos(String username) {
        return githubClient.fetchUserRepos(username).stream()
                .filter(repository -> !repository.fork())
                .map(this::toRepoResponse)
                .toList();
    }

    private RepoResponse toRepoResponse(RepoDto repository) {
        List<BranchResponse> branches = githubClient
                .fetchRepoBranches(repository.owner().login(), repository.name())
                .stream()
                .map(branch -> new BranchResponse(branch.name(), branch.commit().sha()))
                .toList();
        return new RepoResponse(repository.name(), repository.owner().login(), branches);
    }
}
