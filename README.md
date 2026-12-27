# Gym Management API

> **Archived.** Development continues in [Gym-Crm](https://github.com/RezusDarsus/Gym-Crm). See the [REST API module](https://github.com/RezusDarsus/Gym-Crm/tree/main/api) for setup, endpoints and tests. This repository preserves the standalone version.

A Spring Boot REST service for trainer and trainee registration, profile management and training sessions.

**Local learning project.** Despite the repository name, this revision checks passwords directly and issues no JWT. Use disposable local data. Password storage and request authentication need redesign before deployment.

## Run locally

1. Install JDK 17 or 21, Maven 3.9 and PostgreSQL. Create an empty database named `gym` on localhost port 5432. Give a dedicated local role permission to create tables in its schema.
2. Set `GYM_DB_USERNAME` and `GYM_DB_PASSWORD` in the environment of the process running the app. [JpaConfig](src/main/java/com/rezi/rest/config/JpaConfig.java) configures the data source and Hibernate schema updates.
3. Run `mvn clean test` from the repository root. Open the Maven project in your IDE and launch [com.rezi.rest.Main](src/main/java/com/rezi/rest/Main.java).
4. Try `curl http://localhost:8080/training-types`. The project includes springdoc and operation annotations. Check [OpenAPI JSON](http://localhost:8080/v3/api-docs) and [Swagger UI](http://localhost:8080/swagger-ui/index.html) on your local server.

## Requests and access

Register through a trainee or trainer POST. Send a JSON body with `username` and `password` to `POST /auth/login`. Success returns HTTP 200 with a message. Invalid credentials return 401. Protected requests check `X-Username` and `X-Password` independently. A valid user without permission for an operation can receive 403.

| Methods | Path | Purpose |
| --- | --- | --- |
| POST | /auth/login | Check credentials |
| PUT | /auth/change-password | Supply username, oldPassword and newPassword |
| POST | /trainees or /trainers | Register a profile |
| GET, PUT, PATCH | /trainees/{username} or /trainers/{username} | Read, update or change active status |
| DELETE | /trainees/{username} | Remove a trainee |
| GET | /trainees/{username}/trainings or /trainers/{username}/trainings | Filter session history |
| GET | /trainees/{username}/unassigned-trainers | List available trainers |
| POST | /training | Record a session for a trainer and trainee |
| GET | /training-types | List training types |

## Architecture and data model

[Controllers](src/main/java/com/rezi/rest/api) bind HTTP requests and check access. [Services](src/main/java/com/rezi/rest/service) implement business rules. [Spring Data repositories](src/main/java/com/rezi/rest/repository) persist [JPA entities](src/main/java/com/rezi/rest/entity) through Hibernate to PostgreSQL.

```mermaid
erDiagram
    USERS ||--o| TRAINEE : identifies
    USERS ||--o| TRAINER : identifies
    TRAINING_TYPE ||--o{ TRAINER : specialization
    TRAINEE ||--o{ TRAINING : attends
    TRAINER ||--o{ TRAINING : leads
    TRAINING_TYPE ||--o{ TRAINING : categorizes
```

## Test scope

The [JUnit suite](src/test/java) covers MVC requests, facade behaviour and service rules with mocks. The Java 21 verification run executed 66 tests with zero failures or skips. Database connectivity, live API documentation and an end-to-end deployment require separate checks.
