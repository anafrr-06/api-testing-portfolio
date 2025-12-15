package com.portfolio.tests;

import com.portfolio.config.TestConfig;
import io.qameta.allure.*;
import org.junit.jupiter.api.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Epic("API Testing Portfolio")
@Feature("Orders Management")
@DisplayName("Orders API Tests")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OrdersTest extends TestConfig {

    private static String adminToken;
    private static String userToken;
    private static String userId;

    @BeforeAll
    static void init() {
        setup();
        adminToken = getAdminToken();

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
    @Story("Create Order")
    @Severity(SeverityLevel.BLOCKER)
    @Description("Verify user can create an order")
    @DisplayName("User should be able to create an order")
    void userCanCreateOrder() {
        givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "1", "quantity": 1 },
                        { "productId": "2", "quantity": 2 }
                    ]
                }
                """)
        .when()
            .post("/orders")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("userId", equalTo(userId))
            .body("items.size()", equalTo(2))
            .body("total", notNullValue())
            .body("status", equalTo("pending"))
            .body("createdAt", notNullValue())
            .body("items[0].productName", notNullValue())
            .body("items[0].unitPrice", notNullValue())
            .body("items[0].total", notNullValue());
    }

    @Test
    @Order(2)
    @Story("Create Order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify order total is calculated correctly")
    @DisplayName("Order total should be calculated correctly")
    void orderTotalIsCalculatedCorrectly() {
        // Mouse price is 29.99, quantity 3 = 89.97
        givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 3 }
                    ]
                }
                """)
        .when()
            .post("/orders")
        .then()
            .statusCode(201)
            .body("total", equalTo(89.97F))
            .body("items[0].unitPrice", equalTo(29.99F))
            .body("items[0].total", equalTo(89.97F));
    }

    @Test
    @Order(3)
    @Story("Create Order")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify order creation fails without items")
    @DisplayName("Create order without items should return 400")
    void createOrderWithoutItemsFails() {
        givenAuth(userToken)
            .body("""
                {
                    "items": []
                }
                """)
        .when()
            .post("/orders")
        .then()
            .statusCode(400)
            .body("error", equalTo("Bad Request"))
            .body("message", equalTo("Items array is required and cannot be empty"));
    }

    @Test
    @Order(4)
    @Story("Create Order")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify order creation fails with non-existent product")
    @DisplayName("Create order with non-existent product should return 400")
    void createOrderWithNonExistentProductFails() {
        givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "fake-product", "quantity": 1 }
                    ]
                }
                """)
        .when()
            .post("/orders")
        .then()
            .statusCode(400)
            .body("message", containsString("not found"));
    }

    @Test
    @Order(5)
    @Story("Create Order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify unauthenticated order creation fails")
    @DisplayName("Create order without authentication should return 401")
    void createOrderWithoutAuthFails() {
        given()
            .spec(requestSpec)
            .body("""
                {
                    "items": [
                        { "productId": "1", "quantity": 1 }
                    ]
                }
                """)
        .when()
            .post("/orders")
        .then()
            .statusCode(401)
            .body("error", equalTo("Unauthorized"));
    }

    @Test
    @Order(6)
    @Story("List Orders")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can view their own orders")
    @DisplayName("User should be able to view their own orders")
    void userCanViewOwnOrders() {
        givenAuth(userToken)
        .when()
            .get("/orders")
        .then()
            .statusCode(200)
            .body("data", notNullValue())
            .body("data.findAll { it.userId == '" + userId + "' }.size()", greaterThan(0));
    }

    @Test
    @Order(7)
    @Story("List Orders")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify admin can view all orders")
    @DisplayName("Admin should be able to view all orders")
    void adminCanViewAllOrders() {
        givenAuth(adminToken)
        .when()
            .get("/orders")
        .then()
            .statusCode(200)
            .body("data", notNullValue());
    }

    @Test
    @Order(8)
    @Story("Get Order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can view their own order by ID")
    @DisplayName("User should be able to view their own order by ID")
    void userCanViewOwnOrderById() {
        // Create an order first
        String orderId = givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 1 }
                    ]
                }
                """)
            .post("/orders")
            .then()
            .extract()
            .jsonPath()
            .getString("id");

        givenAuth(userToken)
        .when()
            .get("/orders/" + orderId)
        .then()
            .statusCode(200)
            .body("id", equalTo(orderId))
            .body("userId", equalTo(userId));
    }

    @Test
    @Order(9)
    @Story("Get Order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user cannot view another user's order")
    @DisplayName("User should not be able to view another user's order")
    void userCannotViewOtherUsersOrder() {
        // Create order as admin
        String adminOrderId = givenAuth(adminToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 1 }
                    ]
                }
                """)
            .post("/orders")
            .then()
            .extract()
            .jsonPath()
            .getString("id");

        // Try to access as regular user
        givenAuth(userToken)
        .when()
            .get("/orders/" + adminOrderId)
        .then()
            .statusCode(403)
            .body("error", equalTo("Forbidden"));
    }

    @Test
    @Order(10)
    @Story("Update Order Status")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify admin can update order status")
    @DisplayName("Admin should be able to update order status")
    void adminCanUpdateOrderStatus() {
        // Create an order
        String orderId = givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 1 }
                    ]
                }
                """)
            .post("/orders")
            .then()
            .extract()
            .jsonPath()
            .getString("id");

        givenAuth(adminToken)
            .body("""
                {
                    "status": "confirmed"
                }
                """)
        .when()
            .patch("/orders/" + orderId + "/status")
        .then()
            .statusCode(200)
            .body("status", equalTo("confirmed"))
            .body("updatedAt", notNullValue());
    }

    @Test
    @Order(11)
    @Story("Update Order Status")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify regular user cannot update order status")
    @DisplayName("Regular user should not be able to update order status")
    void regularUserCannotUpdateOrderStatus() {
        String orderId = givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 1 }
                    ]
                }
                """)
            .post("/orders")
            .then()
            .extract()
            .jsonPath()
            .getString("id");

        givenAuth(userToken)
            .body("""
                {
                    "status": "confirmed"
                }
                """)
        .when()
            .patch("/orders/" + orderId + "/status")
        .then()
            .statusCode(403)
            .body("error", equalTo("Forbidden"));
    }

    @Test
    @Order(12)
    @Story("Delete Order")
    @Severity(SeverityLevel.CRITICAL)
    @Description("Verify user can cancel their pending order")
    @DisplayName("User should be able to cancel their pending order")
    void userCanCancelPendingOrder() {
        // Create an order
        String orderId = givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 1 }
                    ]
                }
                """)
            .post("/orders")
            .then()
            .extract()
            .jsonPath()
            .getString("id");

        givenAuth(userToken)
        .when()
            .delete("/orders/" + orderId)
        .then()
            .statusCode(204);

        // Verify order is deleted
        givenAuth(userToken)
        .when()
            .get("/orders/" + orderId)
        .then()
            .statusCode(404);
    }

    @Test
    @Order(13)
    @Story("Delete Order")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify user cannot cancel non-pending order")
    @DisplayName("User should not be able to cancel non-pending order")
    void userCannotCancelNonPendingOrder() {
        // Create and confirm an order
        String orderId = givenAuth(userToken)
            .body("""
                {
                    "items": [
                        { "productId": "2", "quantity": 1 }
                    ]
                }
                """)
            .post("/orders")
            .then()
            .extract()
            .jsonPath()
            .getString("id");

        // Confirm the order as admin
        givenAuth(adminToken)
            .body("{\"status\":\"confirmed\"}")
            .patch("/orders/" + orderId + "/status");

        // Try to cancel as user
        givenAuth(userToken)
        .when()
            .delete("/orders/" + orderId)
        .then()
            .statusCode(400)
            .body("message", equalTo("Only pending orders can be cancelled"));
    }

    @Test
    @Order(14)
    @Story("Filter Orders")
    @Severity(SeverityLevel.NORMAL)
    @Description("Verify orders can be filtered by status")
    @DisplayName("Orders should be filterable by status")
    void ordersCanBeFilteredByStatus() {
        givenAuth(adminToken)
            .queryParam("status", "pending")
        .when()
            .get("/orders")
        .then()
            .statusCode(200)
            .body("data.findAll { it.status != 'pending' }.size()", equalTo(0));
    }
}
