\# MiniCart – Database Connections



\## 1. Overview



MiniCart uses separate databases for its microservices. Each service owns and manages its respective data.



\## 2. Database Ownership



| Microservice | Database | Technology |

|---|---|---|

| Auth Service | minicart\_auth | MySQL |

| Product Service | minicart\_products | MongoDB Atlas |

| Cart Service | minicart\_cart | AWS DynamoDB |

| Order Service | minicart\_orders | MySQL |

| API Gateway | No direct database | Not applicable |



\## 3. Service Configuration



\### Auth Service

\- Port: 8083

\- Database: minicart\_auth

\- Configuration: Spring Data JPA and MySQL Connector

\- Environment variables: AUTH\_DB\_URL, AUTH\_DB\_USERNAME, AUTH\_DB\_PASSWORD



\### Product Service

\- Port: 8081

\- Database: minicart\_products

\- Technology: MongoDB Atlas

\- Environment variable: MONGODB\_URI



\### Cart Service

\- Port: 8084

\- Database: minicart\_cart

\- Technology: AWS DynamoDB

\- Region: ap-south-2

\- Environment variables: AWS\_REGION, AWS\_ACCESS\_KEY\_ID, AWS\_SECRET\_ACCESS\_KEY



\### Order Service

\- Port: 8082

\- Database: minicart\_orders

\- Technology: MySQL

\- Environment variables: DB\_URL, DB\_USERNAME, DB\_PASSWORD



\### API Gateway

\- Port: 8080

\- No direct database connection.

\- Communicates with backend microservices through configured routes.



\## 4. Environment Variables



All database connection details and credentials are managed through environment variables.



\- `.env.local` stores actual local credentials.

\- `.env.example` provides placeholder values for developers.

\- `.env.local` must never be committed to Git.



Refer to the project root `.env.example` for the required variables.



\## 5. Connection Verification



The following checks were performed:



\- Auth Service: MySQL connection verified through successful HikariCP startup.

\- Product Service: MongoDB health endpoint checked.

\- Cart Service: DynamoDB table access verified using DescribeTable.

\- Order Service: Application health endpoint checked.

\- API Gateway: Application health endpoint checked.



The Cart DynamoDB table returned ACTIVE status.



\## 6. Security Guidelines



\- Never commit database passwords or cloud credentials.

\- Use environment variables for sensitive configuration.

\- Keep `.env.local` excluded from version control.

\- Use `.env.example` only for non-sensitive placeholders.



\## 7. Conclusion



MiniCart uses independent database connections for Auth, Product, Cart, and Order services. This approach maintains clear data ownership and supports the microservices architecture.

