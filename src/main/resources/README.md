# Order Booking & Portfolio API

Spring Boot backend application for managing stock trading orders and trader portfolios.

Features:
- Place BUY/SELL orders
- Fill and cancel orders
- Portfolio management
- Sector overlap analysis
- Concurrency-safe portfolio updates

## Tech Stack

- Java 17
- Spring Boot 3.5
- Spring Data JPA
- H2 Database
- Maven
- JUnit 5

## Design Decisions

- Used layered architecture (Controller → Service → Repository)
- Used DTOs for request/response separation
- Implemented optimistic locking using @Version
- Used pessimistic locking for critical portfolio updates

## Concurrency Handling

Portfolio updates use pessimistic locking to prevent concurrent SELL operations from causing inconsistent share quantities.

Optimistic locking via @Version was also added for additional safety.

## Trade-offs

- Used H2 database for faster setup and easier evaluation
- Simplified entity relationships to reduce unnecessary complexity for assignment scope
- Returned entities directly from APIs to keep implementation lightweight

## Future Improvements

- Authentication & authorization
- Pagination & filtering
- Swagger/OpenAPI documentation
- Docker support
- Integration tests
- Event-driven order processing

## Run Application

```powershell
.\mvnw.cmd clean install
.\mvnw.cmd spring-boot:run
```
Application:
http://localhost:8080

H2 Console:
http://localhost:8080/h2-console

## API Endpoints

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/orders` | Place order |
| PUT | `/api/orders/{id}/fill` | Fill order |
| PUT | `/api/orders/{id}/cancel` | Cancel order |
| GET | `/api/portfolio/{traderId}` | Get portfolio |
| POST | `/api/portfolio` | Add holdings |
| GET | `/api/portfolio/{traderId}/overlap` | Analyze overlap |


## Validation Rules

- Trader cannot have more than 3 pending orders
- SELL orders require sufficient holdings
- Only PENDING orders can be FILLED or CANCELLED
- Portfolio holdings are grouped by sector

## Sample Request

### Place Order

```json
{
  "traderId": "T001",
  "stock": "AAPL",
  "sector": "TECH",
  "quantity": 50,
  "side": "SELL"
}
```

## Assumptions

- Trader is auto-created if not already present
- H2 in-memory database resets on application restart
