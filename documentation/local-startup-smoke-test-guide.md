# MiniCart – Local Startup & Smoke Test Guide

## 1. Introduction

This guide provides step-by-step instructions for setting up, starting, and smoke-testing all five MiniCart microservices locally on Windows using Windows PowerShell. It covers tool and database prerequisites, environment variable configuration, service startup order, Spring Boot Actuator health checks, API Gateway route verification, and practical troubleshooting steps.

### Intended Audience

This guide is intended for:

- Backend and full-stack developers setting up MiniCart on a local Windows workstation.
- New contributors onboarding onto the repository.
- QA engineers or reviewers performing local startup and smoke-test verification before implementing or testing API endpoints.

### Technology Stack Overview

| Component | Version / Technology |
|---|---|
| Language | Java 21 |
| Application Framework | Spring Boot 4.2.0 |
| Gateway & Cloud Routing | Spring Cloud 2026.0.0 (`spring-cloud-starter-gateway-server-webflux`) |
| Build Tool | Maven Wrapper (`mvnw.cmd`) |
| Relational Databases | MySQL (`minicart_orders`, `minicart_auth`) |
| Document Database | MongoDB Atlas (`minicart_products`) |
| Cloud NoSQL Database | AWS DynamoDB (`minicart_cart` in `ap-south-2`) |
| Health & Monitoring | Spring Boot Actuator (`/actuator/health`, `/actuator/info`) |
| Shell Environment | Windows PowerShell 5.1 |

---

## 2. Prerequisites

Before starting any MiniCart service locally, verify that the following software and cloud resources are installed and accessible:

1. **Java Development Kit (JDK) 21**
   - All five microservices target Java 21 (`<java.version>21</java.version>`).
   - `JAVA_HOME` must point to your JDK 21 directory, and `%JAVA_HOME%\bin` must be on your system `PATH`.
2. **Git**
   - Required to clone the repository and work with branches.
3. **Windows PowerShell (5.1)**
   - Built into Windows. All commands in this guide are tested for Windows PowerShell 5.1 compatibility.
4. **MySQL Server**
   - Running locally on port `3306` with databases `minicart_orders` and `minicart_auth` created.
5. **MongoDB Atlas Access**
   - An active MongoDB Atlas cluster with a database user authorized for `minicart_products`, network access (IP allowlist) configured for your machine, and a valid connection string (`MONGODB_URI`).
6. **AWS Credentials and DynamoDB Access**
   - An AWS IAM user or access key pair (`AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY`) with permissions to access the `minicart_cart` DynamoDB table in region `ap-south-2`.

> **Note on Maven:** You do **not** need a global Maven installation. Each microservice folder includes the Maven Wrapper (`mvnw.cmd` and `.mvn/wrapper/maven-wrapper.properties`).

### Quick Tool Verification

Open a Windows PowerShell terminal and verify your local toolchain:

```powershell
$PSVersionTable.PSVersion
java -version
$env:JAVA_HOME
git --version
```

Confirm that:

- `PSVersion` shows `5.1` (or newer compatible PowerShell).
- `java -version` reports Java `21`.
- `$env:JAVA_HOME` prints the path to your JDK 21 installation (not empty, and not JDK 8/11/17).
- `git --version` outputs an installed Git version.

---

## 3. Project Structure

MiniCart is organized as a multi-service repository where each microservice lives in its own folder with an independent `pom.xml`, Maven Wrapper (`mvnw.cmd`), and `src/main/resources/application.yml`.

### Repository Root Overview

```text
MiniCart/
├── api-gateway/           # Spring Cloud Gateway WebFlux (Port 8080)
├── product-service/       # Product catalog service (Port 8081)
├── order-service/         # Order management service (Port 8082)
├── auth-service/          # Authentication service (Port 8083)
├── cart-service/          # Shopping cart service (Port 8084)
├── scripts/
│   └── load-env.ps1       # Loads .env.local variables into the current PowerShell process
├── documentation/         # Project architecture and setup guides
├── frontend/              # Frontend application files
├── .env.example           # Committed template with placeholder environment variable names
├── .env.local             # Local-only secrets file (ignored by Git; create manually)
└── .gitignore             # Excludes .env* files while keeping !.env.example
```

### Microservices, Ports, and Database Ownership

MiniCart follows the Database-per-Service pattern. Each backend service owns its own data store, while the API Gateway handles request routing only.

| Service Name | Folder | Port | Technology / Framework | Database / Table |
|---|---|---:|---|---|
| API Gateway | `api-gateway` | `8080` | Spring Cloud Gateway WebFlux | None (routes requests to backend services) |
| Product Service | `product-service` | `8081` | Spring Web MVC + Spring Data MongoDB | MongoDB Atlas – `minicart_products` |
| Order Service | `order-service` | `8082` | Spring Web MVC + Spring Data JPA | MySQL – `minicart_orders` |
| Auth Service | `auth-service` | `8083` | Spring Web MVC + Spring Data JPA | MySQL – `minicart_auth` |
| Cart Service | `cart-service` | `8084` | Spring Web MVC + AWS SDK v2 (`dynamodb-enhanced`) | AWS DynamoDB – `minicart_cart` (`ap-south-2`) |

---

## 4. Environment Configuration

All sensitive configuration values (database usernames, passwords, MongoDB Atlas URIs, and AWS keys) are externalized from `application.yml` using environment variables.

### 4.1 `.env.example`

`.env.example` is tracked in Git at the repository root. It documents every environment variable expected by the services using safe placeholder values:

```ini
DB_URL=jdbc:mysql://localhost:3306/minicart_orders
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password

MONGODB_URI=mongodb+srv://<username>:<password>@<cluster-url>/minicart_products?retryWrites=true&w=majority

AWS_REGION=ap-south-2
AWS_ACCESS_KEY_ID=your_aws_access_key_id
AWS_SECRET_ACCESS_KEY=your_aws_secret_access_key

AUTH_DB_URL=jdbc:mysql://localhost:3306/minicart_auth
AUTH_DB_USERNAME=your_mysql_username
AUTH_DB_PASSWORD=your_mysql_password
```

### 4.2 `.env.local`

`.env.local` is the local-only file at the repository root where you place your actual credentials and connection strings.

First, set `$projectRoot` in PowerShell to your local MiniCart repository clone location, then create `.env.local` from `.env.example` if it does not already exist:

```powershell
$projectRoot = "C:\dev\MiniCart"
cd "$projectRoot"
if (-not (Test-Path .\.env.local)) {
    Copy-Item -Path .\.env.example -Destination .\.env.local
}
```

> **Note:** Replace `C:\dev\MiniCart` in `$projectRoot` with the actual location of your own MiniCart clone.

Then edit `.env.local` in your editor and replace the placeholder values with your real local credentials.

> **Formatting Tip for `.env.local`:** Write entries strictly as `KEY=VALUE` without surrounding quotes (for example, `DB_PASSWORD=my_secret`, not `DB_PASSWORD="my_secret"`). `scripts/load-env.ps1` trims whitespace around keys and values but does not strip quote characters.

### 4.3 Environment Variable Reference

| Variable | Consumed By | Configuration Usage (`application.yml` / SDK) |
|---|---|---|
| `DB_URL` | `order-service` | `${DB_URL:jdbc:mysql://localhost:3306/minicart_orders}` (optional override; defaults to local MySQL) |
| `DB_USERNAME` | `order-service` | `${DB_USERNAME}` (required) |
| `DB_PASSWORD` | `order-service` | `${DB_PASSWORD}` (required) |
| `AUTH_DB_URL` | `auth-service` | `${AUTH_DB_URL:jdbc:mysql://localhost:3306/minicart_auth}` (optional override; defaults to local MySQL) |
| `AUTH_DB_USERNAME` | `auth-service` | `${AUTH_DB_USERNAME}` (required) |
| `AUTH_DB_PASSWORD` | `auth-service` | `${AUTH_DB_PASSWORD}` (required) |
| `MONGODB_URI` | `product-service` | `${MONGODB_URI}` (required; used with `spring.data.mongodb.database: minicart_products`) |
| `AWS_REGION` | `cart-service` | `${AWS_REGION:ap-south-2}` (defaults to `ap-south-2`) |
| `AWS_ACCESS_KEY_ID` | `cart-service` | Read by AWS SDK v2 default credentials provider chain (`DynamoDbClient`) |
| `AWS_SECRET_ACCESS_KEY` | `cart-service` | Read by AWS SDK v2 default credentials provider chain (`DynamoDbClient`) |

### 4.4 `scripts/load-env.ps1` and Process-Scoped Loading

The helper script `scripts/load-env.ps1` reads `.env.local` from the repository root, skips blank lines and `#` comments, validates variable names, and loads each pair into the current PowerShell session using:

```powershell
[Environment]::SetEnvironmentVariable($name, $value, "Process")
```

Because variables are loaded with **`Process` scope**:

- Variables exist **only inside the PowerShell terminal window** where you ran `.\scripts\load-env.ps1`.
- Opening a new PowerShell window starts a fresh process without those environment variables.
- **You must run `.\scripts\load-env.ps1` in every new PowerShell terminal before starting its microservice.**

To safely verify in your current terminal that required variables are populated **without printing any secret values**:

```powershell
@("DB_URL","DB_USERNAME","DB_PASSWORD","MONGODB_URI","AWS_REGION","AWS_ACCESS_KEY_ID","AWS_SECRET_ACCESS_KEY","AUTH_DB_URL","AUTH_DB_USERNAME","AUTH_DB_PASSWORD") |
    ForEach-Object {
        [PSCustomObject]@{
            Variable = $_
            IsSet    = -not [string]::IsNullOrWhiteSpace([Environment]::GetEnvironmentVariable($_, "Process"))
        }
    } | Format-Table -AutoSize
```

### 4.5 Why Credentials Must Never Be Committed to GitHub

Never commit `.env.local` or paste real database passwords, MongoDB Atlas URIs, or AWS IAM keys into tracked files, commits, issues, or pull requests:

- Secrets committed to Git remain in repository history even after a later commit deletes them.
- Exposed MongoDB Atlas or AWS credentials can lead to unauthorized data access, deletion, or unexpected cloud charges.
- The repository `.gitignore` explicitly blocks `.env*` files while allowing `!.env.example`. Never modify `.gitignore` to track `.env.local` and never run `git add -f .env.local`.

---

## 5. Database and Infrastructure Prerequisites

Verify that all backing databases and cloud permissions are ready before starting the microservices.

### 5.1 MySQL (`order-service` and `auth-service`)

`order-service` connects to `minicart_orders` and `auth-service` connects to `minicart_auth`. Both use Spring Data JPA with `hibernate.ddl-auto: update`, which expects the databases (schemas) to already exist.

1. **Verify the MySQL Windows service is running:**

   ```powershell
   Get-Service | Where-Object { $_.Name -like "*MySQL*" } | Select-Object Name, Status, StartType
   ```

   If the service is stopped, start it from an elevated (Administrator) PowerShell prompt or Windows Services (`services.msc`):

   ```powershell
   Start-Service -Name "<YourMySQLServiceName>"
   ```

2. **Verify port `3306` is listening locally:**

   ```powershell
   Test-NetConnection -ComputerName localhost -Port 3306
   ```

   Confirm `TcpTestSucceeded` is `True`.

3. **Verify both MySQL databases exist:**

   Connect to MySQL using MySQL Workbench or the `mysql` CLI (using your configured MySQL user) and ensure both schemas exist:

   ```sql
   CREATE DATABASE IF NOT EXISTS minicart_auth;
   CREATE DATABASE IF NOT EXISTS minicart_orders;
   SHOW DATABASES;
   ```

   Confirm `minicart_auth` and `minicart_orders` appear in the output, and ensure the MySQL user configured in `.env.local` has privileges on both databases.

### 5.2 MongoDB Atlas (`product-service`)

`product-service` connects to MongoDB Atlas using `MONGODB_URI` and explicitly targets the `minicart_products` database (`spring.data.mongodb.database: minicart_products`).

Verify the following in your MongoDB Atlas console:

1. **Cluster Status:** Your cluster is running and not paused.
2. **Database User:** A database user exists with read/write permissions on `minicart_products` (matching the credentials in `MONGODB_URI`).
3. **Network Access:** Your current machine's public IP address is included in MongoDB Atlas **Network Access** (IP Access List).
4. **URI Encoding:** If your database password contains special characters (such as `@`, `:`, `/`, `#`, `%`, or `?`), URL-encode them in `MONGODB_URI`.

### 5.3 AWS DynamoDB (`cart-service`)

`cart-service` reads `app.aws.region` (`${AWS_REGION:ap-south-2}`) and `app.aws.dynamodb.table-name: minicart_cart` from `cart-service/src/main/resources/application.yml`.

Verify the DynamoDB table in region **`ap-south-2`** (Asia Pacific – Hyderabad):

- **Option A – AWS Management Console:**
  1. Sign in to the AWS Console and switch the region selector to **Asia Pacific (Hyderabad) `ap-south-2`**.
  2. Open **DynamoDB → Tables**.
  3. Confirm the table **`minicart_cart`** exists and its status is **`Active`**.

- **Option B – AWS CLI (if installed):**

  First load `.env.local` (or ensure your AWS CLI profile is configured), then run:

  ```powershell
  aws dynamodb describe-table --table-name minicart_cart --region ap-south-2 --query "Table.{Name:TableName,Status:TableStatus}"
  ```

  Confirm `Status` is `"ACTIVE"`.

### 5.4 AWS Credentials and Permissions

`cart-service` constructs `DynamoDbClient` in `com.minicart.cart.config.DynamoDBConfig` using `DynamoDbClient.builder().region(Region.of(awsRegion)).build()`, which resolves credentials through the AWS SDK v2 default credentials provider chain (including `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` environment variables).

Verify that:

1. `AWS_REGION=ap-south-2` is configured in `.env.local` (or matches the region where `minicart_cart` resides).
2. `AWS_ACCESS_KEY_ID` and `AWS_SECRET_ACCESS_KEY` in `.env.local` belong to an active IAM access key.
3. The IAM user/role has DynamoDB permissions on the `minicart_cart` table in `ap-south-2` (for example: `dynamodb:DescribeTable`, `dynamodb:GetItem`, `dynamodb:PutItem`, `dynamodb:UpdateItem`, `dynamodb:DeleteItem`, `dynamodb:Query`, `dynamodb:Scan`).

---

## 6. Starting All Five Microservices

Each microservice must be started in its **own separate Windows PowerShell terminal** because `.\mvnw.cmd spring-boot:run` keeps running in the foreground and environment variables loaded by `.\scripts\load-env.ps1` are scoped to the current PowerShell process.

### Startup Order

Start the **four backend services first**, and start **API Gateway last**:

1. `product-service` (`8081`)
2. `order-service` (`8082`)
3. `auth-service` (`8083`)
4. `cart-service` (`8084`)
5. `api-gateway` (`8080`) — **start last**

Because each service runs in a separate PowerShell window, `$projectRoot` is scoped to that terminal session. Set `$projectRoot` in each new PowerShell window (or define it in your PowerShell `$PROFILE` so it is available automatically).

> **Note:** All examples below use `C:\dev\MiniCart` as a sample path. Replace `C:\dev\MiniCart` with the actual location of your own MiniCart clone before running these commands.

For **every** service, follow the same four steps in a new PowerShell window:

1. Set `$projectRoot` to the actual location of your MiniCart clone and navigate to `$projectRoot`
2. Run `.\scripts\load-env.ps1`
3. Navigate into the service folder
4. Run `.\mvnw.cmd spring-boot:run`

### 6.1 Terminal 1 – Product Service (Port 8081)

```powershell
$projectRoot = "C:\dev\MiniCart"
cd "$projectRoot"
.\scripts\load-env.ps1
cd .\product-service
.\mvnw.cmd spring-boot:run
```

### 6.2 Terminal 2 – Order Service (Port 8082)

```powershell
$projectRoot = "C:\dev\MiniCart"
cd "$projectRoot"
.\scripts\load-env.ps1
cd .\order-service
.\mvnw.cmd spring-boot:run
```

### 6.3 Terminal 3 – Auth Service (Port 8083)

```powershell
$projectRoot = "C:\dev\MiniCart"
cd "$projectRoot"
.\scripts\load-env.ps1
cd .\auth-service
.\mvnw.cmd spring-boot:run
```

### 6.4 Terminal 4 – Cart Service (Port 8084)

```powershell
$projectRoot = "C:\dev\MiniCart"
cd "$projectRoot"
.\scripts\load-env.ps1
cd .\cart-service
.\mvnw.cmd spring-boot:run
```

### 6.5 Terminal 5 – API Gateway (Port 8080)

Start the API Gateway after the four backend services above are up and running:

```powershell
$projectRoot = "C:\dev\MiniCart"
cd "$projectRoot"
.\scripts\load-env.ps1
cd .\api-gateway
.\mvnw.cmd spring-boot:run
```

### Startup Tips

- Keep all five PowerShell terminals open while testing; closing a terminal stops that service.
- Wait until each terminal finishes starting up (no startup exceptions, and Spring Boot logs confirm the application has started on its configured port) before moving to health verification.
- To stop any running microservice cleanly, press `Ctrl + C` in its PowerShell terminal.

---

## 7. Health Check Verification

All five services include `spring-boot-starter-actuator` and expose `health` and `info` endpoints in `application.yml`:

- `management.endpoints.web.exposure.include: health,info`
- `management.endpoint.health.show-details: never`
- `management.endpoint.health.probes.enabled: true`
- `product-service` also enables `management.health.mongo.enabled: true`.

Open a **6th Windows PowerShell terminal** (keep the 5 service terminals running) to run smoke tests.

### 7.1 Verify All Five `/actuator/health` Endpoints

Run `Invoke-RestMethod` against each service:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/actuator/health"
Invoke-RestMethod -Uri "http://localhost:8082/actuator/health"
Invoke-RestMethod -Uri "http://localhost:8083/actuator/health"
Invoke-RestMethod -Uri "http://localhost:8084/actuator/health"
Invoke-RestMethod -Uri "http://localhost:8080/actuator/health"
```

#### Expected Healthy Response

The HTTP endpoint returns JSON:

```json
{"status":"UP"}
```

> **PowerShell Display Note:** `Invoke-RestMethod` automatically parses JSON into a PowerShell object (`status : UP`). If you want PowerShell to display the exact compact JSON string `{"status":"UP"}`, pipe the output to `ConvertTo-Json -Compress`:
>
> ```powershell
> Invoke-RestMethod -Uri "http://localhost:8081/actuator/health" | ConvertTo-Json -Compress
> ```

#### Verify All Five Services in One Loop

You can check all five health endpoints together in Windows PowerShell 5.1:

```powershell
$endpoints = @(
    @{ Service = "Product Service"; Url = "http://localhost:8081/actuator/health" },
    @{ Service = "Order Service";   Url = "http://localhost:8082/actuator/health" },
    @{ Service = "Auth Service";    Url = "http://localhost:8083/actuator/health" },
    @{ Service = "Cart Service";    Url = "http://localhost:8084/actuator/health" },
    @{ Service = "API Gateway";     Url = "http://localhost:8080/actuator/health" }
)

foreach ($item in $endpoints) {
    try {
        $response = Invoke-RestMethod -Uri $item.Url -TimeoutSec 5
        Write-Host "$($item.Service) ($($item.Url)) -> $($response | ConvertTo-Json -Compress)" -ForegroundColor Green
    }
    catch {
        Write-Host "$($item.Service) ($($item.Url)) -> FAILED: $($_.Exception.Message)" -ForegroundColor Red
    }
}
```

Because `show-details: never` is configured on all five services, detailed health component breakdowns are intentionally hidden and healthy services return only `{"status":"UP"}`.

### 7.2 Check `/actuator/info`

`/actuator/info` is also exposed across all five services. You can verify it with `Invoke-RestMethod`:

```powershell
Invoke-RestMethod -Uri "http://localhost:8081/actuator/info" | ConvertTo-Json -Compress
Invoke-RestMethod -Uri "http://localhost:8082/actuator/info" | ConvertTo-Json -Compress
Invoke-RestMethod -Uri "http://localhost:8083/actuator/info" | ConvertTo-Json -Compress
Invoke-RestMethod -Uri "http://localhost:8084/actuator/info" | ConvertTo-Json -Compress
Invoke-RestMethod -Uri "http://localhost:8080/actuator/info" | ConvertTo-Json -Compress
```

When no custom `info.*` metadata properties are defined, `/actuator/info` returns `{}` with HTTP `200 OK`, confirming the Actuator web endpoint is active and reachable.

---

## 8. API Gateway Routing

The API Gateway (`api-gateway` on port `8080`) routes external client traffic to backend microservices using path predicates defined in `api-gateway/src/main/resources/application.yml`.

### Configured Routes

| Route ID | Gateway Path Predicate | Target Service URI | Target Microservice |
|---|---|---|---|
| `auth-service` | `/api/v1/auth/**` | `http://localhost:8083` | Auth Service |
| `product-service` | `/api/v1/products/**` | `http://localhost:8081` | Product Service |
| `cart-service` | `/api/v1/cart/**` | `http://localhost:8084` | Cart Service |
| `order-service` | `/api/v1/orders/**` | `http://localhost:8082` | Order Service |

Summary of route mappings:

- `/api/v1/auth/**` → `http://localhost:8083`
- `/api/v1/products/**` → `http://localhost:8081`
- `/api/v1/cart/**` → `http://localhost:8084`
- `/api/v1/orders/**` → `http://localhost:8082`

### Important Note About Business Controllers and 404 Responses

> **Backend business controllers may not yet exist.**
>
> When you send a request through the API Gateway (for example, `http://localhost:8080/api/v1/products/health-check`), the backend REST controller endpoint may not be implemented yet, so a forwarded request can still result in an HTTP **`404`** from the downstream microservice.
>
> However, **a `404` response alone does not prove that the Gateway route matched**—Spring Cloud Gateway also returns `404` directly if no route predicate matches the request path.
>
> To verify that the route matched and the request was actually forwarded:
> 1. Confirm you received an HTTP response (such as `404`) from `http://localhost:8080/...` rather than a connection or `5xx` gateway error.
> 2. **Inspect the corresponding backend service terminal logs** (`auth-service`, `product-service`, `cart-service`, or `order-service`) to confirm the request reached that downstream service.

### Smoke-Testing Gateway Forwarding Behavior in PowerShell 5.1

In Windows PowerShell 5.1, `Invoke-WebRequest` and `Invoke-RestMethod` throw a `WebException` for HTTP `4xx` and `5xx` status codes. You can catch that exception to inspect the HTTP status code returned through the Gateway:

```powershell
$gatewayRoutes = @(
    "http://localhost:8080/api/v1/auth/health-check",
    "http://localhost:8080/api/v1/products/health-check",
    "http://localhost:8080/api/v1/cart/health-check",
    "http://localhost:8080/api/v1/orders/health-check"
)

foreach ($url in $gatewayRoutes) {
    try {
        $res = Invoke-WebRequest -Uri $url -UseBasicParsing -TimeoutSec 5
        Write-Host "$url -> HTTP $($res.StatusCode)" -ForegroundColor Green
    }
    catch [System.Net.WebException] {
        $resp = $_.Exception.Response
        if ($null -ne $resp) {
            $code = [int]$resp.StatusCode
            Write-Host "$url -> HTTP $code ($($resp.StatusDescription))" -ForegroundColor Yellow
        }
        else {
            Write-Host "$url -> Connection error: $($_.Exception.Message)" -ForegroundColor Red
        }
    }
}
```

How to interpret the result:

- **HTTP `404`:** Expected when the target backend microservice does not yet have a business controller mapped to that path, **provided** you verify forwarding in the logs. Because a `404` alone does not prove the Gateway route matched (an unmatched Gateway path also returns `404`), inspect the corresponding backend service terminal logs (`auth-service` on `8083`, `product-service` on `8081`, `cart-service` on `8084`, or `order-service` on `8082`) to confirm the request was forwarded to the backend service.
- **HTTP `500` / `502` / `503` or connection refused:** Check that the corresponding downstream service terminal is actually running and healthy on its port (`8081`–`8084`).
- **Complete connection failure to `localhost:8080`:** Confirm `api-gateway` is running on port `8080`.

---

## 9. Troubleshooting

### 9.1 Environment Variable Errors

**Symptoms:**
- `.\scripts\load-env.ps1` throws `.env.local file not found in project root.`
- Spring Boot fails on startup with unresolved placeholder errors such as `Could not resolve placeholder 'DB_USERNAME'`, `'AUTH_DB_USERNAME'`, or `'MONGODB_URI'`.
- PowerShell blocks running `.\scripts\load-env.ps1`.

**Fixes:**
1. Confirm `.env.local` exists at `$projectRoot\.env.local` (your local MiniCart clone root; copy from `.env.example` if missing).
2. Confirm you ran `.\scripts\load-env.ps1` **inside the same PowerShell terminal** where you run `.\mvnw.cmd spring-boot:run`. Environment variables set by `load-env.ps1` are `Process`-scoped and do not carry over to other terminals.
3. Make sure you replaced placeholder strings in `.env.local` and did not wrap values in quotes.
4. **Optional (only if PowerShell blocks script execution):** If running `.\scripts\load-env.ps1` fails with an execution policy error (such as `running scripts is disabled on this system`), inspect your current policy first and allow local scripts for your user account only if needed:
   ```powershell
   Get-ExecutionPolicy -List
   Set-ExecutionPolicy -Scope CurrentUser -ExecutionPolicy RemoteSigned
   ```
   Skip this step if `.\scripts\load-env.ps1` already runs without being blocked.

### 9.2 MySQL Connection Failures

**Symptoms:**
- `auth-service` (`8083`) or `order-service` (`8082`) fails during HikariCP / DataSource initialization.
- Errors mentioning `Communications link failure`, `Unknown database 'minicart_auth'`, `Unknown database 'minicart_orders'`, or `Access denied for user`.

**Fixes:**
1. Verify the MySQL Windows service is running (`Get-Service | Where-Object { $_.Name -like "*MySQL*" }`) and port `3306` is reachable (`Test-NetConnection -ComputerName localhost -Port 3306`).
2. Confirm both schemas exist: `minicart_auth` and `minicart_orders`.
3. Double-check `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `AUTH_DB_URL`, `AUTH_DB_USERNAME`, and `AUTH_DB_PASSWORD` in `.env.local`, then re-run `.\scripts\load-env.ps1` in that terminal.
4. Confirm the MySQL user has permission to connect from `localhost` and access both databases.

### 9.3 MongoDB Atlas Connection Failures

**Symptoms:**
- `product-service` (`8081`) fails to connect to MongoDB Atlas, times out, or `/actuator/health` reports `DOWN`.
- Errors mentioning `MongoTimeoutException`, `Authentication failed`, or DNS SRV resolution errors.

**Fixes:**
1. Check `MONGODB_URI` in `.env.local` and ensure it starts with `mongodb+srv://` (or your cluster's valid connection string) and has no surrounding quotes.
2. Verify your password inside `MONGODB_URI` has special characters properly URL-encoded.
3. In MongoDB Atlas, confirm your cluster is not paused and your current public IP address is allowed under **Network Access**.
4. Confirm outbound internet and DNS SRV access is not blocked by a corporate VPN, proxy, or firewall.
5. Re-run `.\scripts\load-env.ps1` in the `product-service` terminal after updating `.env.local`.

### 9.4 DynamoDB Authentication or Connectivity Issues

**Symptoms:**
- `cart-service` (`8084`) logs `Unable to load credentials from any of the providers in the chain`, `UnrecognizedClientException`, `AccessDeniedException`, or `ResourceNotFoundException`.

**Fixes:**
1. Verify `AWS_REGION`, `AWS_ACCESS_KEY_ID`, and `AWS_SECRET_ACCESS_KEY` are set in `.env.local` and loaded via `.\scripts\load-env.ps1` in the `cart-service` terminal.
2. Confirm `AWS_REGION=ap-south-2` matches the region where `minicart_cart` exists.
3. Confirm the table `minicart_cart` exists in `ap-south-2` and is in **`Active`** status.
4. Verify your IAM user/access key has DynamoDB permissions for `minicart_cart` and has not been deactivated or rotated.
5. Ensure your Windows system clock is synchronized accurately (`w32tm /query /status`), as large clock skew causes AWS Signature Version 4 authentication failures.

### 9.5 Port Conflicts (Ports 8080–8084)

**Symptoms:**
- Startup fails with `Web server failed to start. Port 808x was already in use.`

**Fixes:**
1. Find which process is listening on the conflicting port (for example, `8080`):
   ```powershell
   Get-NetTCPConnection -LocalPort 8080 -State Listen -ErrorAction SilentlyContinue | Select-Object LocalAddress, LocalPort, State, OwningProcess
   ```
   Or check all MiniCart ports at once:
   ```powershell
   Get-NetTCPConnection -LocalPort 8080,8081,8082,8083,8084 -State Listen -ErrorAction SilentlyContinue | Select-Object LocalPort, OwningProcess
   ```
2. Inspect the owning process before stopping it:
   ```powershell
   Get-Process -Id <PID>
   ```
3. Stop the conflicting process (replace `<PID>` with the actual `OwningProcess` number):
   ```powershell
   Stop-Process -Id <PID>
   ```
   (Only stop processes you recognize, such as a previously left-open Java/Spring Boot instance.)

### 9.6 Maven Wrapper Errors

**Symptoms:**
- `'.\mvnw.cmd' is not recognized as the name of a cmdlet...`
- Wrapper download failures or dependency resolution errors.

**Fixes:**
1. Confirm you navigated into one of the five service folders (`product-service`, `order-service`, `auth-service`, `cart-service`, or `api-gateway`) before running `.\mvnw.cmd spring-boot:run`. There is no `mvnw.cmd` at the repository root.
2. Confirm you have internet access on the first run so Maven Wrapper (`3.3.4`) can download Maven (`3.10.3`) and project dependencies.
3. If dependencies were partially downloaded, clean the target directory and retry:
   ```powershell
   .\mvnw.cmd clean spring-boot:run
   ```

### 9.7 Java Version Issues

**Symptoms:**
- `UnsupportedClassVersionError`, invalid target release `21`, or Maven Wrapper failing because `JAVA_HOME` is missing or points to the wrong JDK.

**Fixes:**
1. Check what Java version and `JAVA_HOME` the current terminal sees:
   ```powershell
   java -version
   $env:JAVA_HOME
   where.exe java
   ```
2. Ensure JDK 21 is installed and `JAVA_HOME` points to the JDK 21 root folder (not the `bin` folder and not a different JDK version).
3. Ensure `%JAVA_HOME%\bin` appears **before** any older JDK entries in your Windows `PATH` environment variable.
4. Open a fresh PowerShell window after changing Windows system/user environment variables (`JAVA_HOME` or `PATH`), and remember to run `.\scripts\load-env.ps1` again.

---

## 10. Completion Checklist

Use the checklist below to track your local setup and smoke testing:

### Prerequisites & Configuration
- [ ] Java 21 is installed and `JAVA_HOME` points to JDK 21
- [ ] `git --version` and Windows PowerShell 5.1 verified
- [ ] `.env.local` exists in the repository root with valid local values (copied from `.env.example`)
- [ ] `git status` confirms `.env.local` is ignored and not staged for commit

### Database & Infrastructure Readiness
- [ ] MySQL service is running locally on port `3306`
- [ ] MySQL databases `minicart_auth` and `minicart_orders` exist and are accessible
- [ ] MongoDB Atlas cluster is active, IP allowlisted, and `minicart_products` is reachable via `MONGODB_URI`
- [ ] AWS DynamoDB table `minicart_cart` exists and is `ACTIVE` in region `ap-south-2`
- [ ] AWS IAM credentials (`AWS_ACCESS_KEY_ID`, `AWS_SECRET_ACCESS_KEY`) have DynamoDB access permissions

### Microservice Startup (Separate Terminals)
- [ ] `.\scripts\load-env.ps1` executed and `product-service` started on port `8081`
- [ ] `.\scripts\load-env.ps1` executed and `order-service` started on port `8082`
- [ ] `.\scripts\load-env.ps1` executed and `auth-service` started on port `8083`
- [ ] `.\scripts\load-env.ps1` executed and `cart-service` started on port `8084`
- [ ] `.\scripts\load-env.ps1` executed and `api-gateway` started last on port `8080`

### Health & Routing Smoke Tests
- [ ] `http://localhost:8081/actuator/health` returned `{"status":"UP"}`
- [ ] `http://localhost:8082/actuator/health` returned `{"status":"UP"}`
- [ ] `http://localhost:8083/actuator/health` returned `{"status":"UP"}`
- [ ] `http://localhost:8084/actuator/health` returned `{"status":"UP"}`
- [ ] `http://localhost:8080/actuator/health` returned `{"status":"UP"}`
- [ ] `/actuator/info` verified on running services
- [ ] API Gateway routing verified for `/api/v1/auth/**`, `/api/v1/products/**`, `/api/v1/cart/**`, and `/api/v1/orders/**` (including inspecting the corresponding backend service logs to confirm forwarding if `404` is returned)

---

## 11. Important Notes

- **One Terminal per Service:** Each of the five microservices must be run in its own dedicated PowerShell terminal window so that all five remain running concurrently.
- **Process-Scoped Environment Variables:** `.\scripts\load-env.ps1` sets variables with `Process` scope only. Opening a new PowerShell window or restarting your terminal requires running `.\scripts\load-env.ps1` again before running `.\mvnw.cmd spring-boot:run`.
- **Never Commit `.env.local`:** Keep all real credentials in `.env.local` only. Never stage, commit, or push `.env.local` or actual secrets to GitHub.
- **Controller Readiness for Business API Testing:** Full end-to-end business API testing through Postman or the frontend depends on backend REST controllers being implemented in `auth-service`, `product-service`, `cart-service`, and `order-service`. Until those controllers exist, Actuator endpoints (`/actuator/health` and `/actuator/info`) are the primary runtime health verification mechanism.
