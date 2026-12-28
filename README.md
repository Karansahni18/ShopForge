# git bra: E-Commerce REST API

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4.1.1-6DB33F?logo=springboot&logoColor=white)
![Spring Security](https://img.shields.io/badge/Spring_Security-JWT-6DB33F?logo=springsecurity&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-Wrapper-C71A36?logo=apachemaven&logoColor=white)

ShopForge is the backend for an online store. It covers the full shopping flow: sign up, browse products, fill a cart, save an address and place an order. It has 28 REST endpoints, JWT authentication and a MySQL database.

## Contents

- [Features](#features)
- [Tech stack](#tech-stack)
- [Architecture](#architecture)
- [Database design](#database-design)
- [Getting started](#getting-started)
- [Configuration](#configuration)
- [Authentication](#authentication)
- [API reference](#api-reference)
- [Example: place an order](#example-place-an-order)
- [Error responses](#error-responses)
- [Project structure](#project-structure)
- [Roadmap](#roadmap)
- [Author](#author)

## Features

**Accounts**
- Sign up, sign in and sign out
- Passwords hashed with BCrypt
- Stateless sessions, with the JWT stored in a cookie
- Three user roles: `USER`, `SELLER` and `ADMIN`

**Catalogue**
- Create, read, update and delete categories and products
- Product search by category or keyword
- Pagination and sorting on every category and product list
- Sale price calculated from the price and discount
- Product image upload

**Cart**
- Stock is checked before a product is added
- Cart total is recalculated when items change
- A product price change also updates the carts that contain it

**Checkout**
- Multiple saved addresses per user
- An order stores the price and discount of each item at the time of purchase
- Placing an order records the payment details, reduces stock and empties the cart in a single database transaction

**Error handling**
- One global exception handler returns JSON errors for invalid sign-up data, missing records and broken business rules

## Tech stack

| Area | Technology |
|---|---|
| Language | Java 21 |
| Framework | Spring Boot 4.1.1, Spring MVC |
| Security | Spring Security, JJWT 0.13.0, BCrypt |
| Data access | Spring Data JPA, Hibernate |
| Database | MySQL |
| Validation | Jakarta Bean Validation |
| Object mapping | ModelMapper 3.2.4 |
| Boilerplate reduction | Lombok |
| Build tool | Maven Wrapper |

## Architecture

The code is split into layers. Controllers handle HTTP, services hold the business rules and repositories talk to the database. DTOs keep the database entities out of the API responses.

```mermaid
flowchart LR
    Client["Client"] --> Filter["JWT filter"]
    Filter --> Controller["Controllers"]
    Controller --> Service["Services"]
    Service --> Repository["Repositories"]
    Repository --> DB[("MySQL")]
    Service -.->|exception| Handler["Global exception handler"]
    Handler -.->|JSON error| Client
```

## Database design

```mermaid
erDiagram
    USER }o--o{ ROLE : has
    USER ||--o{ ADDRESS : saves
    USER ||--o| CART : owns
    USER |o--o{ PRODUCT : sells
    CATEGORY ||--o{ PRODUCT : contains
    CART ||--o{ CART_ITEM : holds
    PRODUCT ||--o{ CART_ITEM : "added as"
    ORDER ||--|{ ORDER_ITEM : includes
    PRODUCT ||--o{ ORDER_ITEM : "ordered as"
    ADDRESS ||--o{ ORDER : "ships to"
    ORDER ||--|| PAYMENT : "paid by"
```

## Getting started

### Prerequisites

- **JDK 21.** Use exactly version 21, because the build turns on Java preview features, which are tied to one version.
- **MySQL 8**, running on port `3306`
- **Git**

Maven is not needed. The project includes the Maven Wrapper.

### 1. Clone the repository

```bash
git clone https://github.com/Karansahni18/shopforge-ecommerce-api.git
cd shopforge-ecommerce-api
```

### 2. Create the database

```sql
CREATE DATABASE ecommerce;
```

Hibernate creates the tables the first time the app starts.

### 3. Add your secrets

Create a file named `.env` in the project root, next to `pom.xml`:

```properties
DB_USERNAME=your_mysql_username
DB_PASSWORD=your_mysql_password
JWT_SECRET=your_base64_secret
```

`JWT_SECRET` must be a Base64 string made from at least 32 random bytes. You can generate one in Git Bash, macOS or Linux:

```bash
openssl rand -base64 48
```

`.env` is listed in `.gitignore`, so it is never committed.

### 4. Run the app

Run this from the project root so that Spring can find `.env`.

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

macOS or Linux:

```bash
chmod +x mvnw
./mvnw spring-boot:run
```

The API is now available at `http://localhost:8080`.

### Demo accounts

These accounts are created on startup for local testing. Remove them before deploying the app.

| Username | Password | Roles |
|---|---|---|
| `user1` | `password1` | USER |
| `seller1` | `password2` | SELLER |
| `admin` | `adminPass` | USER, SELLER, ADMIN |

## Configuration

These settings are in `src/main/resources/application.properties`.

| Property | Value | Purpose |
|---|---|---|
| `spring.datasource.url` | `jdbc:mysql://localhost:3306/ecommerce` | Database address |
| `spring.datasource.username` | `${DB_USERNAME}` | Read from `.env` |
| `spring.datasource.password` | `${DB_PASSWORD}` | Read from `.env` |
| `spring.app.jwtSecret` | `${JWT_SECRET}` | Read from `.env` |
| `spring.app.jwtExpirationMs` | `300000` | Token lifetime (5 minutes) |
| `spring.ecom.app.jwtCookieName` | `springBootEcom` | Name of the login cookie |
| `project.image` | `images/` | Folder for uploaded product images |

## Authentication

1. Send your username and password to `POST /api/auth/signin`.
2. The response sets a cookie named `springBootEcom` that contains the JWT.
3. Send that cookie with every later request. Postman and browsers do this automatically.
4. The token expires after 5 minutes. Sign in again to get a new one.

Every endpoint needs a signed-in user, except sign-up, sign-in, sign-out and `GET /api/auth/username`.

## API reference

Base URL: `http://localhost:8080`

### Auth

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/signup` | Create an account |
| POST | `/api/auth/signin` | Sign in and receive the JWT cookie |
| POST | `/api/auth/signout` | Clear the JWT cookie |
| GET | `/api/auth/username` | Get the current username |
| GET | `/api/auth/user` | Get the current user's ID, username and roles |

### Categories

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/public/categories` | List categories |
| POST | `/api/public/categories` | Create a category |
| PUT | `/api/public/categories/{categoryId}` | Update a category |
| DELETE | `/api/admin/categories/{categoryId}` | Delete a category |

### Products

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/public/products` | List products |
| GET | `/api/public/categories/{categoryId}/products` | List products in a category |
| GET | `/api/public/products/keyword/{keyword}` | Search products by name |
| POST | `/api/admin/categories/{categoryId}/product` | Add a product to a category |
| PUT | `/api/admin/products/{productId}` | Update a product |
| DELETE | `/api/admin/products/{productId}` | Delete a product |
| PUT | `/api/products/{productId}/image` | Upload a product image (form field: `image`) |

### Cart

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/carts/products/{productId}/quantity/{quantity}` | Add a product to the cart |
| GET | `/api/carts/users/cart` | Get the current user's cart |
| GET | `/api/carts` | List all carts |
| PUT | `/api/cart/products/{productId}/quantity/{operation}` | Change a quantity by one (`add` or `delete`) |
| DELETE | `/api/carts/{cartId}/product/{productId}` | Remove a product from a cart |

### Addresses

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/addresses` | Save an address for the current user |
| GET | `/api/users/addresses` | List the current user's addresses |
| GET | `/api/addresses` | List all addresses |
| GET | `/api/addresses/{addressId}` | Get one address |
| PUT | `/api/addresses/{addressId}` | Update an address |
| DELETE | `/api/addresses/{addressId}` | Delete an address |

### Orders

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/order/users/payments/{paymentMethod}` | Place an order from the current user's cart |

### Pagination and sorting

The category and product lists accept these optional query parameters:

| Parameter | Default | Description |
|---|---|---|
| `pageNumber` | `0` | Page to return, starting at 0 |
| `pageSize` | `50` | Number of items per page |
| `sortBy` | `categoryId` or `productId` | Field to sort by |
| `sortOrder` | `asc` | `asc` or `desc` |

Products in a category are always sorted by price first.

Example: `GET /api/public/products?pageNumber=0&pageSize=10&sortBy=price&sortOrder=desc`

## Example: place an order

Send these requests in order from Postman. Replace the IDs with the ones returned by your own database.

**1. Sign in:** `POST /api/auth/signin`

```json
{
  "username": "admin",
  "password": "adminPass"
}
```

**2. Create a category:** `POST /api/public/categories`

```json
{
  "categoryName": "Electronics"
}
```

**3. Add a product:** `POST /api/admin/categories/1/product`

```json
{
  "productName": "Wireless Mouse",
  "description": "Bluetooth mouse with a silent click",
  "quantity": 50,
  "price": 1000,
  "discount": 10
}
```

The sale price is calculated as `1000 - 10% = 900`.

**4. Add it to the cart:** `POST /api/carts/products/1/quantity/2`

**5. Save an address:** `POST /api/addresses`

```json
{
  "street": "12 Station Road",
  "buildingName": "Green Residency",
  "city": "Jaipur",
  "state": "Rajasthan",
  "country": "India",
  "pincode": "302001"
}
```

**6. Place the order:** `POST /api/order/users/payments/CARD`

```json
{
  "addressId": 1,
  "pgName": "TestGateway",
  "pgPaymentId": "pay_test_001",
  "pgStatus": "SUCCESS",
  "pgResponseMessage": "Payment received"
}
```

The API stores the payment details it is given. It does not charge a card or contact a payment gateway. The payment method in the URL needs at least 4 characters.

## Error responses

Missing records and broken business rules use this format:

```json
{
  "message": "Cart is empty",
  "status": false
}
```

Invalid sign-up data returns one message per field.

| Status | Meaning |
|---|---|
| `400 Bad Request` | Invalid sign-up data or a broken business rule, such as adding more items than are in stock |
| `401 Unauthorized` | Not signed in, wrong credentials or an expired token |
| `404 Not Found` | The requested record does not exist |

## Project structure

```text
src/main/java/com/ecommerce/project
├── config          App constants and ModelMapper setup
├── controller      REST endpoints
├── exceptions      Custom exceptions and the global handler
├── model           JPA entities
├── payload         Request and response DTOs
├── repositories    Spring Data JPA repositories
├── security        Security rules, JWT filter and user details
├── service         Business logic
├── util            Helper for the signed-in user
└── SbEcomApplication.java
```

## Roadmap

- [ ] Restrict admin and seller endpoints by role
- [ ] Allow product browsing without signing in
- [ ] Add order history and order status updates
- [ ] Add interactive API documentation with Swagger
- [ ] Add unit and integration tests
- [ ] Integrate a real payment gateway
- [ ] Deploy to the cloud

## Author

**Karan Sahni**

- GitHub: [@Karansahni18](https://github.com/Karansahni18)
- Portfolio: [karansahni18.github.io](https://karansahni18.github.io)
- Project: [karansahni18.github.io](https://github.com/Karansahni18/ShopForge)
