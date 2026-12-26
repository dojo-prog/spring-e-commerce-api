# E-Commerce API

A RESTful e-commerce backend built with **Java 25, Spring Boot 4.2.1, and PostgreSQL**. The application provides customer account management, JWT authentication, product catalog management, shopping carts, discount coupons, inventory tracking, checkout, order processing, and payment management.

The project emphasizes **transaction management, domain-driven organization, concurrency control, and business rule enforcement** through a layered Spring Boot architecture.

## Table of Contents

- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Business Workflows](#business-workflows)
  - [Authentication and Authorization](#authentication-and-authorization)
  - [Product Catalog](#product-catalog)
  - [Shopping Cart and Addresses](#shopping-cart-and-addresses)
  - [Checkout](#checkout)
  - [Payment Processing](#payment-processing)
  - [Inventory Management](#inventory-management)
  - [Order Management](#order-management)
  - [Discount Coupons](#discount-coupons)
- [API Reference](#api-reference)
- [Database Design](#database-design)
- [Configuration](#configuration)
- [Getting Started](#getting-started)
- [Postman Collection](#postman-collection)
- [Project Structure](#project-structure)
- [Testing and Build](#testing-and-build)
- [Error Handling](#error-handling)
- [Known Limitations](#known-limitations)

---

## Features

### Authentication and User Management

- JWT-based authentication with access and refresh tokens.
- Refresh token rotation and revocation.
- BCrypt password hashing.
- Role-based authorization with `CUSTOMER`, `ADMIN`, and `INVENTORY_MANAGER` roles.
- Customer registration and profile management.
- Administrative user management, including account activation, deactivation, and role management.

### Product Catalog

- Category and product management.
- Product SKU and category-scoped name uniqueness.
- Public catalog browsing with pagination, sorting, and filtering.
- Product activation and deactivation.
- Automatic inventory record creation when a product is created.

### Shopping Cart and Addresses

- Persistent, user-specific shopping carts.
- Stock-aware cart quantity validation.
- Automatic cart creation during registration.
- Customer address management with ownership validation.
- Default address management and a three-address limit.

### Checkout and Orders

- Server-side order total calculation.
- Discount coupon application and validation.
- Product, price, and shipping address snapshots.
- Transactional order creation.
- Inventory reservation during checkout.
- Order status management and cancellation workflows.

### Inventory Management

- Stock-in and stock-out operations.
- Inventory reservations and releases.
- Reservation-to-stock conversion.
- Manual stock adjustments.
- Stock movement audit records.
- Pessimistic locking for inventory mutations.

### Payment Processing

- Provider abstraction with a configurable mock payment provider.
- Payment creation and state management.
- Payment retries for failed transactions.
- Cash-on-delivery support.
- Administrative COD payment confirmation.
- Full refunds for successful payments.
- Idempotency keys for provider charge and refund operations.

---

## Technology Stack

| Category              | Technology                  |
| --------------------- | --------------------------- |
| Language              | Java 25                     |
| Framework             | Spring Boot 4.2.1           |
| Web                   | Spring Web MVC              |
| Security              | Spring Security             |
| Authentication        | JJWT 0.13.0                 |
| ORM                   | Spring Data JPA / Hibernate |
| Database              | PostgreSQL                  |
| Database Migrations   | Flyway                      |
| Validation            | Jakarta Bean Validation     |
| Boilerplate Reduction | Lombok                      |
| Build Tool            | Maven                       |
| Testing               | JUnit / Spring Boot Test    |
| API Testing           | Postman                     |

---

## Architecture

The application follows a **layered, domain-oriented architecture**. Each business domain maintains its own controllers, services, repositories, entities, DTOs, and supporting classes.

### Request Lifecycle

```text
          HTTP Request
                |
                v
       Spring Security Filter
                |
                v
       JWT Authentication
                |
                v
          Controller
                |
                v
         Application Service
                |
         +------+------+
         |             |
         v             v
    Domain Rules   External Provider
         |
         v
      Repository
         |
         v
      PostgreSQL
```

### Architectural Responsibilities

| Layer               | Responsibility                                                                   |
| ------------------- | -------------------------------------------------------------------------------- |
| Controller          | Handles HTTP requests, validation, and response construction.                    |
| Service             | Coordinates application workflows and business operations.                       |
| Transaction Service | Encapsulates atomic database operations and transaction boundaries where needed. |
| Repository          | Handles database access through Spring Data JPA.                                 |
| Entity              | Represents persistent domain data and relationships.                             |
| DTO                 | Defines API request and response contracts.                                      |
| Mapper              | Converts between entities and DTOs.                                              |
| Specification       | Builds dynamic database queries for filtering and searching.                     |
| Validation          | Enforces domain-specific validation rules.                                       |

### Checkout and Payment Transaction Management

Checkout and payment processing use separate transactional phases to prevent external provider calls from holding database transactions open.

```text
CheckoutService.checkout()
        |
        v
CheckoutTransactionService
.createCheckoutOrder()                 [TX 1]
        |
        | Commit
        v
PaymentService.payOrder()
        |
        v
PaymentTransactionService
.prepareCharge()                       [TX 2]
        |
        | Commit / Release Locks
        v
PaymentProvider.charge()               [No Transaction]
        |
        v
PaymentTransactionService
.completeCharge()                      [TX 3]
        |
        | Commit
        v
Build CheckoutResponse
```

**Transaction responsibilities:**

- **TX 1 — CheckoutTransactionService:** Creates the order and order items, reserves inventory, records coupon usage, and clears the cart.
- **TX 2 — PaymentTransactionService:** Locks the order and payment, validates payment eligibility, and creates or prepares the payment record.
- **Provider operation:** Communicates with the payment provider outside a database transaction.
- **TX 3 — PaymentTransactionService:** Validates the provider result and persists the resulting payment and order states.

This separation keeps database transactions short-lived while maintaining atomicity for related persistence operations.

### Main Domain Packages

| Package                 | Responsibility                                                |
| ----------------------- | ------------------------------------------------------------- |
| `auth`                  | Registration, login, refresh, and logout.                     |
| `security`              | JWT authentication, security configuration, and user details. |
| `user`                  | User management and account lifecycle.                        |
| `refresh_token`         | Persistent refresh token management.                          |
| `category`              | Product category management.                                  |
| `product`               | Product catalog management.                                   |
| `inventory`             | Stock management and reservations.                            |
| `stock_movement`        | Inventory movement audit records.                             |
| `cart` / `cart_item`    | Shopping cart management.                                     |
| `address`               | Customer shipping addresses.                                  |
| `discount_coupon`       | Coupon management and validation.                             |
| `discount_coupon_usage` | Coupon usage tracking.                                        |
| `checkout`              | Checkout orchestration.                                       |
| `order` / `order_item`  | Order lifecycle and order item snapshots.                     |
| `payment`               | Payment lifecycle, provider abstraction, and refunds.         |
| `common`                | Shared responses, exceptions, and pagination utilities.       |

---

## Business Workflows

### Authentication and Authorization

The application uses JWT-based authentication with short-lived access tokens and persistent refresh tokens.

**Authentication flow:**

1. A customer registers or logs in.
2. The application validates credentials.
3. Passwords are verified using BCrypt.
4. An access token and refresh token are issued.
5. Refresh tokens are stored as SHA-256 hashes.
6. Refresh requests revoke the previous token and issue a new token pair.
7. Logout revokes the supplied refresh token.

**Token configuration:**

| Token         | Default Lifetime |
| ------------- | ---------------- |
| Access Token  | 15 minutes       |
| Refresh Token | 3 days           |

Protected endpoints require:

```http
Authorization: Bearer <accessToken>
```

**Roles:**

| Role                | Permissions                                                     |
| ------------------- | --------------------------------------------------------------- |
| `CUSTOMER`          | Manage personal account, cart, and addresses; perform checkout. |
| `ADMIN`             | Manage users, catalog, coupons, orders, and payments.           |
| `INVENTORY_MANAGER` | Perform inventory and stock management operations.              |

Roles are exposed as Spring Security authorities using the `ROLE_` prefix.

**Development seed accounts:**

| Role              | Email                        | Password   |
| ----------------- | ---------------------------- | ---------- |
| ADMIN             | `admin@dojo.com`             | `testPass` |
| INVENTORY_MANAGER | `inventory.manager@dojo.com` | `testPass` |

These accounts are created on startup when `app.seed.enabled=true` and do not already exist.

### Product Catalog

- Categories have unique names and an active status.
- Products have unique SKUs and category-scoped unique names.
- Public endpoints only expose active categories and products.
- Administrative endpoints support product and category management.
- Creating a product automatically creates an inventory record initialized with zero stock.

Product listings support keyword searches, category filtering, price ranges, pagination, and sorting.

### Shopping Cart and Addresses

**Shopping Cart**

- Each registered customer receives one persistent cart.
- Cart items reference products and their requested quantities.
- Adding an existing product merges the requested quantity with the existing cart item.
- Product availability is checked using:

  `availableQuantity = quantityOnHand - reservedQuantity`

- Inactive products and insufficient stock are rejected.
- Cart items are cleared after successful order creation.

**Addresses**

- Each customer can maintain up to three addresses.
- Addresses are scoped to the authenticated customer.
- Only one address can be the default address.
- Setting a new default address clears the previous default.
- Checkout snapshots the selected shipping address onto the order.

### Checkout

**Endpoint:** `POST /api/v1/checkout`

Checkout is handled server-side to ensure that prices, discounts, and inventory availability are validated before an order is created.

**Checkout process:**

1. Retrieves the authenticated user's cart and validates that it is not empty.
2. Validates ownership of the selected shipping address.
3. Checks product availability and calculates line totals.
4. Validates the supplied discount coupon, if any.
5. Calculates subtotal, discount, shipping fee, and final order total.
6. Creates the order with `PENDING_PAYMENT` status.
7. Saves order items with product and price snapshots.
8. Reserves inventory for each order item.
9. Records coupon usage and increments the coupon usage count.
10. Clears the customer's cart.
11. Initiates payment using the selected payment method.

**Order total calculation:**

```text
Subtotal
   - Coupon Discount
   + Shipping Fee
   = Total Amount
```

The current shipping fee is fixed at `0.00`.

**Checkout payment outcomes:**

| Payment Method / Outcome | Order Status      | Payment Status |
| ------------------------ | ----------------- | -------------- |
| Provider success         | `PAID`            | `SUCCESS`      |
| Provider failure         | `PAYMENT_FAILED`  | `FAILED`       |
| Cash on delivery         | `PENDING_PAYMENT` | `PENDING`      |

If checkout validation or inventory reservation fails during order creation, the entire order-creation transaction rolls back.

### Payment Processing

**Payment methods:**

- `CREDIT_CARD`
- `E_WALLET`
- `BANK_TRANSFER`
- `CASH_ON_DELIVERY`

**Payment statuses:**

- `PENDING`
- `SUCCESS`
- `FAILED`
- `REFUNDED`

**Allowed payment transitions:**

```text
PENDING  -> SUCCESS | FAILED
FAILED   -> PENDING
SUCCESS  -> REFUNDED
REFUNDED -> Terminal
```

**Payment responsibilities:**

- `PaymentService` orchestrates payment and refund workflows.
- `PaymentTransactionService` owns transactional payment and order state changes.
- `PaymentProvider` defines the external payment provider contract.
- `MockPaymentProvider` implements the provider contract for development and testing.

**Payment retry**

Failed payments can be retried through `POST /api/v1/payments`.

A retry:

1. Locks the order and existing payment.
2. Validates the order and payment states.
3. Resets the payment from `FAILED` to `PENDING`.
4. Clears the previous transaction reference.
5. Calls the payment provider outside the database transaction.
6. Persists the new outcome.

Provider operations use deterministic idempotency keys based on the payment ID:

```text
charge-<paymentId>
refund-<paymentId>
```

**Cash on Delivery**

COD payments do not invoke the payment provider.

- Payment remains `PENDING`.
- Order remains `PENDING_PAYMENT`.
- An administrator confirms collection through the COD confirmation endpoint.
- Successful confirmation changes payment to `SUCCESS` and order to `PAID`.

**Refunds**

- Only successful payments can be refunded.
- Non-COD refunds are processed through the configured payment provider.
- COD refunds are handled locally without invoking an external provider.
- The current implementation supports full refunds only.

**Mock Payment Provider**

The default provider is `mock`.

| Property                      | Default   | Purpose                     |
| ----------------------------- | --------- | --------------------------- |
| `payment.provider`            | `mock`    | Selects the provider.       |
| `payment.mock.charge-outcome` | `SUCCESS` | Simulates payment outcomes. |
| `payment.mock.refund-outcome` | `SUCCESS` | Simulates refund outcomes.  |

Set either outcome to `FAILED` to exercise failure and retry scenarios.

### Inventory Management

Inventory tracks two quantities:

| Field              | Description                            |
| ------------------ | -------------------------------------- |
| `quantityOnHand`   | Physical stock recorded for a product. |
| `reservedQuantity` | Stock currently reserved for orders.   |

Available stock is calculated as:

```text
availableQuantity = quantityOnHand - reservedQuantity
```

**Supported operations:**

| Operation                 | Description                                              |
| ------------------------- | -------------------------------------------------------- |
| Stock In                  | Increases physical stock.                                |
| Stock Out                 | Removes available physical stock.                        |
| Add Reservation           | Reserves available stock for an order.                   |
| Release Reservation       | Releases previously reserved stock.                      |
| Move Reservation to Stock | Converts reserved stock into a physical stock deduction. |
| Adjustment                | Sets the on-hand quantity to a specified value.          |

Every inventory mutation records a corresponding `StockMovement` for auditing.

**Concurrency control:**

Inventory rows are locked for update during mutations using pessimistic locking.

This prevents concurrent stock operations from incorrectly modifying the same inventory record and helps maintain:

```text
quantityOnHand >= reservedQuantity
```

**Inventory lifecycle during order processing:**

- Checkout reserves the requested stock.
- Delivery releases the remaining reservation.
- Cancellation restores reserved quantities to available stock.

### Order Management

**Order statuses:**

```text
PENDING_PAYMENT
PAYMENT_FAILED
PAID
PROCESSING
SHIPPED
DELIVERED
CANCELLED
CANCELLATION_PENDING
```

**Allowed transitions:**

```text
PENDING_PAYMENT      -> PAID | PAYMENT_FAILED | CANCELLED
                         | CANCELLATION_PENDING

PAYMENT_FAILED       -> PAID | CANCELLED | CANCELLATION_PENDING

PAID                 -> PROCESSING | CANCELLATION_PENDING

PROCESSING           -> SHIPPED | CANCELLATION_PENDING

SHIPPED              -> DELIVERED

CANCELLATION_PENDING -> CANCELLED

DELIVERED, CANCELLED -> Terminal
```

Order transitions are validated before being applied.

**Cancellation workflow:**

1. Validates whether the order can be cancelled.
2. Locks the relevant order, payment, and inventory records.
3. If the payment is successful, transitions the order to `CANCELLATION_PENDING`.
4. Initiates the refund when required.
5. Transitions the order to `CANCELLED` after successful refund processing.
6. Restores reserved inventory to available stock.

If the refund fails, the order remains `CANCELLATION_PENDING`, allowing the cancellation workflow to be retried.

Orders that are already shipped or delivered cannot be cancelled.

### Discount Coupons

Supported coupon types:

- `FIXED_AMOUNT`
- `PERCENTAGE`

Coupon validation includes:

- Unique coupon codes.
- Active status.
- Start and end dates.
- Minimum order amount.
- Global usage limits.
- Maximum discount caps.
- Positive discount values.
- Percentage discounts not exceeding 100%.

Coupon usage is recorded against the order during checkout.

---

## API Reference

**Base URL:** `http://localhost:8080`

**API Prefix:** `/api/v1`

All requests and responses use JSON unless otherwise specified.

Protected endpoints require a Bearer access token.

### Response Format

Successful responses use the following structure:

```json
{
  "success": true,
  "message": "Resource retrieved successfully",
  "data": {}
}
```

Error responses:

```json
{
  "timestamp": "2026-01-01T12:00:00",
  "status": 404,
  "error": "Not Found",
  "message": "Product not found",
  "fieldErrors": null
}
```

Validation errors include field-specific messages in `fieldErrors`.

### Pagination and Sorting

Paginated endpoints support:

| Parameter   | Default | Description                       |
| ----------- | ------- | --------------------------------- |
| `page`      | `0`     | Zero-based page number.           |
| `size`      | `10`    | Page size (1–100).                |
| `direction` | `DESC`  | Sort direction (`ASC` or `DESC`). |

List endpoints return Spring Data `Page` metadata within the `data` property.

### Endpoints

#### Authentication

| Method | Endpoint         | Access | Description                    |
| ------ | ---------------- | ------ | ------------------------------ |
| POST   | `/auth/register` | Public | Register a customer.           |
| POST   | `/auth/login`    | Public | Authenticate and issue tokens. |
| POST   | `/auth/refresh`  | Public | Rotate refresh token.          |
| POST   | `/auth/logout`   | Public | Revoke refresh token.          |

#### Users

| Method | Endpoint    | Access        | Description               |
| ------ | ----------- | ------------- | ------------------------- |
| GET    | `/users/me` | Authenticated | Get current user profile. |

#### Admin Users

| Method | Endpoint                        | Access | Description              |
| ------ | ------------------------------- | ------ | ------------------------ |
| GET    | `/admin/users`                  | ADMIN  | List non-customer users. |
| GET    | `/admin/users/customers`        | ADMIN  | List customers.          |
| GET    | `/admin/users/{id}`             | ADMIN  | Get user details.        |
| POST   | `/admin/users`                  | ADMIN  | Create a staff user.     |
| PATCH  | `/admin/users/me`               | ADMIN  | Update own profile.      |
| PUT    | `/admin/users/{id}/credentials` | ADMIN  | Update user credentials. |
| PATCH  | `/admin/users/{id}/role`        | ADMIN  | Change user role.        |
| PATCH  | `/admin/users/{id}/deactivate`  | ADMIN  | Deactivate account.      |
| PATCH  | `/admin/users/{id}/activate`    | ADMIN  | Activate account.        |

#### Categories and Products

| Method | Endpoint                 | Access | Description                   |
| ------ | ------------------------ | ------ | ----------------------------- |
| GET    | `/categories`            | Public | List active categories.       |
| GET    | `/categories/{id}`       | Public | Get active category.          |
| GET    | `/admin/categories`      | ADMIN  | List all categories.          |
| GET    | `/admin/categories/{id}` | ADMIN  | Get category.                 |
| POST   | `/admin/categories`      | ADMIN  | Create category.              |
| PUT    | `/admin/categories/{id}` | ADMIN  | Update category.              |
| DELETE | `/admin/categories/{id}` | ADMIN  | Delete category.              |
| GET    | `/products`              | Public | List active products.         |
| GET    | `/products/{id}`         | Public | Get active product.           |
| GET    | `/admin/products`        | ADMIN  | List all products.            |
| GET    | `/admin/products/{id}`   | ADMIN  | Get product.                  |
| POST   | `/admin/products`        | ADMIN  | Create product and inventory. |
| PUT    | `/admin/products/{id}`   | ADMIN  | Update product.               |
| DELETE | `/admin/products/{id}`   | ADMIN  | Delete product.               |

#### Discount Coupons

| Method | Endpoint              | Access | Description          |
| ------ | --------------------- | ------ | -------------------- |
| GET    | `/coupons`            | Public | List active coupons. |
| GET    | `/coupons/{id}`       | Public | Get active coupon.   |
| GET    | `/admin/coupons`      | ADMIN  | List coupons.        |
| GET    | `/admin/coupons/{id}` | ADMIN  | Get coupon.          |
| POST   | `/admin/coupons`      | ADMIN  | Create coupon.       |
| PUT    | `/admin/coupons/{id}` | ADMIN  | Update coupon.       |
| DELETE | `/admin/coupons/{id}` | ADMIN  | Delete coupon.       |

#### Cart and Addresses

| Method | Endpoint                  | Access        | Description           |
| ------ | ------------------------- | ------------- | --------------------- |
| GET    | `/cart/items`             | Authenticated | List cart items.      |
| POST   | `/cart/items`             | Authenticated | Add product to cart.  |
| PATCH  | `/cart/items`             | Authenticated | Update cart quantity. |
| DELETE | `/cart/items/{id}`        | Authenticated | Remove cart item.     |
| GET    | `/addresses`              | Authenticated | List addresses.       |
| GET    | `/addresses/{id}`         | Authenticated | Get address.          |
| POST   | `/addresses`              | Authenticated | Create address.       |
| PUT    | `/addresses/{id}`         | Authenticated | Update address.       |
| DELETE | `/addresses/{id}`         | Authenticated | Delete address.       |
| PATCH  | `/addresses/{id}/default` | Authenticated | Set default address.  |

#### Checkout and Payments

| Method | Endpoint                                       | Access        | Description                        |
| ------ | ---------------------------------------------- | ------------- | ---------------------------------- |
| POST   | `/checkout`                                    | Authenticated | Create order and initiate payment. |
| POST   | `/payments`                                    | Authenticated | Pay or retry payment.              |
| GET    | `/admin/payments`                              | ADMIN         | Search and list payments.          |
| POST   | `/admin/payments/orders/{orderId}/confirm-cod` | ADMIN         | Confirm COD payment.               |
| POST   | `/admin/payments/{paymentId}/refund`           | ADMIN         | Refund successful payment.         |

#### Inventory

All inventory endpoints require `ADMIN` or `INVENTORY_MANAGER`.

| Method | Endpoint                                             | Description                             |
| ------ | ---------------------------------------------------- | --------------------------------------- |
| GET    | `/admin/inventories`                                 | List inventories.                       |
| GET    | `/admin/inventories/{id}`                            | Get inventory.                          |
| POST   | `/admin/inventories/{id}/stock-in`                   | Add stock.                              |
| POST   | `/admin/inventories/{id}/stock-out`                  | Remove available stock.                 |
| POST   | `/admin/inventories/{id}/reservations`               | Reserve stock.                          |
| POST   | `/admin/inventories/{id}/reservations/release`       | Release reservation.                    |
| POST   | `/admin/inventories/{id}/reservations/move-to-stock` | Convert reservation to stock deduction. |
| PATCH  | `/admin/inventories/{id}/adjust`                     | Adjust stock quantity.                  |

#### Admin Orders

| Method | Endpoint                    | Access | Description                    |
| ------ | --------------------------- | ------ | ------------------------------ |
| GET    | `/admin/orders`             | ADMIN  | Search and list orders.        |
| GET    | `/admin/orders/{id}`        | ADMIN  | Get order details.             |
| POST   | `/admin/orders/{id}/cancel` | ADMIN  | Execute cancellation workflow. |
| PATCH  | `/admin/orders/{id}/status` | ADMIN  | Update order status.           |

All endpoints above are relative to `/api/v1`.

### Request Body Examples

**Register**

```json
{
  "email": "customer@dojo.com",
  "password": "testPass",
  "confirmPassword": "testPass",
  "firstName": "Customer",
  "lastName": "User"
}
```

**Create Product**

```json
{
  "sku": "SKU-001",
  "name": "Sample Product",
  "description": "Sample product description",
  "price": 999.99,
  "categoryId": "<category-uuid>",
  "active": true
}
```

**Create Coupon**

```json
{
  "code": "WELCOME10",
  "type": "PERCENTAGE",
  "value": 10.0,
  "minOrderAmount": 500.0,
  "maxDiscount": 200.0,
  "usageLimit": 100,
  "active": true,
  "startDate": "2026-01-01",
  "endDate": "2027-12-31"
}
```

**Add Cart Item**

```json
{
  "productId": "<product-uuid>",
  "quantity": 2
}
```

**Create Address**

```json
{
  "recipientName": "Juan Dela Cruz",
  "phoneNumber": "09171234567",
  "addressLine": "123 Ayala Avenue",
  "barangay": "Bel-Air",
  "city": "Makati",
  "province": "Metro Manila",
  "postalCode": "1209",
  "defaultAddress": true
}
```

**Checkout**

```json
{
  "addressId": "<address-uuid>",
  "paymentMethod": "CREDIT_CARD",
  "couponCode": "WELCOME10"
}
```

**Pay or Retry Payment**

```json
{
  "orderId": "<order-uuid>",
  "paymentMethod": "CREDIT_CARD"
}
```

---

## Database Design

**Database:** PostgreSQL

**Local database:** `spring_e_commerce_dev`

Flyway manages database schema changes, while Hibernate uses `ddl-auto: validate` to verify entity-to-schema consistency.

### Main Tables

| Table                    | Responsibility                                    |
| ------------------------ | ------------------------------------------------- |
| `users`                  | Customer and staff accounts.                      |
| `refresh_tokens`         | Hashed refresh tokens and revocation information. |
| `addresses`              | Customer shipping addresses.                      |
| `categories`             | Product categories.                               |
| `products`               | Product catalog.                                  |
| `carts`                  | Customer shopping carts.                          |
| `cart_items`             | Cart products and quantities.                     |
| `inventories`            | Physical and reserved stock.                      |
| `stock_movements`        | Inventory audit history.                          |
| `discount_coupons`       | Coupon definitions.                               |
| `discount_coupon_usages` | Coupon usage records.                             |
| `orders`                 | Order information and status.                     |
| `order_items`            | Order item snapshots.                             |
| `payments`               | Payment records and provider references.          |

### Entity Relationships

```text
User
 |
 +--- 1:1 Cart
 |       |
 |       +--- 1:N CartItem
 |                |
 |                +--- N:1 Product
 |
 +--- 1:N Address
 |
 +--- 1:N Order
 |       |
 |       +--- 1:N OrderItem
 |       |       |
 |       |       +--- N:1 Product
 |       |
 |       +--- 1:1 Payment
 |
 +--- 1:N RefreshToken

Category
 |
 +--- 1:N Product
          |
          +--- 1:1 Inventory
          |
          +--- 1:N StockMovement

DiscountCoupon
 |
 +--- 1:N DiscountCouponUsage
                  |
                  +--- N:1 Order
```

### Database Constraints

Important database constraints include:

- Unique user emails, product SKUs, category names, and order numbers.
- Unique cart per user and inventory per product.
- Unique payment per order.
- Unique product name within a category.
- Unique product per cart.
- Non-negative stock quantities.
- `quantity_on_hand >= reserved_quantity`.
- Valid enum values enforced through database constraints.
- Order item line totals constrained to the corresponding unit price multiplied by quantity.

### Database Migrations

Migration files are located in:

```text
src/main/resources/db/migration/
```

Migrations currently run from `V1` through `V15`.

Flyway automatically applies pending migrations during application startup.

---

## Configuration

Main configuration file:

```text
src/main/resources/application.yml
```

The application imports environment variables from an optional `.env` file.

### Environment Variables

Create a `.env` file using `.env.example`:

```dotenv
DB_USERNAME=postgres
DB_PASSWORD=your_database_password
JWT_SECRET=your_long_random_secret_at_least_32_bytes
```

| Variable      | Purpose                    |
| ------------- | -------------------------- |
| `DB_USERNAME` | PostgreSQL username.       |
| `DB_PASSWORD` | PostgreSQL password.       |
| `JWT_SECRET`  | HMAC signing key for JWTs. |

**Security:** Never commit `.env` or production secrets to version control. The `.env` file is excluded through `.gitignore`.

### Application Properties

| Property                          | Default                                                  | Description                             |
| --------------------------------- | -------------------------------------------------------- | --------------------------------------- |
| `spring.datasource.url`           | `jdbc:postgresql://localhost:5432/spring_e_commerce_dev` | Database connection.                    |
| `spring.jpa.hibernate.ddl-auto`   | `validate`                                               | Schema validation.                      |
| `spring.jpa.show-sql`             | `true`                                                   | SQL logging.                            |
| `security.jwt.access-expiration`  | `900000`                                                 | Access token lifetime in milliseconds.  |
| `security.jwt.refresh-expiration` | `259200000`                                              | Refresh token lifetime in milliseconds. |
| `payment.provider`                | `mock`                                                   | Payment provider selection.             |
| `payment.mock.charge-outcome`     | `SUCCESS`                                                | Mock charge result.                     |
| `payment.mock.refund-outcome`     | `SUCCESS`                                                | Mock refund result.                     |
| `app.seed.enabled`                | `true`                                                   | Enable startup account seeding.         |

Example environment overrides:

```dotenv
PAYMENT_MOCK_CHARGE_OUTCOME=FAILED
PAYMENT_MOCK_REFUND_OUTCOME=FAILED
APP_SEED_ENABLED=false
```

---

## Getting Started

### Prerequisites

- Java 25
- PostgreSQL
- Maven Wrapper (included in the project)
- Postman or another HTTP client (optional)

### 1. Create the Database

Create a PostgreSQL database:

```sql
CREATE DATABASE spring_e_commerce_dev;
```

Alternatively, using `psql`:

```bash
psql -U postgres -c "CREATE DATABASE spring_e_commerce_dev;"
```

Ensure your configured database user has the required privileges.

### 2. Configure Environment Variables

Windows PowerShell:

```powershell
Copy-Item .env.example .env
```

Unix/macOS:

```bash
cp .env.example .env
```

Update `.env` with your database credentials and JWT secret.

### 3. Run the Application

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Unix/macOS:

```bash
./mvnw spring-boot:run
```

On startup:

1. Flyway applies pending migrations.
2. Hibernate validates the database schema.
3. The application initializes its Spring beans.
4. `UserSeeder` creates the development staff accounts when enabled.

The API is available at:

```text
http://localhost:8080
```

### 4. Authenticate

Login using the seeded administrator account:

```bash
curl -X POST http://localhost:8080/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@dojo.com","password":"testPass"}'
```

Extract `data.tokens.accessToken` from the response.

Use it in subsequent protected requests:

```http
Authorization: Bearer <accessToken>
```

Customers can register through:

```http
POST /api/v1/auth/register
```

### 5. Suggested End-to-End Workflow

1. Login as an administrator.
2. Create a product category.
3. Create a product.
4. Retrieve the product's inventory record.
5. Perform a stock-in operation.
6. Register or login as a customer.
7. Create a shipping address.
8. Add products to the shopping cart.
9. Optionally create and apply a discount coupon.
10. Submit checkout.
11. Confirm COD payments when applicable.
12. Manage order status, cancellation, and refunds through administrative endpoints.

---

## Postman Collection

The project includes a Postman v2.1 collection:

```text
docs/sb_e_commerce_api.postman_collection.json
```

The collection contains:

- 16 request folders.
- 64 API requests.
- Request body examples.
- Authorization configurations.
- Basic HTTP status assertions.
- Collection variables for authentication tokens and resource IDs.
- Scripts for automatically storing tokens and created resource identifiers.

### Main Collection Variables

```text
baseUrl
accessToken
refreshToken

customerAccessToken
customerRefreshToken
customerId

adminAccessToken
adminRefreshToken
adminUserId

inventoryAccessToken
inventoryRefreshToken

userId
categoryId
productId
inventoryId
couponId
cartItemId
addressId
orderId
paymentId
```

Import the collection into Postman and execute the authentication requests first to populate the token variables.

---

## Project Structure

```text
.
├── docs/
│   └── sb_e_commerce_api.postman_collection.json
│
├── src/
│   ├── main/
│   │   ├── java/com/doj0/e_commerce_api/
│   │   │   ├── address/
│   │   │   ├── auth/
│   │   │   ├── cart/
│   │   │   ├── cart_item/
│   │   │   ├── category/
│   │   │   ├── checkout/
│   │   │   ├── common/
│   │   │   ├── discount_coupon/
│   │   │   ├── discount_coupon_usage/
│   │   │   ├── inventory/
│   │   │   ├── order/
│   │   │   ├── order_item/
│   │   │   ├── payment/
│   │   │   ├── product/
│   │   │   ├── refresh_token/
│   │   │   ├── security/
│   │   │   ├── stock_movement/
│   │   │   ├── user/
│   │   │   └── ECommerceApiApplication.java
│   │   │
│   │   └── resources/
│   │       ├── application.yml
│   │       └── db/migration/
│   │
│   └── test/
│       └── java/com/doj0/e_commerce_api/
│
├── .env.example
├── .gitignore
├── mvnw
├── mvnw.cmd
└── pom.xml
```

Domain packages generally follow this structure:

```text
<domain>/
├── controller/
├── dto/
│   ├── request/
│   └── response/
├── entity/
├── enums/
├── mapper/
├── repository/
├── service/
├── specification/
└── validation/
```

Not every domain requires every package.

---

## Testing and Build

The project uses the Maven Wrapper.

**Compile without running tests:**

```powershell
.\mvnw.cmd -q -DskipTests compile
```

**Run tests:**

```powershell
.\mvnw.cmd test
```

**Create a clean package:**

```powershell
.\mvnw.cmd clean package
```

**Run the packaged application:**

```powershell
java -jar target/e-commerce-api-0.0.1-SNAPSHOT.jar
```

Unix/macOS equivalents:

```bash
./mvnw -q -DskipTests compile
./mvnw test
./mvnw clean package
```

The current test source includes the generated Spring Boot application context test. Running the suite requires the application context to initialize, including database and environment configuration.

---

## Error Handling

The application uses centralized exception handling through `GlobalExceptionHandler`.

| HTTP Status                  | Typical Scenarios                                                                                                 |
| ---------------------------- | ----------------------------------------------------------------------------------------------------------------- |
| `400 Bad Request`            | Validation failures, invalid parameters, business rule violations, invalid state transitions, insufficient stock. |
| `401 Unauthorized`           | Invalid credentials, expired or revoked tokens, authentication failures.                                          |
| `403 Forbidden`              | Authorization failures, disabled accounts, ownership violations.                                                  |
| `404 Not Found`              | Missing users, products, orders, addresses, payments, or other resources.                                         |
| `405 Method Not Allowed`     | Unsupported HTTP method.                                                                                          |
| `409 Conflict`               | Duplicate records and database constraint conflicts.                                                              |
| `415 Unsupported Media Type` | Unsupported request content type.                                                                                 |
| `500 Internal Server Error`  | Unexpected application errors.                                                                                    |

Exception handling includes:

- Bean validation error extraction.
- Custom domain exception handling.
- Database constraint violation translation.
- Consistent success and error response structures.
- Logging of unexpected exceptions.

---

## Known Limitations

The current implementation is a development-oriented e-commerce backend. The following capabilities are not yet implemented or are intentionally simplified:

- **Payment integration:** Uses `MockPaymentProvider`; no real Stripe or other payment gateway integration.
- **Asynchronous payments:** Payment processing currently follows a synchronous provider outcome contract. There is no webhook-based payment finalization.
- **Payment reconciliation:** No scheduled job for reconciling stale pending payments or provider/database inconsistencies.
- **Refunds:** Supports full refunds only; partial and asynchronous refund lifecycles are not modeled.
- **Shipping:** Shipping fees are fixed at `0.00`; no shipping provider integration.
- **Coupon restoration:** Coupon usage counts are not reversed when an order is cancelled.
- **Customer order history:** No customer-facing order-history or payment-history endpoints.
- **Cart totals:** Cart totals are calculated during checkout rather than through a dedicated cart-total endpoint.
- **Stock movement API:** Stock movement records are persisted for auditing but are not exposed through a public controller.
- **CORS:** No explicit CORS configuration is included.
- **Containerization:** No Docker Compose configuration is included; PostgreSQL must be provisioned separately.
- **Development credentials:** The startup seeder uses known development credentials. Disable it or change the credentials outside development environments.

The mock payment provider and current transaction boundaries provide a foundation for future integration with a real payment gateway, but production payment processing requires additional work around asynchronous confirmation, webhooks, idempotency, and reconciliation.
