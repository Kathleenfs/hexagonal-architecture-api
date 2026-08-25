# Application Flow

## 1. Overview

This document describes how requests flow through the application using the boundaries defined by Hexagonal Architecture.

The general interaction follows:

```text id="cy75g2"
Client
  │
  ▼
Input Adapter
  │
  ▼
Input Port
  │
  ▼
Use Case
  │
  ▼
Domain
  │
  ▼
Output Port
  │
  ▼
Output Adapter
  │
  ▼
External System
```

Responses travel back through the same architectural boundaries.

---

## 2. Create Order Flow

Creating an order starts through the REST API.

### Request

```http id="9wef24"
POST /orders
```

Example request:

```json id="hixw1r"
{
  "items": [
    {
      "productId": "d624a660-7817-4c31-97d2-e1295cc55883",
      "productName": "Mechanical Keyboard",
      "quantity": 2,
      "unitPrice": 250.00
    }
  ]
}
```

### Flow

```text id="cbynke"
Client
  │
  │ POST /orders
  ▼
OrderController
  │
  │ maps request
  ▼
CreateOrderCommand
  │
  ▼
CreateOrderUseCase
  │
  ▼
CreateOrderService
  │
  │ creates
  ▼
Order
  │
  │ validates business rules
  │ calculates total
  │ initializes status
  ▼
OrderRepositoryPort
  │
  ▼
OrderPersistenceAdapter
  │
  │ maps domain → entity
  ▼
OrderEntity
  │
  ▼
Spring Data JPA
  │
  ▼
PostgreSQL
```

After persistence, the saved order is returned through the application boundaries.

```text id="k59w7g"
PostgreSQL
    │
    ▼
Persistence Adapter
    │
    ▼
CreateOrderService
    │
    ▼
OrderController
    │
    ▼
HTTP Response
```

---

## 3. Retrieve Order Flow

Retrieving an order starts with:

```http id="r8nwvz"
GET /orders/{id}
```

### Flow

```text id="y2f7pg"
Client
  │
  ▼
OrderController
  │
  ▼
GetOrderUseCase
  │
  ▼
GetOrderService
  │
  ▼
OrderRepositoryPort
  │
  ▼
OrderPersistenceAdapter
  │
  ▼
Spring Data JPA
  │
  ▼
PostgreSQL
```

The persistence representation is converted back into a domain object:

```text id="hzx8vq"
PostgreSQL
    │
    ▼
OrderEntity
    │
    ▼
OrderPersistenceMapper
    │
    ▼
Order
    │
    ▼
GetOrderService
    │
    ▼
OrderController
    │
    ▼
OrderResponse
```

If the order does not exist, the application layer raises an application-specific error.

The REST adapter translates this error into the appropriate HTTP response.

---

## 4. List Orders Flow

Listing orders starts with:

```http id="24d3qp"
GET /orders
```

### Flow

```text id="0f8xve"
Client
  │
  ▼
OrderController
  │
  ▼
ListOrdersUseCase
  │
  ▼
ListOrdersService
  │
  ▼
OrderRepositoryPort
  │
  ▼
OrderPersistenceAdapter
  │
  ▼
PostgreSQL
```

The persistence adapter maps the retrieved persistence entities into domain objects before returning them to the application.

---

## 5. Add Order Item Flow

Adding an item to an existing order starts with:

```http id="fyg9jj"
POST /orders/{id}/items
```

Example request:

```json id="w93xxf"
{
  "productId": "df43b13a-14b4-477d-a61a-811961f291ef",
  "productName": "Wireless Mouse",
  "quantity": 1,
  "unitPrice": 120.00
}
```

### Flow

```text id="s7kkxz"
Client
  │
  ▼
OrderController
  │
  ▼
AddOrderItemUseCase
  │
  ▼
AddOrderItemService
  │
  ▼
OrderRepositoryPort
  │
  │ findById
  ▼
Order
  │
  │ addItem(...)
  │
  │ validate current status
  │
  │ validate item
  │
  │ recalculate total
  ▼
OrderRepositoryPort
  │
  │ save
  ▼
OrderPersistenceAdapter
  │
  ▼
PostgreSQL
```

The rule that determines whether an item can be added belongs to the domain.

The controller and persistence adapter must not decide whether the modification is valid.

---

## 6. Update Order Status Flow

Status transitions are requested through the application boundary.

Conceptually:

```http id="7ebl5m"
PATCH /orders/{id}/status
```

Example request:

```json id="prr1cv"
{
  "status": "CONFIRMED"
}
```

### Flow

```text id="pj2m0r"
Client
  │
  ▼
OrderController
  │
  ▼
UpdateOrderStatusUseCase
  │
  ▼
UpdateOrderStatusService
  │
  ▼
OrderRepositoryPort
  │
  ▼
Order
  │
  │ validates transition
  │
  ▼
OrderRepositoryPort
  │
  ▼
Persistence Adapter
  │
  ▼
PostgreSQL
```

For example:

```text id="b6dg8u"
CREATED → CONFIRMED
```

is valid.

However:

```text id="3x5h90"
CREATED → COMPLETED
```

is invalid and must be rejected by the domain.

---

## 7. Cancel Order Flow

Cancellation starts with:

```http id="zxrwbe"
POST /orders/{id}/cancel
```

### Flow

```text id="0hqqkx"
Client
  │
  ▼
OrderController
  │
  ▼
CancelOrderUseCase
  │
  ▼
CancelOrderService
  │
  ▼
OrderRepositoryPort
  │
  │ findById
  ▼
Order
  │
  │ cancel()
  │
  │ validates current state
  ▼
OrderRepositoryPort
  │
  │ save
  ▼
OrderPersistenceAdapter
  │
  ▼
PostgreSQL
```

The application service coordinates the operation.

The `Order` domain object decides whether cancellation is permitted.

---

## 8. Invalid Business Operation Flow

Consider an attempt to cancel a completed order.

```text id="e4a3zg"
Client
  │
  ▼
CancelOrderUseCase
  │
  ▼
Order.cancel()
  │
  ▼
Business Rule Violation
```

The domain rejects the operation.

The error travels outward:

```text id="l5ttnr"
Domain Exception
      │
      ▼
Application
      │
      ▼
REST Exception Handler
      │
      ▼
HTTP Response
```

The REST adapter determines the appropriate HTTP representation.

The domain does not know what an HTTP status code is.

---

## 9. Infrastructure Failure Flow

Infrastructure failures must also remain outside the domain.

For example:

```text id="uf5ntb"
PostgreSQL failure
      │
      ▼
Persistence Adapter
      │
      ▼
Infrastructure Exception
```

Database-specific exceptions must not become part of the domain model.

Infrastructure concerns are handled at the appropriate application or adapter boundary.

---

## 10. Validation Flow

Validation occurs at different architectural levels depending on its purpose.

### Transport Validation

The REST adapter validates request format.

Examples:

```text id="dxx0h7"
Missing required JSON field
Invalid UUID format
Malformed request
```

### Business Validation

The domain validates business rules.

Examples:

```text id="z5j1sl"
quantity > 0
unitPrice > 0
valid status transition
order can be cancelled
order can be modified
```

This distinction prevents business rules from becoming dependent on the REST interface.

---

## 11. Responsibility by Layer

| Component           | Responsibility               |
| ------------------- | ---------------------------- |
| Controller          | HTTP communication           |
| Request DTO         | HTTP input contract          |
| Input Port          | Application capability       |
| Use Case Service    | Operation orchestration      |
| Domain              | Business rules               |
| Output Port         | Required external capability |
| Persistence Adapter | Persistence implementation   |
| Persistence Entity  | Database representation      |
| JPA Repository      | Database access              |
| PostgreSQL          | Data storage                 |

---

## 12. Complete Architectural Flow

The complete application interaction can be represented as:

```text id="w03s7n"
                         EXTERNAL WORLD

                              Client
                                │
                                ▼
                       ┌────────────────┐
                       │ REST Controller│
                       │ Input Adapter  │
                       └───────┬────────┘
                               │
                               ▼
                       ┌────────────────┐
                       │   Input Port   │
                       └───────┬────────┘
                               │
                               ▼
                       ┌────────────────┐
                       │    Use Case    │
                       └───────┬────────┘
                               │
                               ▼
                       ┌────────────────┐
                       │     Domain     │
                       └───────┬────────┘
                               │
                               ▼
                       ┌────────────────┐
                       │  Output Port   │
                       └───────▲────────┘
                               │
                       ┌───────┴────────┐
                       │  Persistence   │
                       │    Adapter     │
                       └───────┬────────┘
                               │
                               ▼
                       ┌────────────────┐
                       │   PostgreSQL   │
                       └────────────────┘

                         EXTERNAL WORLD
```

---

## 13. Core Principle

Each layer has a specific responsibility.

The controller understands HTTP.

The persistence adapter understands persistence.

The domain understands business rules.

The application layer coordinates use cases.

> **Business rules should not need to understand the technologies used to expose or persist them.**
