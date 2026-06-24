package com.wardiusz.atiperatask;

import java.util.List;

public record RepoResponse(String repositoryName, String ownerLogin, List<BranchResponse> branches) {}
