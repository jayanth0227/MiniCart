\# MiniCart – JUnit 5 and Mockito Testing Standards



\## 1. Purpose



This document establishes common unit testing standards for all five MiniCart microservices:



\- Auth Service

\- Product Service

\- Cart Service

\- Order Service

\- API Gateway



The objective is to maintain consistent, reliable, and maintainable automated tests across the project.



\## 2. Testing Framework and Dependencies



MiniCart uses the following testing technologies:



| Technology | Purpose |

|---|---|

| JUnit 5 | Unit test execution and assertions |

| Mockito | Mocking dependencies and verifying interactions |

| Spring Boot Test | Spring application testing support |

| Maven Surefire | Running tests during Maven builds |



\### Dependency Configuration



The services use the Spring Boot testing starter:



`spring-boot-starter-test`



This starter provides the required JUnit Jupiter, Mockito, and Spring Boot testing libraries through managed transitive dependencies.



\*\*Important:\*\* Avoid adding duplicate JUnit or Mockito dependencies unless a specific requirement justifies them.



Spring Boot parent dependency management also manages the Maven Surefire plugin version.



\## 3. Test Package Structure



Test classes must be maintained under:



`src/test/java`



The package structure should mirror the corresponding production source structure.



Example:



```text

src

├── main

│   └── java

│       └── com

│           └── minicart

│               ├── controller

│               ├── service

│               ├── repository

│               └── exception

│

└── test

&#x20;   └── java

&#x20;       └── com

&#x20;           └── minicart

&#x20;               ├── controller

&#x20;               ├── service

&#x20;               ├── repository

&#x20;               └── exception

```



Each service must maintain its own independent test classes.



\## 4. Test Naming Convention



Use descriptive test class and method names.



\### Test Class Naming



Test class names should end with `Test`.



Examples:



\- `AuthServiceApplicationTests`

\- `GlobalExceptionHandlerTest`

\- `ProductServiceTest`

\- `CartServiceTest`

\- `OrderServiceTest`



\### Test Method Naming



Use the following naming pattern:



`methodName\_condition\_expectedResult`



Examples:



\- `createUser\_validRequest\_returnsUser`

\- `login\_invalidPassword\_throwsException`

\- `getProduct\_existingId\_returnsProduct`

\- `deleteProduct\_nonExistingId\_throwsException`



Test names must clearly explain the scenario and expected outcome.



\## 5. Arrange – Act – Assert (AAA) Pattern



Every unit test should follow the AAA structure.



\### Arrange



Prepare test data and configure mocks.



\### Act



Execute the method or operation being tested.



\### Assert



Verify the expected result and behavior.



Example:



```java

@Test

void addNumbers\_validInputs\_returnsSum() {



&#x20;   // Arrange

&#x20;   int firstNumber = 10;

&#x20;   int secondNumber = 20;



&#x20;   // Act

&#x20;   int result = firstNumber + secondNumber;



&#x20;   // Assert

&#x20;   assertEquals(30, result);

}

```



Keep tests simple, readable, and focused on one behavior.



\## 6. Mockito Standards



Mockito must be used to isolate the class under test from its dependencies.



Common Mockito annotations and methods:



| Mockito Feature | Purpose |

|---|---|

| `@Mock` | Creates a mock dependency |

| `@InjectMocks` | Injects mocks into the class under test |

| `@ExtendWith(MockitoExtension.class)` | Enables Mockito with JUnit 5 |

| `when()` | Defines mock behavior |

| `thenReturn()` | Defines the expected mock response |

| `thenThrow()` | Simulates an exception |

| `verify()` | Verifies dependency interactions |

| `any()` | Matches an argument of any value |



Example:



```java

@ExtendWith(MockitoExtension.class)

class ProductServiceTest {



&#x20;   @Mock

&#x20;   private ProductRepository productRepository;



&#x20;   @InjectMocks

&#x20;   private ProductService productService;



&#x20;   @Test

&#x20;   void getProduct\_existingId\_returnsProduct() {



&#x20;       // Arrange

&#x20;       String productId = "101";



&#x20;       Product product = new Product();

&#x20;       when(productRepository.findById(productId))

&#x20;               .thenReturn(Optional.of(product));



&#x20;       // Act

&#x20;       Product result = productService.getProduct(productId);



&#x20;       // Assert

&#x20;       assertNotNull(result);



&#x20;       verify(productRepository).findById(productId);

&#x20;   }

}

```



This is an illustrative example for future business logic implementation.



\## 7. Unit Testing Guidelines



\### Service Layer



Service tests should verify:



\- Business logic and calculations.

\- Valid and invalid input handling.

\- Expected return values.

\- Exception handling.

\- Repository interactions.

\- External dependency interactions through mocks.



\### Controller Layer



Controller tests should verify:



\- HTTP status codes.

\- Request and response structures.

\- Input validation.

\- Successful API scenarios.

\- Invalid request scenarios.

\- Error responses.



Use appropriate Spring MVC or WebFlux testing support depending on the service.



\### Repository Layer



Repository tests should verify:



\- Database queries.

\- Entity persistence and retrieval.

\- Query conditions.

\- Database-specific behavior.



Use suitable database testing support when repository integration tests are introduced. Do not treat a mocked repository as a real database test.



\## 8. Positive and Negative Test Scenarios



Tests should cover both successful and failure scenarios.



| Scenario Type | Example |

|---|---|

| Positive | Valid user registration |

| Positive | Existing product retrieval |

| Positive | Successful cart operation |

| Negative | Invalid login credentials |

| Negative | Product not found |

| Negative | Invalid request data |

| Negative | Unexpected dependency failure |



Each important business operation should have appropriate positive and negative test coverage.



\## 9. Test Isolation and Best Practices



Follow these rules:



1\. Every test must run independently.

2\. Do not depend on execution order.

3\. Avoid real external API calls in unit tests.

4\. Mock database and service dependencies when testing business logic.

5\. Do not use real AWS requests in unit tests.

6\. Keep test data controlled and predictable.

7\. Avoid unnecessary shared mutable test data.

8\. Verify interactions only when they are relevant to the expected behavior.

9\. Use meaningful assertions.

10\. Do not write tests that depend on another test's execution.



\## 10. Maven Test Execution



Run commands from the individual service directory.



\### Run All Tests



```powershell

.\\mvnw.cmd test

```



\### Clean and Run Tests



```powershell

.\\mvnw.cmd clean test

```



\### Run a Specific Test Class



```powershell

.\\mvnw.cmd -Dtest=GlobalExceptionHandlerTest test

```



\### Package the Application



```powershell

.\\mvnw.cmd clean package

```



\## 11. Maven Surefire Reports



Maven Surefire generates test execution reports automatically.



Report directory:



`target/surefire-reports/`



Common report files:



\- `TEST-\*.xml`

\- `\*.txt`



These reports contain:



\- Total tests executed.

\- Successful tests.

\- Failed tests.

\- Skipped tests.

\- Failure details.



Developers should inspect these reports when tests fail.



\## 12. Current Testing Implementation



The following tests have been implemented across the five services.



| Service | Test Classes / Coverage | Tests Passed |

|---|---|---:|

| Auth Service | Application context and exception handler | 6 |

| Product Service | Application context and exception handler | 6 |

| Cart Service | Application context, exception handler and DynamoDB configuration | 7 |

| Order Service | Application context and exception handler | 6 |

| API Gateway | Application context and route registration/destination checks | 3 |

| \*\*Total\*\* | \*\*Five microservices\*\* | \*\*28\*\* |



\### Current Validation



\- JUnit 5 test execution verified.

\- Mockito dependencies verified.

\- Spring Boot Test dependencies verified.

\- Maven Surefire configuration verified.

\- All five service test builds completed successfully.

\- Total of 28 tests passed.



\### Current Coverage Limitations



At this stage, the project does not yet contain implemented business controllers, services, or repositories for most of the planned e-commerce operations.



Therefore, business logic unit tests will be added as those components are developed.



The API Gateway tests currently verify application context loading, route registration count, and destination URIs. They do not yet verify route path predicates or actual HTTP forwarding.



The Cart DynamoDB configuration test validates client configuration without making a real AWS request.



\## 13. Future Testing Improvements



As MiniCart development progresses, the team should introduce:



\- Service-layer business logic tests.

\- Controller/API tests.

\- Repository integration tests.

\- Validation and security tests.

\- JaCoCo code coverage.

\- SonarQube quality analysis.

\- End-to-end testing.



These are future improvements and are not part of the current JUnit 5 and Mockito standards implementation.



\## 14. Conclusion



All MiniCart microservices follow a common testing foundation using JUnit 5, Mockito, Spring Boot Test, and Maven Surefire.



Developers must maintain readable, independent, and reliable tests. Every new business feature should include appropriate automated tests before its changes are merged into the main branch.



\*\*Document:\*\* JUnit 5 and Mockito Testing Standards  

\*\*Project:\*\* MiniCart  

\*\*Scope:\*\* All five microservices

