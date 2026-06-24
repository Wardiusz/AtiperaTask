# Atipera Task - GitHub Repository API

> A small Spring Boot service that proxies the GitHub REST API and lists a user's
non-fork repositories together with each branch and its last commit SHA.

---

## Tech Stack

| Layer        | Technology          |
|--------------|---------------------|
| Language     | Java 25             |
| Framework    | Spring Boot 4.1.0   |
| Build tool   | Gradle (Kotlin DSL) |
| API style    | REST                |
| Testing      | WireMock            |

---

## Structure

- `RepoController` — exposes the endpoint
- `RepoService` — filters non-forks and maps to the response model
- `GithubClient` — calls the GitHub API, maps a missing user to a 404
- `GlobalExceptionHandler` — turns `UserNotFoundException` into the 404 body
- `*Dto` — GitHub-facing models  `*Response` / `ApiExceptionResponse` — exposed models

---

## Endpoint

```
GET /api/v1/repos/{username}
```

**200 OK** - list of the user's non-fork repositories:

```json
[
  {
    "repositoryName": "spring-app",
    "ownerLogin": "julian",
    "branches": [
      { "name": "main", "lastCommitSha": "a1b2c3.." },
      { "name": "develop", "lastCommitSha": "d4e5f6.." }
    ]
  }
]
```

**404 Not Found** - when the GitHub user does not exist:

```json
{
  "status": 404,
  "message": "User 'moris' was not found"
}
```

---

## Run

```bash
./gradlew bootRun
```

Then, for example:

```bash
curl http://localhost:8080/api/v1/repos/wardiusz
```

---

## Test

```bash
./gradlew test
```

Two WireMock-based integration tests cover the listing (forks filtered out) and
the 404 case.