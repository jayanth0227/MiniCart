

\# Centralized Exception Handling



\## Overview

MiniCart backend services use Spring Boot's

@RestControllerAdvice to handle exceptions centrally

and return consistent JSON error responses.



\## Services Covered

\- Auth Service

\- Product Service

\- Cart Service

\- Order Service



\## Exception Classes



| Class | Purpose |

|---|---|

| ErrorResponse | Standard error response structure |

| ResourceNotFoundException | Resource not found errors |

| BadRequestException | Invalid request errors |

| GlobalExceptionHandler | Centralized exception handling |



\## Handled Exceptions



| Exception | HTTP Status |

|---|---:|

| ResourceNotFoundException | 404 |

| BadRequestException | 400 |

| MethodArgumentNotValidException | 400 |

| HttpMessageNotReadableException | 400 |

| General Exception | 500 |



\## Standard Error Response



{

&#x20; "timestamp": "2026-12-15T15:30:00",

&#x20; "status": 404,

&#x20; "error": "Not Found",

&#x20; "message": "Resource not found",

&#x20; "path": "/api/v1/products/100"

}



\## Implementation Notes

\- Each backend service maintains its own exception package.

\- Error responses follow a consistent structure.

\- Unexpected exception details are not exposed to API clients.

\- Spring Boot validation dependency is not added as part of this implementation.



\## Build Validation

The following services passed Maven clean test:



\- Auth Service

\- Product Service

\- Cart Service

\- Order Service



