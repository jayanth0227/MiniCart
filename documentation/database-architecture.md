\# MiniCart – Database Architecture and Ownership



\## 1. Overview



MiniCart follows a microservices-based architecture where each microservice owns and manages its own database.



The application uses different database technologies based on the data requirements of each service.



The main objectives of this database architecture are:



\- Maintain clear database ownership.

\- Separate data based on business responsibilities.

\- Reduce direct dependencies between services.

\- Support independent development and maintenance.

\- Ensure data consistency and security.



\## 2. Database Technology Selection



MiniCart uses the following database technologies:



| Microservice | Database | Database Name |

|---|---|---|

| Auth Service | MySQL 8 | minicart\_auth |

| Product Service | MongoDB Atlas | minicart\_products |

| Cart Service | AWS DynamoDB | minicart\_cart |

| Order Service | MySQL 8 | minicart\_orders |



Each service is responsible for accessing and managing its own database.



\## 3. Database Ownership



\### 3.1 Auth Service – MySQL



\*\*Database:\*\* minicart\_auth



\*\*Purpose:\*\* Store user account and authentication information.



Initial entities:



\#### Users



| Column | Data Type | Description |

|---|---|---|

| id | BIGINT | Primary key |

| full\_name | VARCHAR(100) | User's full name |

| email | VARCHAR(150) | Unique email address |

| password | VARCHAR(255) | BCrypt password hash |

| role | VARCHAR(20) | CUSTOMER or ADMIN |

| enabled | BOOLEAN | Account status |

| created\_at | TIMESTAMP | Account creation time |

| updated\_at | TIMESTAMP | Last update time |



Responsibilities:

\- Store customer and admin account information.

\- Maintain unique user email addresses.

\- Store encrypted password hashes.

\- Manage user roles and account status.

\- Support registration and authentication.



\### 3.2 Product Service – MongoDB Atlas



\*\*Database:\*\* minicart\_products



\*\*Purpose:\*\* Store product catalog and category information.



Initial collections:



\#### Products



| Field | Suggested Type | Description |

|---|---|---|

| \_id | ObjectId | Unique product identifier |

| name | String | Product name |

| description | String | Product description |

| price | Decimal128 | Product price |

| categoryId | String | Category reference |

| imageUrl | String | Product image URL |

| stockQuantity | Integer | Available stock |

| active | Boolean | Product availability |

| createdAt | Date | Creation timestamp |

| updatedAt | Date | Last update timestamp |



\#### Categories



| Field | Suggested Type | Description |

|---|---|---|

| \_id | ObjectId | Unique category identifier |

| name | String | Category name |

| description | String | Category description |

| active | Boolean | Category status |



Responsibilities:

\- Maintain product information.

\- Manage product categories.

\- Support product search and filtering.

\- Maintain inventory information.

\- Provide product details to other services through APIs.



\### 3.3 Cart Service – AWS DynamoDB



\*\*Database/Table:\*\* minicart\_cart



\*\*Purpose:\*\* Store customer shopping cart information.



Proposed table design:



| Attribute | Suggested Type | Description |

|---|---|---|

| userId | String | Partition key |

| cartItemId | String | Sort key |

| productId | String | Product reference |

| quantity | Number | Selected quantity |

| addedAt | String | Item creation timestamp |

| updatedAt | String | Last update timestamp |



Responsibilities:

\- Maintain separate cart items for each customer.

\- Add and remove products.

\- Update product quantities.

\- Retrieve cart information.

\- Calculate cart totals using current product information.



The Cart Service owns all cart data. Other services must access cart information through its APIs.



\### 3.4 Order Service – MySQL



\*\*Database:\*\* minicart\_orders



\*\*Purpose:\*\* Maintain customer order and order-item information.



Initial entities:



\#### Orders



| Column | Data Type | Description |

|---|---|---|

| id | BIGINT | Primary key |

| order\_number | VARCHAR(50) | Unique order reference |

| user\_id | BIGINT | Customer identifier |

| total\_amount | DECIMAL(12,2) | Total order amount |

| status | VARCHAR(30) | Order status |

| created\_at | TIMESTAMP | Order creation time |

| updated\_at | TIMESTAMP | Last update time |



\#### Order Items



| Column | Data Type | Description |

|---|---|---|

| id | BIGINT | Primary key |

| order\_id | BIGINT | Order reference |

| product\_id | VARCHAR(100) | Product identifier |

| product\_name | VARCHAR(150) | Product name snapshot |

| unit\_price | DECIMAL(12,2) | Purchase-time price |

| quantity | INT | Purchased quantity |

| subtotal | DECIMAL(12,2) | Item subtotal |



Responsibilities:

\- Create and maintain customer orders.

\- Store order-item details.

\- Maintain order history.

\- Track order status.

\- Support order cancellation.

\- Preserve product name and price snapshots at purchase time.



\## 4. Database Isolation and Ownership Rules



MiniCart follows the Database-per-Service principle.



The following rules apply:



1\. Auth Service can directly access only its MySQL database.

2\. Product Service can directly access only its MongoDB database.

3\. Cart Service can directly access only its DynamoDB table.

4\. Order Service can directly access only its MySQL database.

5\. One microservice must not directly query another microservice's database.

6\. Services exchange required information through REST APIs.

7\. Database credentials must remain private and must not be committed to GitHub.



\## 5. Data Relationships



The application uses logical references between data owned by different services.



\### Auth and Orders



\- Auth Service maintains customer identity.

\- Order Service stores the customer identifier associated with an order.

\- Order Service does not directly access the Auth database.



\### Products and Cart



\- Cart Service stores product identifiers and quantities.

\- Product Service owns product details and prices.

\- Cart Service retrieves product information through Product Service APIs.



\### Products and Orders



\- Order Service stores product identifiers and purchase-time snapshots.

\- Product changes after purchase must not modify existing order-item snapshots.



\### Cart and Orders



\- Cart Service owns shopping cart information.

\- Order Service retrieves cart information through Cart Service APIs during checkout.



\## 6. Database Architecture Diagram



```mermaid

flowchart TD

&#x20;   A\[API Gateway] --> B\[Auth Service]

&#x20;   A --> C\[Product Service]

&#x20;   A --> D\[Cart Service]

&#x20;   A --> E\[Order Service]



&#x20;   B --> F\[(MySQL<br/>minicart\_auth)]

&#x20;   C --> G\[(MongoDB Atlas<br/>minicart\_products)]

&#x20;   D --> H\[(DynamoDB<br/>minicart\_cart)]

&#x20;   E --> I\[(MySQL<br/>minicart\_orders)]



&#x20;   D -. Product API .-> C

&#x20;   E -. Product API .-> C

&#x20;   E -. Cart API .-> D

```



\## 7. Data Consistency Considerations



\- Product information is maintained by Product Service.

\- Cart information is maintained by Cart Service.

\- Order records preserve purchase-time product details.

\- Order creation must validate relevant product information.

\- Checkout

