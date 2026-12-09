\# MiniCart – Microservices Architecture



\## 1. Project Overview



MiniCart is a microservices-based e-commerce application developed using Java 21 and Spring Boot.



The application follows a distributed architecture where each microservice handles a specific business responsibility.



The main objective of this architecture is to maintain separation of concerns, independent service responsibilities, and independent data ownership.



\## 2. Technology Stack



| Component | Technology |

|---|---|

| Programming Language | Java 21 |

| Backend Framework | Spring Boot |

| API Communication | REST APIs |

| API Format | JSON |

| API Gateway | Spring Cloud Gateway |

| Authentication | Spring Security + JWT |

| Frontend | HTML, CSS, JavaScript |

| Build Tool | Maven |

| Version Control | Git and GitHub |



\## 3. Microservices Overview



MiniCart consists of five main microservices:



1\. API Gateway

2\. Auth Service

3\. Product Service

4\. Cart Service

5\. Order Service



Each service is responsible for a separate business domain.



\## 4. Microservices Responsibilities



\### 4.1 API Gateway



\*\*Port:\*\* 8080



The API Gateway acts as the single entry point for all frontend requests.



Responsibilities:

\- Receive incoming HTTP requests from the frontend.

\- Route requests to the appropriate microservice.

\- Handle centralized routing configuration.

\- Forward responses back to the frontend.



\### 4.2 Auth Service



\*\*Port:\*\* 8083  

\*\*Database:\*\* MySQL (`minicart\_auth`)



Responsibilities:

\- Register new customers.

\- Authenticate users during login.

\- Generate and validate JWT tokens.

\- Encrypt passwords using BCrypt.

\- Manage user roles such as CUSTOMER and ADMIN.



\### 4.3 Product Service



\*\*Port:\*\* 8081  

\*\*Database:\*\* MongoDB Atlas (`minicart\_products`)



Responsibilities:

\- Create, update and delete products.

\- Retrieve product details.

\- Manage product categories.

\- Support product search, filtering and sorting.

\- Manage product inventory information.



\### 4.4 Cart Service



\*\*Port:\*\* 8084  

\*\*Database:\*\* AWS DynamoDB (`minicart\_cart`)



Responsibilities:

\- Add products to the shopping cart.

\- Update product quantities.

\- Remove products from the cart.

\- Retrieve cart items.

\- Calculate cart totals.



\### 4.5 Order Service



\*\*Port:\*\* 8082  

\*\*Database:\*\* MySQL (`minicart\_orders`)



Responsibilities:

\- Create customer orders.

\- Process checkout requests.

\- Maintain order history.

\- Track order status.

\- Support order cancellation.

\- Store product name, price and quantity snapshots at the time of purchase.



\## 5. Inter-Service Communication



MiniCart uses REST-based communication between microservices. Services exchange data using JSON over HTTP.



\### 5.1 Frontend to Backend Communication



\- The frontend sends HTTP requests to the API Gateway.

\- The API Gateway acts as the single entry point.

\- The gateway routes each request to the appropriate microservice.

\- The response is returned to the frontend through the gateway.



\### 5.2 Service Communication



The following communication flow is planned:



| Source Service | Target Service | Purpose |

|---|---|---|

| API Gateway | Auth Service | Registration and login requests |

| API Gateway | Product Service | Product catalog requests |

| API Gateway | Cart Service | Shopping cart operations |

| API Gateway | Order Service | Checkout and order operations |

| Cart Service | Product Service | Retrieve product details and prices |

| Order Service | Product Service | Validate product details during order creation |

| Order Service | Cart Service | Retrieve cart information during checkout |



\### 5.3 Communication Standards



\- Services communicate using REST APIs.

\- JSON is used for request and response payloads.

\- HTTP methods such as GET, POST, PUT and DELETE are used according to operation requirements.

\- Each service exposes its own API endpoints.

\- Service URLs and ports are maintained through external configuration.

\- Internal service communication must not bypass authentication and authorization requirements where applicable.



\*\*Note:\*\* The communication flows described above are the planned architecture. Exact endpoints, authentication between services and failure-handling strategies will be finalized during implementation.



\## 6. Architecture Diagram



The following diagram represents the planned MiniCart microservices architecture.



```mermaid

flowchart TD

&#x20;   A\[Customer / Admin] --> B\[Frontend]

&#x20;   B --> C\[API Gateway - 8080]



&#x20;   C --> D\[Auth Service - 8083]

&#x20;   C --> E\[Product Service - 8081]

&#x20;   C --> F\[Cart Service - 8084]

&#x20;   C --> G\[Order Service - 8082]



&#x20;   D --> H\[(MySQL - minicart\_auth)]

&#x20;   E --> I\[(MongoDB - minicart\_products)]

&#x20;   F --> J\[(DynamoDB - minicart\_cart)]

&#x20;   G --> K\[(MySQL - minicart\_orders)]



&#x20;   F -. Product details .-> E

&#x20;   G -. Product validation .-> E

&#x20;   G -. Checkout cart data .-> F

```



\## 7. Request Flow



\### 7.1 User Login



1\. Customer enters login credentials in the frontend.

2\. Frontend sends the login request to API Gateway.

3\. API Gateway forwards the request to Auth Service.

4\. Auth Service validates the credentials against MySQL.

5\. Auth Service generates a JWT token after successful authentication.

6\. The token is returned to the frontend.



\### 7.2 Product Browsing



1\. Customer opens the product catalog.

2\. Frontend sends a request through API Gateway.

3\. API Gateway routes the request to Product Service.

4\. Product Service retrieves product information from MongoDB.

5\. Product details are returned to the frontend.



\### 7.3 Shopping Cart



1\. Customer adds a product to the cart.

2\. Frontend sends the request through API Gateway.

3\. API Gateway forwards it to Cart Service.

4\. Cart Service retrieves required product details from Product Service.

5\. Cart Service stores cart information in DynamoDB.

6\. Updated cart details are returned to the frontend.



\### 7.4 Order Checkout



1\. Customer initiates checkout.

2\. Frontend sends the checkout request through API Gateway.

3\. Order Service retrieves the required cart information.

4\. Order Service validates product details and prices.

5\. Order Service creates an order in MySQL.



\## 8. Security Architecture



MiniCart follows security practices to protect user information and application resources.



\### 8.1 Authentication and Authorization



\- Spring Security is used to secure backend APIs.

\- JWT tokens are used for user authentication.

\- BCrypt is used for password hashing.

\- Role-based access control is implemented for CUSTOMER and ADMIN users.

\- Protected endpoints require valid authentication.



\### 8.2 Configuration Management



\- Each microservice maintains its own application configuration.

\- Service ports, database connections and external service URLs are configurable.

\- Sensitive credentials must not be committed to GitHub.

\- Environment variables are used to supply sensitive configuration values.

\- An `.env.example` file may be maintained to document required environment variables without exposing actual secrets.



\### 8.3 Error Handling



\- Services return appropriate HTTP status codes.

\- Error responses follow a consistent JSON structure.

\- Invalid requests are handled with meaningful error messages.

\- Database and service communication failures are handled gracefully.

\- Sensitive internal exception details must not be exposed to clients.



\## 9. Architectural Principles



MiniCart follows these architectural principles:



1\. \*\*Separation of Concerns:\*\* Each microservice handles a specific business responsibility.

2\. \*\*Database Ownership:\*\* Each service owns and manages its own database.

3\. \*\*Independent Development:\*\* Services maintain separate codebases and configurations within the project repository.

4\. \*\*API-Based Communication:\*\* Services communicate through REST APIs.

5\. \*\*Security First:\*\* Authentication and authorization are enforced for protected operations.

6\. \*\*Maintainability:\*\* Code and configuration follow consistent development standards.

7\. \*\*Scalability:\*\* Individual services can be enhanced independently as application requirements grow.



\## 10. Future Considerations



The following capabilities may be considered in future development:



\- Centralized logging and monitoring.

\- Docker-based service deployment.

\- Automated service health monitoring.

\- Distributed tracing.

\- Resilience patterns for inter-service communication.

\- Payment gateway integration.

\- Cloud deployment.



These capabilities are not part of the initial implementation unless explicitly included in a later development task.

