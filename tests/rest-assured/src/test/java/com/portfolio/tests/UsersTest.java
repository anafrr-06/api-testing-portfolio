package com.portfolio.tests;

import com.portfolio.config.TestConfig;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Epic("API Testing Portfolio")
@Feature("Users Management")
@DisplayName("Users API Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class UsersTest extends TestConfig {

    private static String adminToken;
    private static String userToken;
    private static String userId;

    @BeforeAll
    static void init() {
        setup();
        adminToken = getAdminToken();

        // Get user token and ID
        var response = given()
            .spec(requestSpec)
            .body(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", USER_EMAIL, USER_PASSWORD))
            .post("/auth/login")
            .then()
            .extract()
            .response();

        userToken = response.jsonPath().getString("token");
        userId = response.jsonPath().getString("user.id");
    }

    @Test
    @Order(1)
    @Story("List Users")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify admin can list all users")
    @DisplayName("Admin should be able to list all users")
    void adminCanListAllUsers() {
        givenAuth(adminToken)
        .when()
            .get("/users")
        .then()
            .statusCode(200)
            .body("data", notNullValue())
            .body("data.size()", greaterThan(0))
            .body("total", greaterThan(0))
            .body("data[0].id", notNullValue())
            .body("data[0].email", notNullValue())
            .body("data[0].password", nullValue());
    }

    @Test
    @Order(2)
    @Story("List Users")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify regular user cannot list all users")
    @DisplayName("Regular user should not be able to list all users")
    void regularUserCannotListAllUsers() {
        givenAuth(userToken)
        .when()
            .get("/users")
        .then()
            .statusCode(403)
            .body("error", equalTo("Forbidden"))
            .body("message", equalTo("Admin access required"));
    }

    @Test
    @Order(3)
    @Story("List Users")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify unauthenticated request is rejected")
    @DisplayName("Unauthenticated request to list users should return 401")
    void unauthenticatedCannotListUsers() {
        given()
            .spec(requestSpec)
        .when()
            .get("/users")
        .then()
            .statusCode(401)
            .body("error", equalTo("Unauthorized"));
    }

    @Test
    @Order(4)
    @Story("Get User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can view their own profile")
    @DisplayName("User should be able to view their own profile")
    void userCanViewOwnProfile() {
        givenAuth(userToken)
        .when()
            .get("/users/" + userId)
        .then()
            .statusCode(200)
            .body("id", equalTo(userId))
            .body("email", equalTo(USER_EMAIL))
            .body("password", nullValue());
    }

    @Test
    @Order(5)
    @Story("Get User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify admin can view any user profile")
    @DisplayName("Admin should be able to view any user profile")
    void adminCanViewAnyProfile() {
        givenAuth(adminToken)
        .when()
            .get("/users/" + userId)
        .then()
            .statusCode(200)
            .body("id", equalTo(userId));
    }

    @Test
    @Order(6)
    @Story("Get User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify user cannot view another user's profile")
    @DisplayName("User should not be able to view another user's profile")
    void userCannotViewOtherProfile() {
        // Get admin ID first
        String adminId = givenAuth(adminToken)
            .get("/users")
            .then()
            .extract()
            .jsonPath()
            .getString("data.find { it.role == 'admin' }.id");

        givenAuth(userToken)
        .when()
            .get("/users/" + adminId)
        .then()
            .statusCode(403)
            .body("error", equalTo("Forbidden"));
    }

    @Test
    @Order(7)
    @Story("Get User")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify 404 for non-existent user")
    @DisplayName("Get non-existent user should return 404")
    void getNonExistentUserReturns404() {
        givenAuth(adminToken)
        .when()
            .get("/users/non-existent-id")
        .then()
            .statusCode(404)
            .body("error", equalTo("Not Found"));
    }

    @Test
    @Order(8)
    @Story("Update User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can update their own profile")
    @DisplayName("User should be able to update their own profile")
    void userCanUpdateOwnProfile() {
        String newName = "Updated Name " + System.currentTimeMillis();

        givenAuth(userToken)
            .body(String.format("{\"name\":\"%s\"}", newName))
        .when()
            .put("/users/" + userId)
        .then()
            .statusCode(200)
            .body("name", equalTo(newName));
    }

    @Test
    @Order(9)
    @Story("Update User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user cannot update another user's profile")
    @DisplayName("User should not be able to update another user's profile")
    void userCannotUpdateOtherProfile() {
        String adminId = givenAuth(adminToken)
            .get("/users")
            .then()
            .extract()
            .jsonPath()
            .getString("data.find { it.role == 'admin' }.id");

        givenAuth(userToken)
            .body("{\"name\":\"Hacked Name\"}")
        .when()
            .put("/users/" + adminId)
        .then()
            .statusCode(403)
            .body("error", equalTo("Forbidden"));
    }

    @Test
    @Order(10)
    @Story("Delete User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify admin can delete a user")
    @DisplayName("Admin should be able to delete a user")
    void adminCanDeleteUser() {
        // Create a user to delete
        String uniqueEmail = "delete_" + System.currentTimeMillis() + "@test.com";
        String newUserId = given()
            .spec(requestSpec)
            .body(String.format("{\"email\":\"%s\",\"password\":\"password123\",\"name\":\"To Delete\"}", uniqueEmail))
            .post("/auth/register")
            .then()
            .extract()
            .jsonPath()
            .getString("user.id");

        // Delete the user
        givenAuth(adminToken)
        .when()
            .delete("/users/" + newUserId)
        .then()
            .statusCode(204);

        // Verify user is deleted
        givenAuth(adminToken)
        .when()
            .get("/users/" + newUserId)
        .then()
            .statusCode(404);
    }

    @Test
    @Order(11)
    @Story("Delete User")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify regular user cannot delete users")
    @DisplayName("Regular user should not be able to delete users")
    void regularUserCannotDeleteUsers() {
        // Create a user
        String uniqueEmail = "nodelete_" + System.currentTimeMillis() + "@test.com";
        String newUserId = given()
            .spec(requestSpec)
            .body(String.format("{\"email\":\"%s\",\"password\":\"password123\",\"name\":\"Cannot Delete\"}", uniqueEmail))
            .post("/auth/register")
            .then()
            .extract()
            .jsonPath()
            .getString("user.id");

        givenAuth(userToken)
        .when()
            .delete("/users/" + newUserId)
        .then()
            .statusCode(403)
            .body("error", equalTo("Forbidden"));
    }
}
