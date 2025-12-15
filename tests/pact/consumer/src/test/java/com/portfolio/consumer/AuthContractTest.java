package com.portfolio.consumer;

import au.com.dius.pact.consumer.MockServer;
import au.com.dius.pact.consumer.dsl.PactDslJsonBody;
import au.com.dius.pact.consumer.dsl.PactDslWithProvider;
import au.com.dius.pact.consumer.junit5.PactConsumerTestExt;
import au.com.dius.pact.consumer.junit5.PactTestFor;
import au.com.dius.pact.core.model.V4Pact;
import au.com.dius.pact.core.model.annotations.Pact;
import okhttp3.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(PactConsumerTestExt.class)
@PactTestFor(providerName = "ApiProvider")
class AuthContractTest {

    private final OkHttpClient client = new OkHttpClient();
    private static final MediaType JSON = MediaType.get("application/json");

    @Pact(consumer = "FrontendApp")
    public V4Pact loginSuccessPact(PactDslWithProvider builder) {
        return builder
            .given("user exists with valid credentials")
            .uponReceiving("a login request with valid credentials")
                .path("/api/auth/login")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("email", "user@test.com")
                    .stringType("password", "user123"))
            .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("token")
                    .object("user")
                        .stringType("id")
                        .stringValue("email", "user@test.com")
                        .stringType("name")
                        .stringValue("role", "user")
                    .closeObject())
            .toPact(V4Pact.class);
    }

    @Pact(consumer = "FrontendApp")
    public V4Pact loginFailurePact(PactDslWithProvider builder) {
        return builder
            .given("user does not exist")
            .uponReceiving("a login request with invalid credentials")
                .path("/api/auth/login")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("email", "invalid@test.com")
                    .stringType("password", "wrongpassword"))
            .willRespondWith()
                .status(401)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringValue("error", "Unauthorized")
                    .stringValue("message", "Invalid credentials"))
            .toPact(V4Pact.class);
    }

    @Pact(consumer = "FrontendApp")
    public V4Pact registerSuccessPact(PactDslWithProvider builder) {
        return builder
            .given("email is not taken")
            .uponReceiving("a registration request with valid data")
                .path("/api/auth/register")
                .method("POST")
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("email", "newuser@test.com")
                    .stringType("password", "password123")
                    .stringType("name", "New User"))
            .willRespondWith()
                .status(201)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringType("token")
                    .object("user")
                        .stringType("id")
                        .stringType("email")
                        .stringType("name")
                        .stringValue("role", "user")
                    .closeObject())
            .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "loginSuccessPact")
    void testLoginSuccess(MockServer mockServer) throws IOException {
        String requestBody = "{\"email\":\"user@test.com\",\"password\":\"user123\"}";
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/auth/login")
            .post(RequestBody.create(requestBody, JSON))
            .addHeader("Content-Type", "application/json")
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(200, response.code());
            String body = response.body().string();
            assertTrue(body.contains("token"));
            assertTrue(body.contains("user@test.com"));
        }
    }

    @Test
    @PactTestFor(pactMethod = "loginFailurePact")
    void testLoginFailure(MockServer mockServer) throws IOException {
        String requestBody = "{\"email\":\"invalid@test.com\",\"password\":\"wrongpassword\"}";
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/auth/login")
            .post(RequestBody.create(requestBody, JSON))
            .addHeader("Content-Type", "application/json")
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(401, response.code());
            String body = response.body().string();
            assertTrue(body.contains("Unauthorized"));
            assertTrue(body.contains("Invalid credentials"));
        }
    }

    @Test
    @PactTestFor(pactMethod = "registerSuccessPact")
    void testRegisterSuccess(MockServer mockServer) throws IOException {
        String requestBody = "{\"email\":\"newuser@test.com\",\"password\":\"password123\",\"name\":\"New User\"}";
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/auth/register")
            .post(RequestBody.create(requestBody, JSON))
            .addHeader("Content-Type", "application/json")
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(201, response.code());
            String body = response.body().string();
            assertTrue(body.contains("token"));
            assertTrue(body.contains("user"));
        }
    }
}
