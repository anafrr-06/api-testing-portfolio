package com.portfolio.provider;

import au.com.dius.pact.provider.junit5.HttpTestTarget;
import au.com.dius.pact.provider.junit5.PactVerificationContext;
import au.com.dius.pact.provider.junit5.PactVerificationInvocationContextProvider;
import au.com.dius.pact.provider.junitsupport.Provider;
import au.com.dius.pact.provider.junitsupport.State;
import au.com.dius.pact.provider.junitsupport.loader.PactFolder;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.TestTemplate;
import org.junit.jupiter.api.extension.ExtendWith;

/**
 * Provider verification tests for the API.
 *
 * These tests verify that the actual API implementation fulfills
 * the contracts defined by the consumer tests.
 *
 * To run:
 * 1. Start the API: cd api && npm start
 * 2. Generate pacts: cd ../consumer && mvn test
 * 3. Run provider tests: mvn test
 */
@Provider("ApiProvider")
@PactFolder("../pacts")
class ApiProviderTest {

    private static final String API_HOST = System.getProperty("pactHost", "localhost");
    private static final int API_PORT = Integer.parseInt(System.getProperty("pactPort", "3000"));

    @BeforeEach
    void setUp(PactVerificationContext context) {
        context.setTarget(new HttpTestTarget(API_HOST, API_PORT));
    }

    @TestTemplate
    @ExtendWith(PactVerificationInvocationContextProvider.class)
    void verifyPact(PactVerificationContext context) {
        context.verifyInteraction();
    }

    // State handlers - these set up the provider state before each interaction

    @State("user exists with valid credentials")
    void userExistsWithValidCredentials() {
        // The API has default users seeded, no action needed
        System.out.println("State: user exists with valid credentials - using seeded data");
    }

    @State("user does not exist")
    void userDoesNotExist() {
        // No action needed - using non-existent credentials in the test
        System.out.println("State: user does not exist - test will use invalid credentials");
    }

    @State("email is not taken")
    void emailIsNotTaken() {
        // Using dynamic email in tests, so this is always true for new registrations
        System.out.println("State: email is not taken - using unique email in test");
    }

    @State("products exist in the system")
    void productsExist() {
        // The API has default products seeded, no action needed
        System.out.println("State: products exist in the system - using seeded data");
    }

    @State("product with id 1 exists")
    void productWithId1Exists() {
        // The API has product with id 1 seeded
        System.out.println("State: product with id 1 exists - using seeded data");
    }

    @State("product does not exist")
    void productDoesNotExist() {
        // No action needed - using non-existent ID in the test
        System.out.println("State: product does not exist - test will use invalid ID");
    }

    @State("products with category electronics exist")
    void productsWithCategoryElectronicsExist() {
        // The API has electronics products seeded
        System.out.println("State: products with category electronics exist - using seeded data");
    }
}
