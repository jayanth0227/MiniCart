\# MiniCart Auth Service – Testing Documentation



\## 1. Overview



This document describes the unit, integration, and API testing procedures for the MiniCart Authentication Service.



\## 2. Testing Technologies



\- JUnit 5

\- Mockito

\- Spring Boot Test

\- MockMvc

\- H2 In-Memory Database

\- Postman

\- Maven



\## 3. Unit Test Execution



Run all auth-service tests using:



```powershell

.\\auth-service\\mvnw.cmd -f .\\auth-service\\pom.xml test

```



Run a specific test class:



```powershell

.\\auth-service\\mvnw.cmd -f .\\auth-service\\pom.xml -Dtest=AuthApiIntegrationTest test

```



\## 4. Integration Test Scenarios



| Scenario | Expected Result |

|---|---|

| Valid registration | 201 Created |

| Duplicate email | 409 Conflict |

| Duplicate username | 409 Conflict |

| Invalid registration data | 400 Bad Request |

| Login with email | 200 OK |

| Login with username | 200 OK |

| Incorrect password | 401 Unauthorized |

| Unknown user | 401 Unauthorized |

| Missing login fields | 400 Bad Request |



\## 5. Password Security



\- Passwords are encoded using BCrypt.

\- Plain-text passwords are never stored in the database.

\- Password verification is performed using the PasswordEncoder matches method.

\- Newly registered users receive the default USER role.



\## 6. JWT Testing



JWT tests cover:



\- Token generation.

\- Token validation.

\- Invalid tokens.

\- Malformed tokens.

\- Expired tokens.

\- Authentication using JWT.



\## 7. Role-Based Authorization Testing



\- ADMIN users can access ADMIN-protected endpoints.

\- USER users cannot access ADMIN-protected endpoints.

\- Unauthenticated requests receive 401 Unauthorized.

\- Unauthorized role access receives 403 Forbidden.



\## 8. Postman API Testing



Postman files are available under:



`documentation/postman/`



\- MiniCart-Auth-Collection.json

\- MiniCart-Local-Environment.json



\### Environment Configuration



| Variable | Value |

|---|---|

| baseUrl | http://localhost:8083 |

| authToken | Automatically saved after successful login |

| testEmail | Test user email |

| testUsername | Test username |



Import the collection and environment into Postman. Select the MiniCart Local Environment before executing requests.



\### Execution Order



1\. Register User

2\. Login User

3\. Get Current User

4\. Invalid Login

5\. Duplicate Registration



The login request automatically stores the generated access token in the authToken environment variable.



\## 9. Expected Results



All configured unit and integration tests should execute successfully using Maven.



Postman requests should return the expected HTTP status codes and validate authentication and authorization behaviour.



\## 10. Test Database



Integration tests use an H2 in-memory database. Test execution does not require modifying the local MySQL database.





