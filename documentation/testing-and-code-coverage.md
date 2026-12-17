

\# MiniCart Testing and Code Coverage Standards



\## 1. Overview



MiniCart uses JUnit 5, Mockito and JaCoCo to maintain automated testing standards and measure code coverage across all five Spring Boot microservices.



\## 2. Testing Tools



| Tool | Purpose |

|---|---|

| JUnit 5 | Unit testing framework |

| Mockito | Mocking dependencies |

| JaCoCo | Code coverage measurement |

| Maven Surefire | Test execution and reports |

| GitHub Actions | Automated CI execution |



\## 3. JaCoCo Configuration



JaCoCo Maven Plugin version: 0.8.16



Java version: 21



Configured services:



\- API Gateway

\- Auth Service

\- Product Service

\- Cart Service

\- Order Service



Each service generates HTML and XML coverage reports during Maven `verify`.



\## 4. Coverage Metrics



| Metric | Description |

|---|---|

| Instruction Coverage | Percentage of executed bytecode instructions |

| Line Coverage | Percentage of executed source lines |

| Branch Coverage | Percentage of executed decision branches |

| Method Coverage | Percentage of methods executed |

| Class Coverage | Percentage of classes executed |



\## 5. Coverage Target



Initial project coverage target: 80%.



The target is configured using:



`jacoco.coverage.minimum=0.80`



This is currently a configurable Maven property. It is not an enforced JaCoCo verification rule. Builds will not fail solely because coverage is below 80%.



Coverage improvements should focus on uncovered business logic, exception handling, validation and service-layer behavior.



\## 6. Generate Coverage Reports



Run the following command from an individual service directory:



`.\\mvnw.cmd clean verify`



Reports are generated under:



`target/site/jacoco/`



Important report files:



\- `target/site/jacoco/index.html`

\- `target/site/jacoco/jacoco.xml`



Open `index.html` in a browser to inspect coverage details.



\## 7. GitHub Actions Integration



The MiniCart CI workflow executes all five services using a Maven build matrix.



For every service, CI:



1\. Checks out the source code.

2\. Sets up Java 21.

3\. Configures required CI databases.

4\. Executes Maven `clean verify`.

5\. Generates JaCoCo reports.

6\. Uploads Surefire and JaCoCo reports as GitHub Actions artifacts.



Artifact retention: 14 days.



Artifact naming convention:



`<service-name>-test-and-coverage-reports`



\## 8. Report Locations



| Service | Report Location |

|---|---|

| API Gateway | `api-gateway/target/site/jacoco/` |

| Auth Service | `auth-service/target/site/jacoco/` |

| Product Service | `product-service/target/site/jacoco/` |

| Cart Service | `cart-service/target/site/jacoco/` |

| Order Service | `order-service/target/site/jacoco/` |



\## 9. Future Improvements



\- Increase coverage for uncovered application code.

\- Add service-layer unit tests.

\- Add controller and integration tests.

\- Introduce configurable JaCoCo verification rules after establishing a reliable baseline.

\- Integrate JaCoCo XML reports with SonarQube.

\- Monitor coverage trends through CI artifacts.



\## 10. Scope Limitations



This implementation does not enforce an 80% build threshold.



SonarQube Quality Gate enforcement, production deployment and end-to-end coverage are outside the scope of this issue.



