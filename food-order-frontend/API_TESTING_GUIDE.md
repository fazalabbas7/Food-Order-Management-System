# API Testing Guide — Food Order Management System

**Base URL:** `http://localhost:8080/api`

**Auth:** Most endpoints need `Authorization: Bearer <token>` header (get token from Login/Register)

**Response Format:**
```json
{
  "success": true/false,
  "message": "...",
  "data": { ... },
  "timestamp": "2024-01-01T00:00:00"
}
```

---

## 1. Authentication — `/api/auth`

### POST /api/auth/register
Create a new user account. No token needed.

```json
{
  "username": "john_doe",
  "password": "password123",
  "email": "john@example.com",
  "fullName": "John Doe",
  "phoneNumber": "+1234567890"
}
```

### POST /api/auth/login
Login and get JWT token. No token needed.

```json
{
  "username": "john_doe",
  "password": "password123"
}
```

**Response:** Returns token + user info. Use this token for all subsequent requests.

### POST /api/auth/forgot-password
Request password reset email. No token needed.

```json
{
  "email": "john@example.com"
}
```

### POST /api/auth/reset-password
Reset password with token from email. No token needed.

```json
{
  "token": "reset-token-from-email",
  "password": "newpassword123",
  "confirmPassword": "newpassword123"
}
```

---

## 2. Categories — `/api/categories`

### POST /api/categories (ADMIN only)
```json
{
  "name": "Appetizers",
  "description": "Starters and appetizers",
  "active": true
}
```

### GET /api/categories
Get all categories.

### GET /api/categories/active
Get only active categories.

### GET /api/categories/{id}
Get category by ID.

### PUT /api/categories/{id} (ADMIN only)
```json
{
  "name": "Appetizers Updated",
  "description": "Updated description",
  "active": true
}
```

### DELETE /api/categories/{id} (ADMIN only)

---

## 3. Menu Items — `/api/menu-items`

### POST /api/menu-items (ADMIN only)
```json
{
  "name": "Chicken Burger",
  "description": "Grilled chicken with lettuce and mayo",
  "price": 12.99,
  "available": true,
  "imageUrl": "https://example.com/burger.jpg",
  "preparationTime": 15,
  "categoryId": 1
}
```

### GET /api/menu-items
Get all menu items.

### GET /api/menu-items/available
Get only available items.

### GET /api/menu-items/{id}
Get by ID.

### GET /api/menu-items/category/{categoryId}
Get items by category.

### GET /api/menu-items/category/{categoryId}/available
Get available items by category.

### PUT /api/menu-items/{id} (ADMIN only)
```json
{
  "name": "Chicken Burger Deluxe",
  "description": "Updated description",
  "price": 14.99,
  "available": true,
  "imageUrl": "https://example.com/burger-new.jpg",
  "preparationTime": 20,
  "categoryId": 1
}
```

### PATCH /api/menu-items/{id}/availability (ADMIN only)
Toggle available on/off. No body needed.

### DELETE /api/menu-items/{id} (ADMIN only)

---

## 4. Customers — `/api/customers`

### POST /api/customers
```json
{
  "name": "John Doe",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "address": "123 Main St, City",
  "loyaltyPoints": 0
}
```

### GET /api/customers
Get all customers.

### GET /api/customers/{id}
Get by ID.

### GET /api/customers/email/{email}
Get by email.

### PUT /api/customers/{id}
```json
{
  "name": "John Updated",
  "email": "john@example.com",
  "phoneNumber": "+1234567890",
  "address": "456 New St, City",
  "loyaltyPoints": 50
}
```

### DELETE /api/customers/{id}

### POST /api/customers/{id}/loyalty-points?points=50
Add loyalty points (query param).

---

## 5. Orders — `/api/orders`

### POST /api/orders
```json
{
  "customerId": 1,
  "tableId": null,
  "orderType": "DELIVERY",
  "totalAmount": 25.98,
  "taxAmount": 2.60,
  "discountAmount": 0,
  "finalAmount": 28.58,
  "specialInstructions": "Extra ketchup please",
  "orderItems": [
    {
      "menuItemId": 1,
      "quantity": 2,
      "unitPrice": 12.99,
      "totalPrice": 25.98,
      "specialInstructions": ""
    }
  ]
}
```

**OrderType values:** `DINE_IN`, `TAKEOUT`, `DELIVERY`

### GET /api/orders/{id}
Get by ID.

### GET /api/orders/number/{orderNumber}
Get by order number (e.g., `ORD-1234567890`).

### GET /api/orders (ADMIN or STAFF)
Get all orders.

### GET /api/orders/customer/{customerId}
Get orders by customer.

### GET /api/orders/status/{status} (ADMIN or STAFF)
**Status values:** `PENDING`, `CONFIRMED`, `PREPARING`, `READY`, `SERVED`, `CANCELLED`, `COMPLETED`

### PUT /api/orders/{id}/status?status=CONFIRMED (ADMIN or STAFF)
Update order status via query param.

### POST /api/orders/{id}/items
Add item to existing order.

```json
{
  "menuItemId": 2,
  "quantity": 1,
  "unitPrice": 8.99,
  "totalPrice": 8.99,
  "specialInstructions": "No onions"
}
```

### DELETE /api/orders/{orderId}/items/{orderItemId}
Remove item from order.

### DELETE /api/orders/{id}

---

## 6. Reservations — `/api/reservations`

### POST /api/reservations
```json
{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2026-05-20T19:00:00",
  "numberOfGuests": 4,
  "specialRequests": "Window table please"
}
```

### GET /api/reservations
Get all reservations.

### GET /api/reservations/{id}
Get by ID.

### GET /api/reservations/customer/{customerId}
Get by customer.

### GET /api/reservations/table/{tableId}
Get by table.

### GET /api/reservations/customer/{customerId}/upcoming
Get upcoming reservations for customer.

### PUT /api/reservations/{id}
```json
{
  "customerId": 1,
  "tableId": 2,
  "reservationTime": "2026-05-20T20:00:00",
  "numberOfGuests": 6,
  "specialRequests": "Birthday celebration"
}
```

### POST /api/reservations/{id}/cancel
Cancel reservation. No body needed.

### DELETE /api/reservations/{id}

---

## 7. Tables — `/api/tables`

### POST /api/tables (ADMIN only)
```json
{
  "tableNumber": "A1",
  "capacity": 4,
  "available": true,
  "location": "Main Hall"
}
```

### GET /api/tables
Get all tables.

### GET /api/tables/available
Get available tables.

### GET /api/tables/{id}
Get by ID.

### GET /api/tables/number/{tableNumber}
Get by table number.

### GET /api/tables/capacity/{minCapacity}
Get tables with minimum capacity (e.g., `/capacity/4`).

### PUT /api/tables/{id} (ADMIN only)
```json
{
  "tableNumber": "A1",
  "capacity": 6,
  "available": true,
  "location": "VIP Section"
}
```

### PATCH /api/tables/{id}/availability (ADMIN only)
Toggle availability. No body needed.

### DELETE /api/tables/{id} (ADMIN only)

---

## 8. Payments — `/api/payments`

### POST /api/payments
```json
{
  "orderId": 1,
  "amount": 28.58,
  "paymentMethod": "CREDIT_CARD"
}
```

**PaymentMethod values:** `CASH`, `CREDIT_CARD`, `DEBIT_CARD`, `MOBILE_PAYMENT`, `ONLINE`

### GET /api/payments/{id}

### GET /api/payments/order/{orderId}

### POST /api/payments/{id}/process (ADMIN or STAFF)
Process payment. No body needed.

### POST /api/payments/{id}/refund (ADMIN only)
Refund payment. No body needed.

---

## Recommended Test Flow (Step by Step)

### Step 1: Register an admin user
```
POST /api/auth/register
{
  "username": "admin",
  "password": "admin123",
  "email": "admin@restaurant.com",
  "fullName": "Admin User",
  "phoneNumber": "+1234567890"
}
```
> Note: You may need to manually set role=ADMIN in the database, or use a pre-seeded admin account.

### Step 2: Login
```
POST /api/auth/login
{
  "username": "admin",
  "password": "admin123"
}
```
> Copy the `token` value. Add `Authorization: Bearer <token>` to all subsequent requests.

### Step 3: Create a Category
```
POST /api/categories
{ "name": "Burgers", "description": "All burgers", "active": true }
```

### Step 4: Create a Menu Item
```
POST /api/menu-items
{
  "name": "Classic Burger",
  "description": "Beef patty with cheese",
  "price": 10.99,
  "available": true,
  "preparationTime": 15,
  "categoryId": 1
}
```

### Step 5: Create a Customer
```
POST /api/customers
{
  "name": "John Customer",
  "email": "john@test.com",
  "phoneNumber": "+1234567890",
  "address": "123 Test St"
}
```

### Step 6: Create a Table
```
POST /api/tables
{ "tableNumber": "T1", "capacity": 4, "available": true, "location": "Hall" }
```

### Step 7: Create an Order
```
POST /api/orders
{
  "customerId": 1,
  "orderType": "DELIVERY",
  "totalAmount": 10.99,
  "taxAmount": 1.10,
  "finalAmount": 12.09,
  "orderItems": [
    { "menuItemId": 1, "quantity": 1, "unitPrice": 10.99, "totalPrice": 10.99 }
  ]
}
```

### Step 8: Create a Reservation
```
POST /api/reservations
{
  "customerId": 1,
  "tableId": 1,
  "reservationTime": "2026-06-01T19:00:00",
  "numberOfGuests": 2
}
```

### Step 9: Create a Payment
```
POST /api/payments
{ "orderId": 1, "amount": 12.09, "paymentMethod": "CREDIT_CARD" }
```

### Step 10: Process Payment
```
POST /api/payments/{id}/process
```
