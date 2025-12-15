package com.portfolio.config;

import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.filter.log.LogDetail;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.junit.jupiter.api.BeforeAll;

public class TestConfig {

    protected static final String BASE_URL = System.getProperty("baseUrl", "http://localhost:3000/api");
    protected static final String ADMIN_EMAIL = "admin@test.com";
    protected static final String ADMIN_PASSWORD = "admin123";
    protected static final String USER_EMAIL = "user@test.com";
    protected static final String USER_PASSWORD = "user123";

    protected static RequestSpecification requestSpec;

    @BeforeAll
    public static void setup() {
        RestAssured.baseURI = BASE_URL;

        requestSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .addFilter(new AllureRestAssured())
                .log(LogDetail.ALL)
                .build();
    }

    protected static String getAdminToken() {
        return RestAssured.given()
                .spec(requestSpec)
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", ADMIN_EMAIL, ADMIN_PASSWORD))
                .post("/auth/login")
                .jsonPath()
                .getString("token");
    }

    protected static String getUserToken() {
        return RestAssured.given()
                .spec(requestSpec)
                .body(String.format("{\"email\":\"%s\",\"password\":\"%s\"}", USER_EMAIL, USER_PASSWORD))
                .post("/auth/login")
                .jsonPath()
                .getString("token");
    }

    protected static RequestSpecification givenAuth(String token) {
        return RestAssured.given()
                .spec(requestSpec)
                .header("Authorization", "Bearer " + token);
    }
}
