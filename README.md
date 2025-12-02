# Card Service

Card management microservice for the CardDemo application. Migrated from mainframe CARDDAT VSAM file (CVACT02Y copybook) and CARDXREF (CVACT03Y copybook).

## Overview

The Card Service provides comprehensive card management features including:

- **Card Issuance**: Issue new cards with Luhn algorithm validation
- **Card Activation**: Activate newly issued cards
- **Card Status Management**: Manage card status (Active, Inactive, Blocked, Expired)
- **Card-Account Relationship**: Link cards to accounts and customers
- **Luhn Validation**: Validate card numbers using industry-standard Luhn algorithm
- **Card Filtering**: Filter by account, customer, status, type, and dates
- **Card Analysis**: Find expired, expiring soon, and blocked cards

## Technology Stack

- **Java**: 17 LTS
- **Spring Boot**: 3.2.0
- **Spring Data JPA**: Database access
- **PostgreSQL**: 15
- **Flyway**: Database migrations
- **Maven**: Build tool
- **Docker**: Containerization
- **Kubernetes**: Orchestration

## Architecture

### CARDDAT Field Mapping

| COBOL Field (CVACT02Y) | PostgreSQL Column | Type | Notes |
|------------------------|-------------------|------|-------|
| CARD-NUM | card_number | VARCHAR(16) | Primary key, validated with Luhn |
| CARD-ACCT-ID | account_id | BIGINT | Foreign key to accounts |
| CARD-CVV-CD | cvv_code | VARCHAR(3) | 3-digit CVV code |
| CARD-EMBOSSED-NAME | embossed_name | VARCHAR(50) | Name on card (uppercase) |
| CARD-EXPIRATION-DATE | expiration_date | DATE | YYYY-MM-DD format |
| CARD-ACTIVE-STATUS | active_status | CHAR(1) | Y=Active, N=Inactive, B=Blocked, E=Expired |

### CARDXREF Field Mapping

| COBOL Field (CVACT03Y) | PostgreSQL Column | Type | Notes |
|------------------------|-------------------|------|-------|
| XREF-ACCT-ID | account_id | BIGINT | Links to account |
| XREF-CARD-NUM | card_number | VARCHAR(16) | Links to card |
| XREF-CUST-ID | customer_id | BIGINT | Links to customer |

### Enhanced Fields

Additional fields for modern microservices:
- `card_type`: Card type (CREDIT, DEBIT, etc.)
- `issue_date`: Card issue date
- `created_at`: Record creation timestamp
- `updated_at`: Last update timestamp
- `version`: Optimistic locking version

## API Endpoints

Base URL: `http://localhost:8085/api`

### Card Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/cards` | Issue new card |
| GET | `/cards/{cardNumber}` | Get card by number |
| GET | `/cards` | Get all cards |
| PUT | `/cards/{cardNumber}` | Update card |
| DELETE | `/cards/{cardNumber}` | Delete card |

### Card Status Management

| Method | Endpoint | Description |
|--------|----------|-------------|
| PUT | `/cards/{cardNumber}/status` | Update card status |
| POST | `/cards/{cardNumber}/activate` | Activate card |
| POST | `/cards/{cardNumber}/block` | Block card |
| POST | `/cards/{cardNumber}/expire` | Mark card as expired |

### Card Filtering

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/cards/account/{accountId}` | Get cards by account ID |
| GET | `/cards/customer/{customerId}` | Get cards by customer ID |
| GET | `/cards/status/{status}` | Get cards by status (Y, N, B, E) |
| GET | `/cards/active` | Get all active cards |
| GET | `/cards/blocked` | Get all blocked cards |
| GET | `/cards/expired` | Get all expired cards |
| GET | `/cards/expiring-soon?days={days}` | Get cards expiring within days |
| GET | `/cards/type/{cardType}` | Get cards by type |
| GET | `/cards/issued-between?startDate={start}&endDate={end}` | Get cards issued between dates |

### Card Validation

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/cards/{cardNumber}/validate` | Validate card number (Luhn algorithm) |

### API Documentation

Swagger UI: `http://localhost:8085/api/swagger-ui.html`

## Getting Started

### Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 15+
- Docker (optional)
- Kubernetes (optional)

### Local Development Setup

1. **Clone the repository**
```bash
cd /home/ubuntu/carddemo-microservices/card-service
```

2. **Start PostgreSQL**
```bash
docker-compose up -d postgres
```

3. **Build the application**
```bash
mvn clean install
```

4. **Run the application**
```bash
mvn spring-boot:run
```

The service will start on `http://localhost:8085/api`

### Using Docker Compose

```bash
docker-compose up -d
```

This will start both PostgreSQL and the Card Service.

### Using Kubernetes

```bash
kubectl apply -f k8s-deployment.yml
```

## Configuration

### Application Properties

Key configuration properties in `application.yml`:

```yaml
server:
  port: 8085

spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/card_db
    username: carddemo
    password: carddemo123

flyway:
  enabled: true
  baseline-on-migrate: true
```

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| SPRING_PROFILE | Active profile | dev |
| DB_HOST | Database host | localhost |
| DB_PORT | Database port | 5432 |
| DB_NAME | Database name | card_db |
| DB_USER | Database user | carddemo |
| DB_PASSWORD | Database password | carddemo123 |
| SERVER_PORT | Service port | 8085 |

## Database

### Schema

The service uses Flyway for database migrations. Schema is automatically created on startup.

### Sample Data

Sample cards are created by migration `V2__insert_sample_data.sql`:

| Card Number | Account ID | Customer ID | Status | Type | Expiration |
|-------------|------------|-------------|--------|------|------------|
| 4000123456789010 | 10000000001 | 1000000001 | Y | CREDIT | 2025-12-31 |
| 4000123456789028 | 10000000001 | 1000000001 | Y | CREDIT | 2026-06-30 |
| 4000123456789036 | 10000000002 | 1000000001 | Y | CREDIT | 2027-03-31 |
| 4000123456789044 | 10000000003 | 1000000002 | Y | CREDIT | 2026-09-30 |
| 4000123456789051 | 10000000004 | 1000000002 | Y | CREDIT | 2025-11-30 |
| 4000123456789069 | 10000000005 | 1000000003 | B | CREDIT | 2026-05-31 |
| 4000123456789077 | 10000000006 | 1000000004 | N | CREDIT | 2024-02-28 |
| 4000123456789085 | 10000000007 | 1000000005 | E | CREDIT | 2023-09-30 |
| 4000123456789093 | 10000000008 | 1000000006 | Y | CREDIT | 2027-05-31 |
| 4000123456789101 | 10000000009 | 1000000007 | Y | CREDIT | 2028-01-31 |

All card numbers are valid according to the Luhn algorithm.

## Testing

### Run Unit Tests

```bash
mvn test
```

### Run Integration Tests

```bash
mvn verify
```

### Test Coverage

```bash
mvn jacoco:report
```

Report available at: `target/site/jacoco/index.html`

## API Usage Examples

### Issue New Card

```bash
curl -X POST http://localhost:8085/api/cards \
  -H "Content-Type: application/json" \
  -d '{
    "cardNumber": "4000123456789127",
    "accountId": 10000000011,
    "customerId": 1000000009,
    "cvvCode": "123",
    "embossedName": "JOHN DOE",
    "expirationDate": "2029-12-31",
    "activeStatus": "Y",
    "cardType": "CREDIT",
    "issueDate": "2024-01-01"
  }'
```

### Get Card by Number

```bash
curl http://localhost:8085/api/cards/4000123456789010
```

### Get Cards by Account ID

```bash
curl http://localhost:8085/api/cards/account/10000000001
```

### Get Active Cards

```bash
curl http://localhost:8085/api/cards/active
```

### Update Card Status

```bash
curl -X PUT http://localhost:8085/api/cards/4000123456789010/status \
  -H "Content-Type: application/json" \
  -d '{
    "activeStatus": "B",
    "reason": "Lost card"
  }'
```

### Validate Card Number (Luhn Algorithm)

```bash
curl -X POST http://localhost:8085/api/cards/4000123456789010/validate
```

### Activate Card

```bash
curl -X POST http://localhost:8085/api/cards/4000123456789010/activate
```

### Block Card

```bash
curl -X POST http://localhost:8085/api/cards/4000123456789010/block?reason=Stolen
```

### Get Cards Expiring Soon

```bash
curl http://localhost:8085/api/cards/expiring-soon?days=30
```

### Update Card

```bash
curl -X PUT http://localhost:8085/api/cards/4000123456789010 \
  -H "Content-Type: application/json" \
  -d '{
    "embossedName": "JOHN M DOE JR",
    "expirationDate": "2026-12-31"
  }'
```

### Delete Card

```bash
curl -X DELETE http://localhost:8085/api/cards/4000123456789010
```

## Business Rules

### Card Data Rules

1. **Card Number**: Must be unique, 16 digits, pass Luhn algorithm validation
2. **CVV Code**: Must be exactly 3 digits
3. **Expiration Date**: Must be in the future for new cards
4. **Active Status**: Y (Active), N (Inactive), B (Blocked), or E (Expired)
5. **Card-Account Relationship**: Each card must belong to exactly one account
6. **Card-Customer Relationship**: Each card must belong to exactly one customer

### Luhn Algorithm

The Luhn algorithm (modulus 10 algorithm) is used to validate card numbers:

1. Starting from the rightmost digit, double every second digit
2. If doubling results in a two-digit number, add the digits together
3. Sum all the digits
4. If the total modulo 10 equals 0, the number is valid

Example validation for `4000123456789010`:
- Valid card number according to Luhn algorithm

### Card Status Transitions

- **Y (Active)**: Card is active and can be used for transactions
- **N (Inactive)**: Card is inactive but can be activated
- **B (Blocked)**: Card is blocked due to security concerns
- **E (Expired)**: Card has expired and cannot be used

Valid transitions:
- N → Y (Activation)
- Y → B (Block due to security)
- Y → E (Expiration)
- B → Y (Unblock after verification)

## CORS Configuration

CORS is configured to allow requests from:
- `http://localhost:3000` (React development)
- `http://localhost:5173` (Vite development)

## Monitoring

### Health Check

```bash
curl http://localhost:8085/api/actuator/health
```

### Metrics

```bash
curl http://localhost:8085/api/actuator/metrics
```

### Prometheus

```bash
curl http://localhost:8085/api/actuator/prometheus
```

## Troubleshooting

### Database Connection Issues

1. Verify PostgreSQL is running:
```bash
docker-compose ps postgres
```

2. Check database logs:
```bash
docker-compose logs postgres
```

3. Test connection:
```bash
psql -h localhost -p 5435 -U carddemo -d card_db
```

### Application Logs

View application logs:
```bash
docker-compose logs card-service
```

### Common Issues

**Issue**: "Card already exists"
- **Solution**: Card number must be unique

**Issue**: "Invalid card number: does not pass Luhn algorithm validation"
- **Solution**: Use a valid card number that passes Luhn check

**Issue**: "Cannot activate expired card"
- **Solution**: Card expiration date must be in the future

**Issue**: "CVV code must be exactly 3 digits"
- **Solution**: Provide a valid 3-digit CVV code

## Luhn Algorithm Implementation

The service includes a complete Luhn validator with the following features:

- **Validation**: Validate any card number (13-19 digits)
- **Generation**: Generate valid card numbers with custom prefixes
- **Check Digit Calculation**: Calculate check digits for partial card numbers

Example usage in code:
```java
@Autowired
private LuhnValidator luhnValidator;

// Validate card number
boolean isValid = luhnValidator.validateCardNumber("4000123456789010");

// Generate valid card number
String cardNumber = luhnValidator.generateValidCardNumber("4000", 16);
```

## Migration from Mainframe

This service replaces the mainframe CARDDAT and CARDXREF VSAM files with the following enhancements:

1. **Luhn Validation**: Industry-standard card number validation
2. **Customer Linking**: Direct foreign key to customer records
3. **Enhanced Status Management**: Four status types (Y, N, B, E)
4. **Card Type Support**: Support for different card types (CREDIT, DEBIT)
5. **Audit Trail**: Complete audit trail with timestamps
6. **Optimistic Locking**: Concurrent update protection
7. **RESTful API**: Modern REST API with OpenAPI documentation
8. **Business Logic**: Enforced constraints and validation
9. **Monitoring**: Health checks and metrics integration

## Source Program Alignment

The service implements logic aligned to mainframe source programs:

- **COCRDLIC (Card List Logic)**: Implemented in `getCardsByAccountId()`, `getCardsByCustomerId()`, and filtering endpoints
- **COCRDSLC (Card View Logic)**: Implemented in `getCardByNumber()` with complete card details
- **COCRDUPC (Card Update Logic)**: Implemented in `updateCard()`, `updateCardStatus()`, and status management endpoints

## Contributing

1. Follow existing code style and conventions
2. Write unit tests for new features
3. Update API documentation
4. Test locally before committing

## License

Copyright © 2024 CardDemo Team

## Contact

For questions or support, contact: support@carddemo.com
