# MiniCart - SonarCloud Quality Gate



## 1. Purpose



The purpose of the MiniCart Quality Gate is to maintain consistent code quality across all five microservices.



It evaluates new code for:

- Bugs and reliability issues

- Security vulnerabilities

- Maintainability issues

- Code duplication

- Test coverage

- Security Hotspot reviews



SonarCloud is integrated with GitHub Actions to automate code analysis and Quality Gate evaluation.



## 2. Quality Gate Configuration



MiniCart currently uses the built-in **Sonar way** Quality Gate in SonarCloud.



A dedicated custom Quality Gate could not be created and assigned to the five projects because the current SonarCloud Free plan does not support custom Quality Gate assignment.



The five MiniCart SonarCloud projects use the default Quality Gate.



### Quality Gate Conditions



The following conditions were observed in the SonarCloud Sonar way configuration:



| Metric | Expected condition |

|---|---|

| New Bugs | 0 |

| New Vulnerabilities | 0 |

| Maintainability Rating | A |

| Reliability Rating | A |

| Security Rating | A |

| New Code Coverage | At least 80% |

| Duplicated Lines on New Code | At most 3% |

| Security Hotspots Reviewed | 100% |



These conditions are evaluated by SonarCloud against the configured New Code period.



## 3. MiniCart Microservices



The Quality Gate configuration applies to these five SonarCloud projects:



| Microservice | SonarCloud Project Key |

|---|---|

| Auth Service | `jayanth0227_minicart_auth` |

| Product Service | `jayanth0227_minicart_product` |

| Cart Service | `jayanth0227_minicart_cart` |

| Order Service | `jayanth0227_minicart_order` |

| API Gateway | `jayanth0227_minicart_gateway` |



Each service is analyzed independently through the GitHub Actions matrix workflow.



## 4. GitHub Actions Integration



The workflow is maintained in:



`.github/workflows/ci.yml`



The pipeline performs these operations:



1\. Checks out the source code.

2\. Sets up JDK 21.

3\. Starts the MySQL CI service.

4\. Builds the selected microservice.

5\. Executes unit tests.

6\. Generates JaCoCo coverage reports.

7\. Runs SonarCloud analysis.

8\. Uploads test and coverage reports.



### Quality Gate Waiting Behavior



The workflow uses:



`-Dsonar.qualitygate.wait=true`



However, this property is enabled only for pushes to the `main` branch.



The current workflow uses the following condition:



```bash

SONAR_QUALITY_GATE_WAIT=""



if [ "$GITHUB_REF" = "refs/heads/main" ]; then

&#x20; SONAR_QUALITY_GATE_WAIT="-Dsonar.qualitygate.wait=true"

fi

```



This behavior is intentional because the current SonarCloud Free plan supports analysis of the main branch only.



| Event | Build and Tests | SonarCloud Analysis | Wait for Quality Gate |

|---|---|---|---|

| Feature branch push | Yes | Scanner step runs; branch analysis unsupported on Free plan | No |

| Pull request to main | Yes | Scanner step runs; PR analysis unsupported on Free plan | No |

| Push to main | Yes | Yes | Yes |



A failed Quality Gate on the main branch causes the SonarCloud analysis step to fail in GitHub Actions.



**Plan limitation:** Pull-request-level Quality Gate enforcement is not available with the current SonarCloud Free plan configuration.



## 5. Quality Gate Pass and Fail Criteria



### Pass



A Quality Gate passes when all configured conditions are satisfied.



Examples:

- No new bugs.

- No new vulnerabilities.

- New-code coverage is at least 80%.

- Duplicated lines on new code do not exceed 3%.

- Required ratings remain A.

- All security hotspots are reviewed.



### Fail



A Quality Gate fails when one or more configured conditions are not satisfied.



Examples:

- New-code coverage falls below 80%.

- New vulnerabilities are introduced.

- New bugs are detected.

- New-code duplication exceeds 3%.

- Required maintainability, reliability, or security ratings are not met.



## 6. Resolving Quality Gate Failures



When a Quality Gate fails:



1\. Open the corresponding SonarCloud project.

2\. Navigate to the Issues section.

3\. Review the newly detected issues.

4\. Identify the affected files and code locations.

5\. Fix bugs, vulnerabilities, and maintainability issues.

6\. Add or improve unit tests when coverage is insufficient.

7\. Reduce unnecessary code duplication.

8\. Review any outstanding Security Hotspots.

9\. Commit and push the corrections.

10\. Allow GitHub Actions to execute the pipeline again.



Do not ignore a reported issue without understanding its impact.



## 7. GitHub Branch Protection

GitHub branch protection is configured through the active repository ruleset **MiniCart Main Branch Protection**.

The ruleset targets the `main` branch and includes:

- Require a pull request before merging.
- Require all five microservice CI checks to pass:
  - `Build, Test and Analyze - auth-service`
  - `Build, Test and Analyze - product-service`
  - `Build, Test and Analyze - cart-service`
  - `Build, Test and Analyze - order-service`
  - `Build, Test and Analyze - api-gateway`
- Restrict deletion of the protected branch.
- Block force pushes to the protected branch.

The required CI checks ensure that all five services build, test, and complete their configured analysis workflow before changes can be merged into `main`.

**Note:** Pull-request-level SonarCloud Quality Gate enforcement is unavailable under the current Free plan. The required GitHub Actions checks provide the CI protection for pull requests.



## 8. Current SonarCloud Limitations



The current SonarCloud Free plan has the following limitations for MiniCart:



- Only main-branch analysis is covered by the current plan.

- Feature branches are not analyzed.

- Pull-request-level Quality Gate status cannot be enforced through the current configuration.

- Custom Quality Gate assignment is not available.



The built-in Sonar way Quality Gate is used as the current alternative.



These limitations should be reconsidered if the SonarCloud subscription changes.



## 9. Conclusion



SonarCloud Quality Gate integration provides an automated quality-control mechanism for MiniCart.



The current setup combines:

- GitHub Actions for CI automation.

- JUnit 5 and Mockito for unit testing.

- JaCoCo for code coverage reporting.

- SonarCloud for static code analysis and Quality Gate evaluation.



The objective is to maintain reliable, secure, and maintainable code across all five microservices.



