

\# MiniCart – REST API Standards and Inter-Service Communication



\## 1. Purpose



This document defines the REST API design standards, request and response formats, HTTP status codes, error handling conventions, and communication guidelines for MiniCart microservices.



The objective is to maintain consistency, readability, security, and maintainability across all services.



\## 2. Scope



These standards apply to the following services:



| Service | Port | Responsibility |

|---|---:|---|

| API Gateway | 8080 | Entry point and request routing |

| Product Service | 8081 | Product and category management |

| Order Service | 8082 | Order creation and management |

| Auth Service | 8083 | Authentication and user management |

| Cart Service | 8084 | Shopping cart management |



\## 3. API Design Principles



All REST APIs must follow these principles:



\- Use RESTful resource-based URLs.

\- Use HTTP methods according to their intended operations.

\- Use JSON for request and response payloads.

\- Use meaningful HTTP status codes.

\- Use consistent naming conventions.

\- Validate incoming request data.

\- Keep API responses predictable.

\- Avoid exposing internal implementation details.

\- Maintain proper authentication and authorization.



\## 4. URL Naming Conventions



\### 4.1 Base URL



The API Gateway is the public entry point.



Base URL:



`http://localhost:8080/api/v1`



All external client requests should pass through the API Gateway.



\### 4.2 Resource Naming



\- Use lowercase letters.

\- Use plural nouns for collections.

\- Separate words using hyphens when required.

\- Avoid verbs in resource URLs.

\- Use resource identifiers for individual records.



Examples:



| Operation | HTTP Method | Endpoint |

|---|---|---|

| Get all products | GET | /api/v1/products |

| Get product by ID | GET | /api/v1/products/{id} |

| Create product | POST | /api/v1/products |

| Update product | PUT | /api/v1/products/{id} |

| Delete product | DELETE | /api/v1/products/{id} |

| Get user cart | GET | /api/v1/cart |

| Add cart item | POST | /api/v1/cart/items |

| Create order | POST | /api/v1/orders |

| Get user orders | GET | /api/v1/orders |

| User registration | POST | /api/v1/auth/register |

| User login | POST | /api/v1/auth/login |



\## 5. HTTP Methods



| Method | Purpose |

|---|---|

| GET | Retrieve resources |

| POST | Create a resource or perform an operation |

| PUT | Replace an existing resource |

| PATCH | Partially update a resource |

| DELETE | Remove a resource |



Guidelines:



\- GET requests must not modify server-side resources.

\- POST is used for resource creation and specific operations.

\- PUT represents a complete resource update.

\- PATCH represents a partial update.

\- DELETE is used to remove a resource.



\## 6. Request Standards



\### 6.1 Content Type



Requests containing JSON payloads must use:



`Content-Type: application/json`



Clients should send:



`Accept: application/json`



\### 6.2 Example Request



POST `/api/v1/products`



```json

{

&#x20; "name": "Wireless Mouse",

&#x20; "description": "Ergonomic wireless mouse",

&#x20; "price": 799.00,

&#x20; "stockQuantity": 50,

&#x20; "categoryId": "category-001"

}

```



\### 6.3 Request Validation



Each service must validate incoming data.



Examples:



\- Required fields must not be empty.

\- Product price must be greater than zero.

\- Stock quantity must not be negative.

\- Email addresses must follow a valid format.

\- Invalid identifiers must be handled safely.

\- Request payloads must follow defined data types.



Invalid requests must return meaningful validation errors.



\## 7. Response Standards



All services should follow a consistent JSON response structure.



\### 7.1 Successful Response



Example:



```json

{

&#x20; "success": true,

&#x20; "message": "Product retrieved successfully",

&#x20; "data": {

&#x20;   "id": "product-001",

&#x20;   "name": "Wireless Mouse",

&#x20;   "price": 799.00

&#x20; },

&#x20; "timestamp": "2026-12-10T10:30:00Z"

}

```



\### 7.2 Error Response



Example:



```json

{

&#x20; "success": false,

&#x20; "message": "Product not found",

&#x20; "errorCode": "PRODUCT\_NOT\_FOUND",

&#x20; "errors": \[],

&#x20; "timestamp": "2026-12-10T10:30:00Z"

}

```



\### 7.3 Response Guidelines



\- `success` indicates whether the operation succeeded.

\- `message` provides a readable description.

\- `data` contains the response payload.

\- `errorCode` identifies a specific application error.

\- `errors` contains validation or additional error details.

\- `timestamp` records when the response was generated.



For paginated responses, pagination metadata should also be included.



\## 8. HTTP Status Codes



| Status Code | Meaning | Usage |

|---|---|---|

| 200 | OK | Successful retrieval or update |

| 201 | Created | Resource successfully created |

| 204 | No Content | Successful operation without response body |

| 400 | Bad Request | Invalid request or validation failure |

| 401 | Unauthorized | Missing or invalid authentication |

| 403 | Forbidden | Insufficient permissions |

| 404 | Not Found | Resource does not exist |

| 409 | Conflict | Duplicate or conflicting operation |

| 422 | Unprocessable Entity | Semantically invalid request, when applicable |

| 429 | Too Many Requests | Rate limit exceeded |

| 500 | Internal Server Error | Unexpected server failure |

| 502 | Bad Gateway | Invalid response from an upstream service |

| 503 | Service Unavailable | Service temporarily unavailable |

| 504 | Gateway Timeout | Upstream service timeout |



Services must use status codes consistently.



\## 9. Pagination, Filtering and Sorting



List endpoints should support pagination when returning potentially large collections.



\### 9.1 Pagination



Example:



`GET /api/v1/products?page=0\&size=10`



Suggested parameters:



\- `page`: Zero-based page number.

\- `size`: Number of records per page.



\### 9.2 Filtering



Example:



`GET /api/v1/products?categoryId=category-001`



\### 9.3 Sorting



Example:



`GET /api/v1/products?sortBy=price\&direction=asc`



Services must validate pagination and sorting parameters and apply reasonable maximum page sizes.



\## 10. API Versioning



MiniCart APIs will use URL-based versioning.



Current version:



`/api/v1`



Examples:



\- `/api/v1/products`

\- `/api/v1/orders`

\- `/api/v1/auth/login`



Breaking API changes should be introduced through a new version rather than silently changing existing contracts.



\## 11. Inter-Service Communication



\### 11.1 Communication Approach



MiniCart services will use synchronous REST-based communication over HTTP when one service needs information or an operation from another service.



JSON will be used as the payload format.



\### 11.2 Communication Rules



\- Each microservice owns its business logic and database.

\- Services must not directly access another service's database.

\- Services should communicate through defined APIs.

\- Internal service URLs must be configurable.

\- Internal endpoints should not be unnecessarily exposed to external clients.

\- Communication failures must be handled gracefully.

\- Appropriate connection and read timeouts must be configured.



\### 11.3 Example Communication Flow



Order Service may communicate with Product Service to retrieve product information and validate product availability before creating an order.



Order Service must maintain its own order records and purchase-time product snapshots.



Cart Service must communicate with Product Service when product information or validation is required.



The API Gateway routes incoming client requests to the appropriate service.



\### 11.4 Service Communication Diagram



```mermaid

flowchart TD

&#x20;   Client\[Frontend Client]

&#x20;   Gateway\[API Gateway :8080]

&#x20;   Auth\[Auth Service :8083]

&#x20;   Product\[Product Service :8081]

&#x20;   Cart\[Cart Service :8084]

&#x20;   Order\[Order Service :8082]



&#x20;   Client --> Gateway

&#x20;   Gateway --> Auth

&#x20;   Gateway --> Product

&#x20;   Gateway --> Cart

&#x20;   Gateway --> Order



&#x20;   Cart --> Product

&#x20;   Order --> Product

```



This diagram represents the planned logical communication paths. Actual service calls must be implemented and configured as the corresponding features are developed.



\## 12. API Gateway Standards



The API Gateway acts as the single entry point for external client requests.



Responsibilities:



\- Route requests to the appropriate microservice.

\- Apply common gateway-level configurations.

\- Handle routing errors and upstream timeouts.

\- Support centralized authentication integration as configured.

\- Avoid implementing service-specific business logic.



Example routing:



| Gateway Route | Target Service |

|---|---|

| /api/v1/auth/\*\* | Auth Service |

| /api/v1/products/\*\* | Product Service |

| /api/v1/cart/\*\* | Cart Service |

| /api/v1/orders/\*\* | Order Service |




## 13. Authentication and Authorization

MiniCart uses JWT-based authentication and Role-Based Access Control (RBAC) to secure protected API endpoints.

### 13.1 Authentication

Auth Service is responsible for user registration and authentication.

Authentication standards:

- Users must register before accessing protected resources.
- Passwords must be hashed using BCrypt before storage.
- Users authenticate using their username and password.
- Successful login generates a signed JWT access token.
- Protected API requests must include the JWT token in the Authorization header.
- Invalid, tampered or expired tokens must be rejected.
- Authentication is stateless; server-side HTTP sessions are not used.

Example Authorization header:

`Authorization: Bearer <access-token>`

### 13.2 User Roles

MiniCart currently supports the following roles:

| Role | Description |
|---|---|
| USER | Standard registered customer |
| ADMIN | Administrator with elevated permissions |

Role assignment rules:

- Public registration automatically assigns the USER role.
- Users cannot assign or modify their own roles through public registration.
- ADMIN role assignment must be performed through a trusted administrative process.
- Roles are stored in the user database using string-based enum values.

### 13.3 JWT Claims

The JWT access token contains the following claims:

| Claim | Description |
|---|---|
| sub | Username |
| userId | Unique user identifier |
| email | Registered email address |
| roles | Assigned user roles |
| iat | Token issued time |
| exp | Token expiration time |

Example JWT payload:

```json
{
  "sub": "jayanth",
  "userId": 1,
  "email": "user@example.com",
  "roles": ["USER"],
  "iat": 1790000000,
  "exp": 1790003600
}
```

The example values are illustrative.

### 13.4 Role-Based Authorization

Spring Security is used to enforce authorization rules.

- Authenticated users must have valid authentication before accessing protected endpoints.
- Role-based restrictions can be applied at endpoint or method level.
- Method-level authorization is enabled using Spring Security method security.
- Authorities are loaded from the persisted user role.
- The backend must enforce authorization independently of frontend restrictions.

Example method-level authorization:

```java
@PreAuthorize("hasRole('ADMIN')")
public String adminOnlyOperation() {
    return "Admin Access Granted";
}
```

### 13.5 Current Auth Service Endpoint Access

| Endpoint | Access |
|---|---|
| POST /api/v1/auth/register | Public |
| POST /api/v1/auth/login | Public |
| GET /actuator/health | Public |
| GET /api/v1/auth/me | Authenticated USER or ADMIN |

The `/me` endpoint requires an authenticated user with USER or ADMIN role.

Additional ADMIN-only business endpoints can be protected as they are introduced.

### 13.6 Authentication and Authorization Responses

| HTTP Status | Scenario |
|---|---|
| 200 OK | Authentication or authorization successful |
| 201 Created | User registration successful |
| 401 Unauthorized | Missing, invalid or expired authentication token |
| 403 Forbidden | Authenticated user does not have the required role |

### 13.7 Security Responsibilities

- JWT signing secrets must be stored outside source control.
- Passwords and JWT secrets must never be exposed in API responses or logs.
- Tokens must be transmitted securely over HTTPS in production.
- User roles must be validated on the backend.
- Role changes must be reflected in the persisted user data and subsequent authentication checks.




\## 14. Error Handling



Each microservice must implement consistent exception handling.



Guidelines:



\- Use centralized exception handling within each service.

\- Return meaningful error messages.

\- Avoid exposing stack traces or internal database details.

\- Use stable application-specific error codes.

\- Log unexpected exceptions.

\- Handle downstream service failures gracefully.



Spring Boot services should use appropriate exception handlers such as `@RestControllerAdvice`.



\## 15. Logging and Traceability



Services should use SLF4J with Logback.



Logs should capture:



\- Request processing information.

\- Important business operations.

\- Application errors.

\- Downstream service failures.

\- Relevant request correlation identifiers.



Sensitive data such as passwords, JWT secrets and authentication tokens must never be logged.



A correlation ID should be propagated across service calls where practical to help trace a request across multiple services.



\## 16. Security Standards



\- Use HTTPS in production environments.

\- Never hardcode credentials or secrets.

\- Store sensitive configuration outside source control.

\- Validate all external input.

\- Apply appropriate CORS policies.

\- Protect sensitive endpoints with authentication and authorization.

\- Avoid exposing internal service details.

\- Apply rate limiting where appropriate.

\- Follow secure password and token handling practices.



\## 17. API Documentation and Testing



All services should maintain API documentation using OpenAPI/Swagger.



Testing should include:



\- Request validation tests.

\- Successful API response tests.

\- Error response tests.

\- Authentication and authorization tests.

\- Integration tests for service communication.

\- API endpoint testing through Postman.



API changes should be reflected in the corresponding API documentation.



\## 18. Implementation Guidelines



The following guidelines should be followed during development:



1\. Define API contracts before implementing endpoints.

2\. Keep controller, service and repository responsibilities separate.

3\. Use DTOs for request and response payloads.

4\. Avoid exposing database entities directly.

5\. Validate request data using Bean Validation where applicable.

6\. Keep service-specific business logic within its owning service.

7\. Configure service URLs and timeouts externally.

8\. Write unit and integration tests for important API operations.

9\. Maintain consistent error handling across services.

10\. Update documentation whenever API contracts change.



\## 19. Future Considerations



The following capabilities may be considered as the project evolves:



\- Asynchronous communication using messaging systems.

\- Distributed tracing.

\- API rate limiting and advanced gateway policies.

\- Circuit breakers and retry strategies.

\- Centralized monitoring and observability.



These are future considerations and are not mandatory for the initial implementation.



\## 20. Conclusion



This document establishes common REST API and inter-service communication standards for MiniCart.



Following these standards will help maintain consistency across microservices, simplify frontend integration, improve error handling, and support future project expansion.



