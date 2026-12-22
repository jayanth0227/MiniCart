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

All five MiniCart SonarCloud projects use this Quality Gate configuration.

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

1. Checks out the source code.
2. Sets up JDK 21.
3. Starts the MySQL CI service.
4. Builds the selected microservice.
5. Executes automated tests.
6. Generates JaCoCo coverage reports.
7. Runs SonarCloud analysis when the workflow event is a pull request or a push to `main`.
8. Waits for the SonarCloud Quality Gate result.
9. Uploads test and coverage reports.

### Quality Gate Waiting Behavior

The SonarCloud Maven analysis command includes:

`-Dsonar.qualitygate.wait=true`

This property makes the GitHub Actions analysis step wait for the Quality Gate result. If the Quality Gate fails, the analysis step fails.

The SonarCloud analysis step is configured to run for pull requests and pushes to the `main` branch.

| Event | Build and Tests | SonarCloud Analysis | Wait for Quality Gate |
|---|---|---|---|
| Feature branch push | Yes | No | No |
| Pull request targeting main | Yes | Yes | Yes |
| Push to main | Yes | Yes | Yes |

### Pull Request Validation

The Issue #42 implementation was validated through PR #46.

The PR completed successfully with all 15 checks passing, including:

- Build and test checks for all five microservices.
- SonarCloud analysis for all five microservices.
- Successful Quality Gate results for all five SonarCloud projects.

This confirms that the configured Quality Gate waiting behavior completed successfully during the PR validation run.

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

A failed Quality Gate causes the SonarCloud analysis step to fail in GitHub Actions.

## 6. Resolving Quality Gate Failures

When a Quality Gate fails:

1. Open the corresponding SonarCloud project.
2. Navigate to the Issues section.
3. Review the newly detected issues.
4. Identify the affected files and code locations.
5. Fix bugs, vulnerabilities, and maintainability issues.
6. Add or improve unit tests when coverage is insufficient.
7. Reduce unnecessary code duplication.
8. Review any outstanding Security Hotspots.
9. Commit and push the corrections.
10. Allow GitHub Actions to execute the pipeline again.

Do not ignore a reported issue without understanding its impact.

## 7. GitHub Branch Protection

GitHub repository protection is configured through the active repository ruleset **MiniCart Main Branch Protection**.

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

The required GitHub Actions checks validate the build, tests, and configured analysis workflow for all five services before changes can be merged into `main`.

The repository also has a separate update-restriction ruleset to control who can update the protected branch.

## 8. Current SonarCloud Configuration Notes

The current MiniCart setup:

- Uses the built-in Sonar way Quality Gate.
- Analyzes all five microservices independently.
- Runs SonarCloud analysis for pull requests targeting `main`.
- Waits for the Quality Gate result in both cases.
- Does not run SonarCloud analysis for ordinary feature branch pushes.

Any future changes to the SonarCloud subscription, project settings, or Quality Gate configuration should be reflected in this document after verification.

## 9. Conclusion

SonarCloud Quality Gate integration provides an automated quality-control mechanism for MiniCart.

The current setup combines:

- GitHub Actions for CI automation.
- JUnit 5 and Mockito for automated testing.
- JaCoCo for code coverage reporting.
- SonarCloud for static code analysis and Quality Gate evaluation.
- GitHub repository rulesets for pull request and branch protection.

The objective is to maintain reliable, secure, and maintainable code across all five microservices.