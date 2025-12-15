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
class ProductsContractTest {

    private final OkHttpClient client = new OkHttpClient();

    @Pact(consumer = "FrontendApp")
    public V4Pact getProductsListPact(PactDslWithProvider builder) {
        return builder
            .given("products exist in the system")
            .uponReceiving("a request to list all products")
                .path("/api/products")
                .method("GET")
            .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .eachLike("data")
                        .stringType("id")
                        .stringType("name")
                        .decimalType("price")
                        .integerType("stock")
                        .stringType("category")
                    .closeArray()
                    .object("pagination")
                        .integerType("page")
                        .integerType("limit")
                        .integerType("total")
                        .integerType("totalPages")
                    .closeObject())
            .toPact(V4Pact.class);
    }

    @Pact(consumer = "FrontendApp")
    public V4Pact getProductByIdPact(PactDslWithProvider builder) {
        return builder
            .given("product with id 1 exists")
            .uponReceiving("a request to get product by id")
                .path("/api/products/1")
                .method("GET")
            .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringValue("id", "1")
                    .stringType("name")
                    .decimalType("price")
                    .integerType("stock")
                    .stringType("category"))
            .toPact(V4Pact.class);
    }

    @Pact(consumer = "FrontendApp")
    public V4Pact getProductNotFoundPact(PactDslWithProvider builder) {
        return builder
            .given("product does not exist")
            .uponReceiving("a request to get non-existent product")
                .path("/api/products/non-existent")
                .method("GET")
            .willRespondWith()
                .status(404)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .stringValue("error", "Not Found")
                    .stringValue("message", "Product not found"))
            .toPact(V4Pact.class);
    }

    @Pact(consumer = "FrontendApp")
    public V4Pact filterProductsByCategoryPact(PactDslWithProvider builder) {
        return builder
            .given("products with category electronics exist")
            .uponReceiving("a request to filter products by category")
                .path("/api/products")
                .query("category=electronics")
                .method("GET")
            .willRespondWith()
                .status(200)
                .headers(Map.of("Content-Type", "application/json"))
                .body(new PactDslJsonBody()
                    .eachLike("data")
                        .stringType("id")
                        .stringType("name")
                        .decimalType("price")
                        .integerType("stock")
                        .stringValue("category", "electronics")
                    .closeArray()
                    .object("pagination")
                        .integerType("page")
                        .integerType("limit")
                        .integerType("total")
                        .integerType("totalPages")
                    .closeObject())
            .toPact(V4Pact.class);
    }

    @Test
    @PactTestFor(pactMethod = "getProductsListPact")
    void testGetProductsList(MockServer mockServer) throws IOException {
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/products")
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(200, response.code());
            String body = response.body().string();
            assertTrue(body.contains("data"));
            assertTrue(body.contains("pagination"));
        }
    }

    @Test
    @PactTestFor(pactMethod = "getProductByIdPact")
    void testGetProductById(MockServer mockServer) throws IOException {
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/products/1")
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(200, response.code());
            String body = response.body().string();
            assertTrue(body.contains("\"id\":\"1\""));
        }
    }

    @Test
    @PactTestFor(pactMethod = "getProductNotFoundPact")
    void testGetProductNotFound(MockServer mockServer) throws IOException {
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/products/non-existent")
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(404, response.code());
            String body = response.body().string();
            assertTrue(body.contains("Not Found"));
        }
    }

    @Test
    @PactTestFor(pactMethod = "filterProductsByCategoryPact")
    void testFilterProductsByCategory(MockServer mockServer) throws IOException {
        Request request = new Request.Builder()
            .url(mockServer.getUrl() + "/api/products?category=electronics")
            .get()
            .build();

        try (Response response = client.newCall(request).execute()) {
            assertEquals(200, response.code());
            String body = response.body().string();
            assertTrue(body.contains("electronics"));
        }
    }
}
