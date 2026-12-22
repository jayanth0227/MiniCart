

\# MiniCart - JaCoCo Coverage Policy



\## 1. Purpose



This document defines the code coverage policy for MiniCart microservices using JaCoCo.



The objective is to maintain meaningful automated test coverage and prevent changes from reducing coverage below the agreed minimum threshold.



\## 2. Coverage Baseline



The following baseline was collected from local JaCoCo reports.



| Service | Covered Lines | Missed Lines | Line Coverage |

|---|---:|---:|---:|

| Auth Service | 26 | 2 | 92.86% |

| Product Service | 23 | 2 | 92.00% |

| Cart Service | 27 | 2 | 93.10% |

| Order Service | 23 | 2 | 92.00% |

| API Gateway | 1 | 2 | 33.33% |



Branch coverage is currently reported as N/A because the collected reports do not contain branch counters.



\## 3. Coverage Enforcement Policy



| Service | Minimum Line Coverage | Enforcement |

|---|---:|---|

| Auth Service | 80% | Enforced |

| Product Service | 80% | Enforced |

| Cart Service | 80% | Enforced |

| Order Service | 80% | Enforced |

| API Gateway | Baseline tracking only | Not enforced |



The 80% threshold applies to the entire service bundle for the four business services.



API Gateway currently contains minimal application logic. Its coverage will be monitored, and enforcement can be introduced when meaningful business logic is added.



\## 4. JaCoCo Configuration



JaCoCo version: 0.8.16



The following property is configured in the four business service POM files:



`jacoco.coverage.minimum = 0.80`



The JaCoCo Maven plugin executes:



\- `prepare-agent` to collect execution data.

\- `report` to generate HTML and XML reports.

\- `check` to enforce the minimum line coverage during Maven's `verify` phase.



The coverage rule uses:



\- Element: BUNDLE

\- Counter: LINE

\- Value: COVEREDRATIO

\- Minimum: `${jacoco.coverage.minimum}`



\## 5. Running Tests and Generating Reports



Run the following command inside an individual service directory:



```powershell

.\\mvnw.cmd clean verify

```



After successful execution, reports are generated under:



`target/site/jacoco/`



Available reports:



\- `index.html` - Human-readable HTML report.

\- `jacoco.xml` - XML coverage report.



Open `target/site/jacoco/index.html` in a browser to inspect coverage details.



\## 6. Coverage Failure Handling



If a service does not meet the configured minimum coverage, JaCoCo fails the Maven build during the `verify` phase.



Example:



```text

Rule violated for bundle auth-service:

lines covered ratio is 0.92,

but expected minimum is 0.99

```



To resolve a coverage failure:



1\. Open the JaCoCo HTML report.

2\. Identify uncovered production code.

3\. Add meaningful unit or integration tests.

4\. Run `.\\mvnw.cmd clean verify` again.

5\. Confirm the coverage requirement is satisfied.



Avoid adding meaningless tests or unnecessary JaCoCo exclusions just to increase coverage.



\## 7. GitHub Actions Reports



The MiniCart CI workflow generates test and JaCoCo reports for the service matrix.



To inspect reports:



1\. Open the MiniCart GitHub repository.

2\. Navigate to Actions.

3\. Open the relevant workflow run.

4\. Locate the service test and coverage artifacts.

5\. Download the required artifact and inspect its report.



CI failures caused by coverage violations must be resolved before merging the pull request.



\## 8. SonarCloud Quality Gate



SonarCloud independently enforces an 80% coverage requirement on New Code.



This is separate from JaCoCo's 80% whole-codebase enforcement for Auth, Product, Cart and Order services.



Both checks must remain active.



\## 9. Verification Evidence



The following verification was completed during implementation:



\- Auth Service: normal build successful.

\- Product Service: normal build successful.

\- Cart Service: normal build successful.

\- Order Service: normal build successful.

\- Auth Service controlled test: temporary 99% threshold caused the expected JaCoCo coverage failure.

\- Auth Service normal build: successful again with the configured 80% threshold.



\## 10. Maintenance



Review the coverage baseline and thresholds periodically as the application grows.



Introduce API Gateway enforcement when its application logic and meaningful test coverage justify a threshold.



