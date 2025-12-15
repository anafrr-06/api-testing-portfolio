package com.portfolio.tests;

import com.portfolio.config.TestConfig;
import io.qameta.allure.*;
import io.restassured.RestAssured;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Epic("API Testing Portfolio")
@Feature("Authentication")
@DisplayName("Authentication API Tests")
class AuthTest extends TestConfig {

    @BeforeAll
    static void init() {
        setup();
    }

    @Test
    @Story("Health Check")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify health endpoint returns OK status")
    @DisplayName("Health check should return OK")
    void healthCheckShouldReturnOk() {
        given()
            .spec(requestSpec)
        .when()
            .get("/health")
        .then()
            .statusCode(200)
            .body("status", equalTo("ok"))
            .body("timestamp", notNullValue());
    }

    @Test
    @Story("Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify admin can login with valid credentials")
    @DisplayName("Admin login with valid credentials should succeed")
    void adminLoginShouldSucceed() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(ADMIN_EMAIL, ADMIN_PASSWORD))
        .when()
            .post("/auth/login")
        .then()
            .statusCode(200)
            .body("token", notNullValue())
            .body("user.email", equalTo(ADMIN_EMAIL))
            .body("user.role", equalTo("admin"))
            .body("user.password", nullValue());
    }

    @Test
    @Story("Login")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify user can login with valid credentials")
    @DisplayName("User login with valid credentials should succeed")
    void userLoginShouldSucceed() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "email": "%s",
                    "password": "%s"
                }
                """.formatted(USER_EMAIL, USER_PASSWORD))
        .when()
            .post("/auth/login")
        .then()
            .statusCode(200)
            .body("token", notNullValue())
            .body("user.email", equalTo(USER_EMAIL))
            .body("user.role", equalTo("user"));
    }

    @Test
    @Story("Login")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify login fails with invalid credentials")
    @DisplayName("Login with invalid credentials should return 401")
    void loginWithInvalidCredentialsShouldFail() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "email": "invalid@test.com",
                    "password": "wrongpassword"
                }
                """)
        .when()
            .post("/auth/login")
        .then()
            .statusCode(401)
            .body("error", equalTo("Unauthorized"))
            .body("message", equalTo("Invalid credentials"));
    }

    @Test
    @Story("Login")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify login fails without email")
    @DisplayName("Login without email should return 400")
    void loginWithoutEmailShouldFail() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "password": "somepassword"
                }
                """)
        .when()
            .post("/auth/login")
        .then()
            .statusCode(400)
            .body("error", equalTo("Bad Request"));
    }

    @Test
    @Story("Registration")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify new user registration works")
    @DisplayName("User registration should succeed")
    void userRegistrationShouldSucceed() {
        String uniqueEmail = "test_" + System.currentTimeMillis() + "@test.com";

        given()
            .spec(requestSpec)
            .body("""
                {
                    "email": "%s",
                    "password": "password123",
                    "name": "Test User"
                }
                """.formatted(uniqueEmail))
        .when()
            .post("/auth/register")
        .then()
            .statusCode(201)
            .body("token", notNullValue())
            .body("user.email", equalTo(uniqueEmail))
            .body("user.name", equalTo("Test User"))
            .body("user.role", equalTo("user"));
    }

    @Test
    @Story("Registration")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify registration fails with existing email")
    @DisplayName("Registration with existing email should return 409")
    void registrationWithExistingEmailShouldFail() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "email": "%s",
                    "password": "password123",
                    "name": "Duplicate User"
                }
                """.formatted(ADMIN_EMAIL))
        .when()
            .post("/auth/register")
        .then()
            .statusCode(409)
            .body("error", equalTo("Conflict"))
            .body("message", equalTo("Email already exists"));
    }

    @Test
    @Story("Registration")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify registration fails without required fields")
    @DisplayName("Registration without required fields should return 400")
    void registrationWithoutRequiredFieldsShouldFail() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "email": "incomplete@test.com"
                }
                """)
        .when()
            .post("/auth/register")
        .then()
            .statusCode(400)
            .body("error", equalTo("Bad Request"));
    }
}
