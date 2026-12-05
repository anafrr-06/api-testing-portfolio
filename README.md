# API Testing Portfolio

API test suites for a small demo REST API (Node.js/Express: auth, users, products, orders), written with **Karate**, **REST Assured** and **Pact** to show the same domain covered from three angles: BDD scenarios, Java tests and consumer-driven contracts.

| Suite | Tests |
|-------|-------|
| Karate (`tests/karate/*.feature`) | 49 scenarios (auth 9, users 11, products 14, orders 15) |
| REST Assured (`tests/rest-assured`) | 35 JUnit 5 tests (auth 8, users 12, orders 15) |
| Pact consumer (`tests/pact/consumer`) | 7 interactions (auth 3, products 4) |
| Pact provider (`tests/pact/provider`) | Replays the 7 interactions against the running API |

## What This Portfolio Demonstrates

| Skill | Implementation |
|-------|---------------|
| **API Testing Frameworks** | Karate DSL, REST Assured with Allure |
| **Contract Testing** | Pact (Consumer-Driven Contracts) |
| **Test Design Patterns** | Data-driven, BDD-style, modular architecture |
| **CI/CD** | GitHub Actions workflow with one job per suite (example config) |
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
├── Auth contracts (login success, login failure, registration)
└── Products contracts (list, get by ID, not found, filter by category)
```

## Test Reports

### Karate Reports
Generated in `tests/karate/target/karate-reports/`

### Allure Reports
```bash
cd tests/rest-assured
mvn allure:serve
```

Each test attaches its HTTP request and response; results are grouped by epic / feature / story with severity labels.

## CI/CD Pipeline

`.github/workflows/tests.yml` defines one job per suite (example configuration):

1. **Karate Tests** - BDD-style API tests
2. **REST Assured Tests** - Java-based tests with Allure
3. **Pact Consumer Tests** - Generate contracts
4. **Pact Provider Tests** - Verify API against contracts
5. **Docker Build** - Validate containerization

## Key Testing Patterns Demonstrated

### 1. BDD Scenarios with Schema Matching (Karate)
```gherkin
@smoke @auth
Scenario: Successful login with admin credentials
  Given path '/auth/login'
  And request { email: '#(adminEmail)', password: '#(adminPassword)' }
  When method POST
  Then status 200
  And match response.token == '#string'
  And match response.user.role == 'admin'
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

## License

MIT, see [LICENSE](LICENSE).

---

**Ana Flavia Roca Rojas** — SDET · AI & Data Quality
[github.com/anafrr-06](https://github.com/anafrr-06)
