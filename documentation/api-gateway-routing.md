\# MiniCart – API Gateway Routing



\## 1. Overview



The API Gateway acts as the single entry point for client requests. It routes incoming requests to the appropriate backend microservice using Spring Cloud Gateway WebFlux.



\## 2. Gateway Configuration



| Property | Value |

|---|---|

| Service Name | api-gateway |

| Port | 8080 |

| Technology | Spring Cloud Gateway WebFlux |

| Protocol | HTTP |



\## 3. Microservice Routing



| Microservice | Gateway Path | Target URL |

|---|---|---|

| Auth Service | `/api/v1/auth/\*\*` | `http://localhost:8083` |

| Product Service | `/api/v1/products/\*\*` | `http://localhost:8081` |

| Cart Service | `/api/v1/cart/\*\*` | `http://localhost:8084` |

| Order Service | `/api/v1/orders/\*\*` | `http://localhost:8082` |



\## 4. Request Flow



1\. Client sends an HTTP request to the API Gateway.

2\. Gateway evaluates the incoming request path.

3\. The matching route predicate identifies the destination microservice.

4\. Gateway forwards the request to the configured service.

5\. The backend response is returned to the client through the Gateway.



\## 5. Example Gateway URLs



\- Auth: `http://localhost:8080/api/v1/auth/`

\- Products: `http://localhost:8080/api/v1/products/`

\- Cart: `http://localhost:8080/api/v1/cart/`

\- Orders: `http://localhost:8080/api/v1/orders/`



\## 6. Validation



\- Spring Cloud Gateway WebFlux dependency verified.

\- Four microservice routes configured.

\- Maven clean package build completed successfully.

\- Actual API forwarding through Postman is pending verification with running backend endpoints.



\## 7. Conclusion



The API Gateway provides a centralized entry point for MiniCart backend services. It routes requests to Auth, Product, Cart, and Order services based on configured URL path predicates.

