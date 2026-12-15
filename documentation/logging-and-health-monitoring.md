\# Logging and Health Monitoring



\## 1. Overview



MiniCart uses Spring Boot Actuator for application health monitoring and SLF4J with Logback for application logging across five microservices.



\## 2. Microservices



| Service | Port |

|---|---:|

| API Gateway | 8080 |

| Product Service | 8081 |

| Order Service | 8082 |

| Auth Service | 8083 |

| Cart Service | 8084 |



\## 3. Logging Configuration



All five microservices use a consistent logging configuration.



\- Root logging level: INFO

\- Application package logging level: DEBUG

\- Logging implementation: SLF4J with Logback

\- Output: Console



\### Log Levels



| Level | Purpose |

|---|---|

| TRACE | Detailed diagnostic information |

| DEBUG | Developer debugging information |

| INFO | General application events |

| WARN | Potential issues |

| ERROR | Application errors |



\### Console Log Format



The configured console pattern includes:

\- Timestamp

\- Log level

\- Thread name

\- Logger name

\- Log message



\## 4. Health Monitoring



Spring Boot Actuator is included in all five services.



The following endpoints are exposed:



\- `/actuator/health`

\- `/actuator/info`



Health details are hidden from public responses using `show-details: never`.



Liveness and readiness health probes are enabled.



\## 5. Health Check URLs



| Service | Endpoint |

|---|---|

| API Gateway | http://localhost:8080/actuator/health |

| Product Service | http://localhost:8081/actuator/health |

| Order Service | http://localhost:8082/actuator/health |

| Auth Service | http://localhost:8083/actuator/health |

| Cart Service | http://localhost:8084/actuator/health |



\## 6. Verification



The following verification was completed:



\- Actuator dependency verified in all five services.

\- Health and Info endpoint configurations verified.

\- Logging configuration added to all five services.

\- Maven build verification completed successfully for all five services.

\- Runtime health endpoints checked successfully.

\- All five services returned `UP` status.



\## 7. Security Considerations



\- Health endpoint details are not exposed.

\- Credentials and sensitive environment variables are not included in log configuration.

\- Environment-specific secrets are maintained outside source control.



\## 8. Conclusion



MiniCart has a consistent logging configuration and Spring Boot Actuator health monitoring across all five microservices.

