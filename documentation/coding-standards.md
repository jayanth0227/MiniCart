

\# MiniCart – Coding Standards and Development Guidelines



\## 1. Purpose



This document defines coding standards and development guidelines for the MiniCart e-commerce microservices project.



All developers must follow these standards to maintain code consistency, readability, maintainability, security, and quality.



\## 2. General Coding Principles



\- Write clean, readable, and maintainable code.

\- Follow Single Responsibility Principle.

\- Avoid unnecessary code duplication.

\- Use meaningful names for classes, methods, and variables.

\- Keep business logic separate from controllers.

\- Handle exceptions properly.

\- Write tests for important business functionality.

\- Avoid hardcoded configuration values.

\- Remove unused imports and unnecessary code.

\- Document complex business logic where required.



\## 3. Java Naming Conventions



| Element | Convention | Example |

|---|---|---|

| Class | PascalCase | ProductService |

| Interface | PascalCase | ProductRepository |

| Method | camelCase | getProductById() |

| Variable | camelCase | productName |

| Constant | UPPER\_SNAKE\_CASE | MAX\_RETRY\_COUNT |

| Package | lowercase | com.minicart.product |



Additional guidelines:



\- Class names should represent responsibilities.

\- Method names should describe actions.

\- Boolean variables should use meaningful names such as `isActive` or `hasStock`.

\- Avoid unclear abbreviations.



\## 4. Package Structure



Each Spring Boot microservice should follow a consistent layered package structure.



Example:



```text

src/main/java/com/minicart/product/

├── controller/

├── service/

├── repository/

├── entity/

├── dto/

│   ├── request/

│   └── response/

├── exception/

├── config/

└── ProductServiceApplication.java

```



Responsibilities:



| Package | Responsibility |

|---|---|

| controller | Handle incoming HTTP requests |

| service | Implement business logic |

| repository | Handle database operations |

| entity | Represent persistence models |

| dto | Define request and response objects |

| exception | Handle application exceptions |

| config | Maintain application configuration |



The exact package structure may be extended when a service requires additional components.



\## 5. Layered Architecture Standards



\### 5.1 Controller Layer



\- Handle HTTP requests and responses.

\- Validate incoming request data.

\- Delegate business operations to service classes.

\- Avoid database access directly.

\- Avoid placing business logic inside controllers.



\### 5.2 Service Layer



\- Implement business rules.

\- Coordinate repository operations.

\- Handle service-level validation.

\- Communicate with other microservices through defined APIs.

\- Maintain transaction boundaries where appropriate.



\### 5.3 Repository Layer



\- Handle database interactions.

\- Use appropriate Spring Data repositories.

\- Keep business logic outside repositories.

\- Use meaningful query method names.



\## 6. DTO and Entity Standards



\- Use DTOs for API request and response payloads.

\- Do not expose persistence entities directly through public APIs.

\- Keep request DTOs and response DTOs separate where appropriate.

\- Validate incoming DTOs using Bean Validation.

\- Use clear field names.

\- Avoid exposing sensitive information.



Example:



```java

public class CreateProductRequest {



&#x20;   @NotBlank

&#x20;   private String name;



&#x20;   @Positive

&#x20;   private BigDecimal price;



&#x20;   @PositiveOrZero

&#x20;   private Integer stockQuantity;

}

```



\## 7. REST API Standards



All REST endpoints must follow the standards defined in:



`documentation/rest-api-standards.md`



Developers must follow:



\- Resource-based endpoint naming.

\- Correct HTTP methods.

\- Standard HTTP status codes.

\- Consistent JSON response structures.

\- Request validation.

\- API versioning.

\- Meaningful error responses.



\## 8. Exception Handling



\- Use centralized exception handling.

\- Use custom exceptions for meaningful business failures.

\- Avoid swallowing exceptions silently.

\- Never return stack traces to API clients.

\- Provide meaningful error messages and application error codes.

\- Log unexpected failures appropriately.



Spring Boot applications should use `@RestControllerAdvice` where applicable.



\## 9. Logging Standards



MiniCart services should use SLF4J with Logback.



Logging guidelines:



| Level | Usage |

|---|---|

| ERROR | Unexpected failures and critical errors |

| WARN | Recoverable issues and suspicious conditions |

| INFO | Important application events |

| DEBUG | Detailed diagnostic information |



Additional rules:



\- Do not use `System.out.println()` for application logging.

\- Never log passwords, access tokens, or secrets.

\- Avoid excessive logging inside loops.

\- Include useful identifiers and correlation IDs where available.



\## 10. Database Standards



\- Follow Database-per-Service architecture.

\- Each microservice owns its database.

\- Do not access another service's database directly.

\- Use meaningful database and collection names.

\- Validate data before persistence.

\- Use appropriate indexes where required.

\- Handle database exceptions properly.

\- Avoid storing sensitive information in plain text.



Refer to:



`documentation/database-architecture.md`



\## 11. Security Standards



\- Hash passwords using BCrypt.

\- Use JWT-based authentication.

\- Apply role-based authorization.

\- Validate all external input.

\- Never hardcode credentials or secrets.

\- Keep sensitive configuration outside source control.

\- Follow secure API and database access practices.

\- Do not expose sensitive user information in responses or logs.



\## 12. Unit Testing Standards



Testing framework:



\- JUnit 5

\- Mockito

\- Spring Boot Test

\- JaCoCo for code coverage



Guidelines:



\- Write unit tests for important business logic.

\- Test successful and failure scenarios.

\- Mock external dependencies where appropriate.

\- Test request validation.

\- Test exception handling.

\- Write integration tests for important service interactions.

\- Ensure tests are repeatable and independent.



Test naming example:



```java

@Test

void shouldReturnProductWhenValidIdIsProvided() {

&#x20;   // Test implementation

}

```



\## 13. Git Commit Conventions



Use meaningful commit messages following Conventional Commits.



| Prefix | Purpose |

|---|---|

| feat | New feature |

| fix | Bug fix |

| docs | Documentation |

| refactor | Code restructuring |

| test | Test changes |

| chore | Maintenance tasks |

| build | Build configuration |

| ci | CI/CD changes |



Examples:



```text

feat: add product creation API

fix: resolve invalid JWT validation

docs: update API documentation

test: add product service unit tests

refactor: improve order service structure

chore: update project configuration

```



\## 14. Branching and Pull Request Standards



MiniCart follows a branch-based GitHub workflow.



\- Keep `main` stable.

\- Create separate branches for assigned tasks.

\- Use meaningful branch names.

\- Avoid committing directly to `main`.

\- Push changes to the remote repository.

\- Create Pull Requests targeting `main`.

\- The primary repository owner performs the final merge.



Example branch names:



```text

feature/user-registration

feature/product-management

fix/cart-validation

docs/api-standards

test/order-service

```



\## 15. Code Review Checklist



Before requesting a Pull Request merge, verify:



\- \[ ] Code follows project naming conventions.

\- \[ ] Business logic is separated from controllers.

\- \[ ] No unnecessary code duplication exists.

\- \[ ] Request validation is implemented.

\- \[ ] Exceptions are handled properly.

\- \[ ] Sensitive information is not committed.

\- \[ ] Relevant tests are added or updated.

\- \[ ] Tests pass successfully.

\- \[ ] API documentation is updated where required.

\- \[ ] No unrelated files are included in the PR.



\## 16. Code Quality



The project should progressively introduce:



\- Maven build validation.

\- JUnit test execution.

\- JaCoCo coverage reports.

\- SonarQube code quality analysis.

\- GitHub Actions CI workflows.



Quality checks should be integrated into the development pipeline as the services are implemented.



\## 17. Documentation Standards



\- Maintain architecture documentation.

\- Document API contracts.

\- Update setup instructions when configurations change.

\- Use Markdown for project documentation.

\- Keep examples consistent with actual implementation.

\- Avoid documenting planned functionality as already implemented.



\## 18. Conclusion



These coding standards establish common development practices for MiniCart.



Following these guidelines will improve consistency across microservices, simplify collaboration, reduce maintenance effort, and support professional software development practices.



