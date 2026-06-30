# E-Commerce REST API

A REST API for an e-commerce platform — built with Java 17, Spring Boot 3, Spring Security (JWT), and MySQL. It covers everything from user registration to checkout and order management.

---

## What it does

- Users can register, log in, and get a JWT token for protected requests
- Customers can browse products, manage a shopping cart, and place orders
- Admins can create, update, and soft-delete products and categories
- Orders automatically deduct stock and simulate payment processing
- All errors return consistent, structured responses

---

## Project structure

```
com.ecommerce
├── config/           # Security config and data initialiser
├── controller/       # REST endpoints
├── dto/
│   ├── request/      # What the API receives (with validation)
│   └── response/     # What the API returns
├── exception/        # Custom exceptions and the global error handler
├── model/            # Database entities
├── repository/       # Spring Data JPA repositories
├── security/         # JWT filter and utilities
└── service/          # Business logic
```

---

## Getting started

You'll need Java 17+, Maven 3.8+, and MySQL 8.

**1. Create the database**
```sql
CREATE DATABASE ecommerce_db;
```

**2. Set up your properties**

Copy `application-local.properties` from the example file and fill in your values:
```properties
spring.datasource.username=your_db_username
spring.datasource.password=your_db_password
app.jwt.secret=<generate with: openssl rand -base64 64>
app.admin.password=YourAdminPassword!
```

To generate a secure JWT secret:
```bash
openssl rand -base64 64
```

**3. Run with the local profile**
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

The API will be at `http://localhost:8080`.

---

## Endpoints

All protected requests need a JWT in the `Authorization` header:
```
Authorization: Bearer <your_token>
```

### Auth
| Method | Endpoint | Access |
|--------|----------|--------|
| POST | `/api/auth/register` | Public |
| POST | `/api/auth/login` | Public |

### Categories
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | `/api/categories` | Public |
| GET | `/api/categories/{id}` | Public |
| POST | `/api/categories` | Admin |
| PUT | `/api/categories/{id}` | Admin |
| DELETE | `/api/categories/{id}` | Admin |

### Products
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | `/api/products` | Public |
| GET | `/api/products/{id}` | Public |
| GET | `/api/products/search?keyword=` | Public |
| GET | `/api/products/category/{id}` | Public |
| POST | `/api/products` | Admin |
| PUT | `/api/products/{id}` | Admin |
| DELETE | `/api/products/{id}` | Admin |

Product list endpoints support `page`, `size`, `sortBy` (id, name, price, createdAt), and `sortDir` (asc, desc) as query params.

### Cart
| Method | Endpoint | Access |
|--------|----------|--------|
| GET | `/api/cart` | Authenticated |
| POST | `/api/cart/items` | Authenticated |
| PUT | `/api/cart/items/{id}` | Authenticated |
| DELETE | `/api/cart/items/{id}` | Authenticated |

### Orders
| Method | Endpoint | Access |
|--------|----------|--------|
| POST | `/api/orders/checkout` | Authenticated |
| GET | `/api/orders` | Authenticated |
| GET | `/api/orders/{id}` | Authenticated |
| PATCH | `/api/orders/{id}/cancel` | Authenticated |

---

## Sample requests

**Register**
```http
POST /api/auth/register
Content-Type: application/json
```
```json
{
  "fullName": "Jane Doe",
  "email": "jane@example.com",
  "password": "securePass123",
  "phone": "+27821234567"
}
```

**Add item to cart**
```http
POST /api/cart/items
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "productId": 1,
  "quantity": 2
}
```

**Checkout**
```http
POST /api/orders/checkout
Authorization: Bearer <token>
Content-Type: application/json
```
```json
{
  "shippingAddress": "123 Main Street, Cape Town, ZA",
  "paymentMethod": "CREDIT_CARD"
}
```

Available payment methods: `CREDIT_CARD`, `DEBIT_CARD`, `PAYPAL`, `BANK_TRANSFER`

---

## Tech stack

| | |
|---|---|
| Spring Boot 3.2 | Core framework |
| Spring Security | Auth and role-based access |
| Spring Data JPA | Database layer |
| MySQL 8 | Relational database |
| JJWT 0.11 | JWT tokens |
| Lombok | Less boilerplate |
| Bean Validation | Request validation |

---

## Things to add later

- Swagger / OpenAPI docs
- Real payment gateway (Stripe or PayPal)
- Product image uploads (S3)
- Order confirmation emails
- Redis caching for the product catalogue
- Docker Compose setup
- Rate limiting