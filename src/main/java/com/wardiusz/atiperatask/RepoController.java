package com.wardiusz.atiperatask;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/repos")
public class RepoController {
    private final RepoService repositoryService;

    RepoController(RepoService repositoryService) {
        this.repositoryService = repositoryService;
    }

    @GetMapping("{username}")
    List<RepoResponse> listUserRepositories(@PathVariable String username) {
        return repositoryService.getUserRepos(username);
    }
}

