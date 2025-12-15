# API Testing Portfolio

Enterprise-grade API testing portfolio demonstrating multi-framework expertise with **Karate**, **REST Assured**, and **Pact contract testing**.

[![API Tests](https://github.com/YOUR_USERNAME/api-testing-portfolio/actions/workflows/tests.yml/badge.svg)](https://github.com/YOUR_USERNAME/api-testing-portfolio/actions/workflows/tests.yml)

## What This Portfolio Demonstrates

| Skill | Implementation |
|-------|---------------|
| **API Testing Frameworks** | Karate DSL, REST Assured with Allure |
| **Contract Testing** | Pact (Consumer-Driven Contracts) |
| **Test Design Patterns** | Data-driven, BDD-style, modular architecture |
| **CI/CD Integration** | GitHub Actions with parallel test execution |
| **Reporting** | Allure reports, Karate HTML reports |
| **Containerization** | Docker + Docker Compose |

## Project Structure

```
api-testing-portfolio/
├── api/                          # Demo REST API (Node.js/Express)
│   ├── src/index.js              # API implementation
│   ├── package.json
│   └── Dockerfile
│
├── tests/
│   ├── karate/                   # Karate BDD tests
│   │   ├── auth.feature          # Authentication tests
│   │   ├── users.feature         # Users CRUD tests
│   │   ├── products.feature      # Products API tests
│   │   ├── orders.feature        # Orders workflow tests
│   │   └── karate-config.js      # Environment configuration
│   │
│   ├── rest-assured/             # REST Assured + JUnit 5
│   │   └── src/test/java/
│   │       ├── config/           # Test configuration
│   │       └── tests/            # Test classes with Allure
│   │
│   └── pact/                     # Contract testing
│       ├── consumer/             # Consumer-side contracts
│       ├── provider/             # Provider verification
│       └── pacts/                # Generated pact files
│
├── docker-compose.yml
├── .github/workflows/tests.yml   # CI pipeline
└── README.md
```

## Quick Start

### Prerequisites

- Node.js 20+
- Java 17+
- Maven 3.9+
- Docker (optional)

### 1. Start the API

```bash
cd api
npm install
npm start
```

API will be available at `http://localhost:3000`

**Test credentials:**
- Admin: `admin@test.com` / `admin123`
- User: `user@test.com` / `user123`

### 2. Run Tests

#### Karate Tests
```bash
cd tests/karate
mvn test                          # Run all tests
mvn test -Dtest=ApiTestRunner#testSmoke   # Smoke tests only
mvn test -Dtest=ApiTestRunner#testAuth    # Auth tests only
```

#### REST Assured Tests
```bash
cd tests/rest-assured
mvn test                          # Run all tests
mvn allure:serve                  # View Allure report
```

#### Pact Contract Tests
```bash
# Generate consumer contracts
cd tests/pact/consumer
mvn test

# Verify provider against contracts (API must be running)
cd ../provider
mvn test
```

### 3. Docker

```bash
# Build and run API
docker-compose up --build

# Run tests against containerized API
cd tests/karate
mvn test -Dkarate.env=docker
```

## API Endpoints

| Method | Endpoint | Auth | Description |
|--------|----------|------|-------------|
| `POST` | `/api/auth/login` | - | User login |
| `POST` | `/api/auth/register` | - | User registration |
| `GET` | `/api/users` | Admin | List all users |
| `GET` | `/api/users/:id` | User/Admin | Get user profile |
| `PUT` | `/api/users/:id` | User/Admin | Update user |
| `DELETE` | `/api/users/:id` | Admin | Delete user |
| `GET` | `/api/products` | - | List products (with filters) |
| `GET` | `/api/products/:id` | - | Get product |
| `POST` | `/api/products` | Admin | Create product |
| `PUT` | `/api/products/:id` | Admin | Update product |
| `DELETE` | `/api/products/:id` | Admin | Delete product |
| `GET` | `/api/orders` | User/Admin | List orders |
| `GET` | `/api/orders/:id` | User/Admin | Get order |
| `POST` | `/api/orders` | User | Create order |
| `PATCH` | `/api/orders/:id/status` | Admin | Update order status |
| `DELETE` | `/api/orders/:id` | User/Admin | Cancel order |

## Test Coverage

### Functional Testing

- **Authentication**: Login, registration, token validation, error handling
- **Authorization**: Role-based access (admin vs user), resource ownership
- **CRUD Operations**: Create, read, update, delete for all entities
- **Business Logic**: Order calculations, stock management, status transitions
- **Edge Cases**: Invalid inputs, non-existent resources, constraint violations

### Contract Testing (Pact)

Consumer-driven contracts ensure API compatibility:

```
FrontendApp → ApiProvider
├── Auth contracts (login success/failure, registration)
├── Products contracts (list, get by ID, filters)
└── Orders contracts (create, status updates)
```

## Test Reports

### Karate Reports
Generated in `tests/karate/target/karate-reports/`

### Allure Reports
```bash
cd tests/rest-assured
mvn allure:serve
```

Features:
- Test execution timeline
- Step-by-step request/response details
- Failure screenshots and logs
- Historical trends

## CI/CD Pipeline

The GitHub Actions workflow runs:

1. **Karate Tests** - BDD-style API tests
2. **REST Assured Tests** - Java-based tests with Allure
3. **Pact Consumer Tests** - Generate contracts
4. **Pact Provider Tests** - Verify API against contracts
5. **Docker Build** - Validate containerization

All jobs run in parallel where possible for faster feedback.

## Key Testing Patterns Demonstrated

### 1. Data-Driven Testing (Karate)
```gherkin
Scenario Outline: Login with different user types
  Given path '/auth/login'
  And request { email: '<email>', password: '<password>' }
  When method POST
  Then status 200
  And match response.user.role == '<role>'

  Examples:
    | email           | password  | role  |
    | admin@test.com  | admin123  | admin |
    | user@test.com   | user123   | user  |
```

### 2. Fluent Assertions (REST Assured)
```java
given()
    .spec(requestSpec)
    .body(loginRequest)
.when()
    .post("/auth/login")
.then()
    .statusCode(200)
    .body("token", notNullValue())
    .body("user.role", equalTo("admin"));
```

### 3. Consumer-Driven Contracts (Pact)
```java
@Pact(consumer = "FrontendApp")
public V4Pact loginSuccessPact(PactDslWithProvider builder) {
    return builder
        .given("user exists with valid credentials")
        .uponReceiving("a login request")
        .path("/api/auth/login")
        .method("POST")
        .willRespondWith()
        .status(200)
        .body(expectedResponse)
        .toPact(V4Pact.class);
}
```

## Technologies

- **Karate** - BDD API testing with built-in assertions
- **REST Assured** - Java DSL for REST API testing
- **Pact** - Consumer-driven contract testing
- **JUnit 5** - Test framework
- **Allure** - Test reporting
- **Maven** - Build and dependency management
- **Docker** - Containerization
- **GitHub Actions** - CI/CD

## Author

**Ana Flavia Roca Rojas**
- LinkedIn: [ana-flavia-roca-rojas](https://linkedin.com/in/ana-flavia-roca-rojas/)

## License

MIT
