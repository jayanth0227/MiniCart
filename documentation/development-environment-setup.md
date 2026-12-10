

\# MiniCart – Development Environment Setup Guide



\## 1. Introduction



This document explains how to configure the local development environment required to develop, run, and test the MiniCart e-commerce microservices application.



The guide is intended for developers joining the MiniCart project.



\## 2. Technology Stack



| Technology | Purpose |

|---|---|

| Java 21 | Backend development |

| Spring Boot | Microservices framework |

| Maven Wrapper | Build and dependency management |

| Spring Cloud Gateway | API Gateway |

| MySQL 8 | Authentication and Order databases |

| MongoDB Atlas | Product database |

| AWS DynamoDB | Cart database |

| HTML, CSS, JavaScript | Frontend development |

| Git and GitHub | Version control |

| Postman | API testing |

| STS | Java development IDE |

| Antigravity | AI-assisted development |



\## 3. Prerequisites



Install and configure the following tools before starting development:



\- Java Development Kit (JDK) 21.

\- Spring Tool Suite (STS).

\- Git.

\- MySQL Server 8.

\- MySQL Workbench.

\- Postman.

\- Node.js and npm (for frontend tooling when required).

\- AWS account for DynamoDB access.

\- MongoDB Atlas account.

\- GitHub account with repository access.



Maven does not need to be installed globally because the project uses Maven Wrapper.



\## 4. Java Configuration



\### 4.1 Verify Java Installation



Run:



```powershell

java -version

```



Verify that Java 21 is installed.



\### 4.2 Configure JAVA\_HOME



Set the JAVA\_HOME environment variable to the installed JDK 21 directory.



Example:



`C:\\Program Files\\Microsoft\\jdk-21`



The actual directory may vary depending on the installation.



Add `%JAVA\_HOME%\\bin` to the system PATH.



Verify:



```powershell

echo $env:JAVA\_HOME

```



\## 5. Git Configuration



Verify Git installation:



```powershell

git --version

```



Configure developer identity:



```powershell

git config --global user.name "Your GitHub Username"

git config --global user.email "your-email@example.com"

```



Verify configuration:



```powershell

git config --global --list

```



Developers must use their own Git identity and authorized GitHub credentials.



\## 6. Clone the Repository



Clone the MiniCart repository:



```powershell

git clone https://github.com/jayanth0227/MiniCart.git

```



Navigate into the project:



```powershell

cd MiniCart

```



Verify the repository:



```powershell

git status

```



\## 7. Maven Wrapper



MiniCart uses Maven Wrapper to maintain consistent Maven builds.



Verify the wrapper files in each Spring Boot service.



Windows command:



```powershell

.\\mvnw.cmd -version

```



To build a service:



```powershell

.\\mvnw.cmd clean install

```



To run tests:



```powershell

.\\mvnw.cmd test

```



Developers should prefer Maven Wrapper instead of relying on a globally installed Maven version.



\## 8. Database Configuration



MiniCart follows the Database-per-Service architecture.



\### 8.1 MySQL



MySQL is used by:



\- Auth Service

\- Order Service



Create the databases:



```sql

CREATE DATABASE minicart\_auth;

CREATE DATABASE minicart\_orders;

```



Configure database connection details using environment variables or local application configuration.



\### 8.2 MongoDB Atlas



MongoDB Atlas is used by Product Service.



Development setup:



1\. Create or access a MongoDB Atlas cluster.

2\. Configure an authorized database user.

3\. Configure network access securely.

4\. Obtain the MongoDB connection URI.

5\. Configure the connection URI in the Product Service environment.



Database name:



`minicart\_products`



\### 8.3 AWS DynamoDB



AWS DynamoDB is used by Cart Service.



Development setup:



1\. Create or access an AWS account.

2\. Configure an IAM identity with the required DynamoDB permissions.

3\. Configure AWS credentials securely.

4\. Configure the AWS region.

5\. Create the required DynamoDB table according to the database architecture document.



Table name:



`minicart\_cart`



Never commit AWS access keys or secret keys to Git.



\## 9. Environment Variables



Sensitive configuration must not be committed to the repository.



Examples of configuration values:



```text

MYSQL\_AUTH\_URL=

MYSQL\_AUTH\_USERNAME=

MYSQL\_AUTH\_PASSWORD=



MYSQL\_ORDER\_URL=

MYSQL\_ORDER\_USERNAME=

MYSQL\_ORDER\_PASSWORD=



MONGODB\_URI=



AWS\_REGION=

AWS\_ACCESS\_KEY\_ID=

AWS\_SECRET\_ACCESS\_KEY=



JWT\_SECRET=

```



These are illustrative configuration names. Actual application property mappings must be implemented in the respective services.



Use `.env.example` or documented configuration templates containing placeholder values.



Never commit real credentials, passwords, tokens, or secrets.



\## 10. Importing Projects into STS



1\. Open Spring Tool Suite.

2\. Select File → Import.

3\. Choose Existing Maven Projects.

4\. Browse to the required service directory.

5\. Select its `pom.xml`.

6\. Finish the import.

7\. Wait for Maven dependency resolution.

8\. Verify that no project configuration errors remain.



Repeat the process for each Spring Boot microservice.



\## 11. Running Microservices Locally



The planned service ports are:



| Service | Port |

|---|---:|

| API Gateway | 8080 |

| Product Service | 8081 |

| Order Service | 8082 |

| Auth Service | 8083 |

| Cart Service | 8084 |



Start the services in the required order after their configurations and dependencies are ready.



The API Gateway will provide the common entry point for frontend requests.



Each service must be configured with its own database connection and required environment variables.



\## 12. API Testing



Postman is used to test REST APIs.



Developers should:



1\. Create a MiniCart Postman collection.

2\. Configure a local development environment.

3\. Define the API Gateway base URL.

4\. Test successful API requests.

5\. Test validation and error responses.

6\. Test authentication and authorization.

7\. Verify inter-service communication where implemented.



Base URL:



`http://localhost:8080/api/v1`



\## 13. Git Development Workflow



MiniCart follows a branch-based GitHub workflow.



1\. Synchronize the local main branch.

2\. Create a separate feature or documentation branch.

3\. Implement the assigned task.

4\. Test the changes.

5\. Commit the changes with a meaningful message.

6\. Push the branch to GitHub.

7\. Create a Pull Request targeting main.

8\. The primary repository owner reviews and merges the PR.

9\. Synchronize local clones after merging.



Example:



```powershell

git switch main

git pull origin main



git switch -c feature/example-feature



git add .

git commit -m "feat: implement example feature"



git push -u origin feature/example-feature

```



\## 14. Troubleshooting



| Problem | Suggested Solution |

|---|---|

| Java not recognized | Verify JAVA\_HOME and PATH |

| Maven build failure | Verify Maven Wrapper and Java version |

| MySQL connection failure | Verify server status and credentials |

| MongoDB connection failure | Verify URI and network access |

| DynamoDB access denied | Verify IAM permissions and region |

| Port already in use | Identify and stop the conflicting process |

| Git authentication failure | Verify GitHub credentials and repository access |

| Maven dependencies unavailable | Check internet connection and Maven configuration |



\## 15. Security Guidelines



\- Never commit secrets or credentials.

\- Use environment-specific configurations.

\- Grant only required database permissions.

\- Use authorized GitHub accounts.

\- Do not expose production credentials in local development.

\- Follow the project's authentication and authorization standards.



\## 16. Conclusion



This guide establishes the baseline development environment required for MiniCart.



All developers should follow these setup instructions to maintain a consistent local development environment and simplify collaboration across the microservices project.



