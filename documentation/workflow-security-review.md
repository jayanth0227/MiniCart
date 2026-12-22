

\# MiniCart CI/CD Workflow Security Review



\## 1. Scope



Reviewed GitHub Actions workflows:

\- `.github/workflows/ci.yml`

\- `.github/workflows/release.yml`



The review covers workflow permissions, secrets handling, third-party actions, pull request security, artifacts, and dependency monitoring.



\## 2. Security Findings and Fixes



\### 2.1 Workflow Permissions

\- CI workflow uses read-only repository permissions.

\- Release workflow uses read-only permissions for build jobs.

\- Release publishing job uses `contents: write` only when publishing a GitHub Release.

\- This follows the principle of least privilege.



\### 2.2 Secrets Management

\- SonarCloud token is provided only to the SonarCloud analysis step.

\- SonarCloud analysis is skipped for fork pull requests.

\- Application configuration uses environment variables instead of hardcoded credentials.

\- `.env` files and build output directories are excluded through `.gitignore`.

\- `.env.example` contains placeholders only.



\### 2.3 Third-Party GitHub Actions

\- Third-party actions in CI and release workflows are pinned to full commit SHAs.

\- Version comments are maintained for readability.

\- Dependabot is configured to check Maven dependencies and GitHub Actions weekly.



\### 2.4 Pull Request Security

\- Fork pull requests do not receive the SonarCloud secret.

\- CI build and test jobs do not require repository secrets.

\- SonarCloud analysis runs for same-repository pull requests and main branch pushes.



\### 2.5 Artifact Security

\- Release JAR artifacts were inspected.

\- No hardcoded credentials or secret files were identified in the inspected JARs.

\- Application configuration uses environment variable placeholders.

\- Test and coverage reports are uploaded for CI analysis; their contents should continue to be reviewed for sensitive information.



\## 3. Accepted Risks and Limitations



\- Test database credentials are temporary local CI service credentials, not production credentials.

\- Test and coverage reports may contain test data; sensitive information must not be added to test output.

\- Application logging configuration should be reviewed before any production deployment.

\- Release tag protection has not yet been verified.

\- This review does not constitute a production penetration test.



\## 4. Conclusion



The MiniCart CI/CD workflows were reviewed for common security risks.



The identified improvements include:

\- Least-privilege workflow permissions.

\- Restricted secret access.

\- Fork pull request protection.

\- Full commit SHA pinning for third-party actions.

\- Weekly dependency update configuration.

\- Release artifact inspection.



Further validation through GitHub Actions runs and release tag protection review remains necessary.
