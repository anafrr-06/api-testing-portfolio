Feature: Authentication API Tests

  Background:
    * url baseUrl
    * def timestamp = function(){ return java.lang.System.currentTimeMillis() }

  @smoke @auth
  Scenario: Health check endpoint returns OK
    Given path '/health'
    When method GET
    Then status 200
    And match response.status == 'ok'
    And match response.timestamp == '#string'

  @smoke @auth
  Scenario: Successful login with admin credentials
    Given path '/auth/login'
    And request { email: '#(adminEmail)', password: '#(adminPassword)' }
    When method POST
    Then status 200
    And match response.token == '#string'
    And match response.user.email == adminEmail
    And match response.user.role == 'admin'

  @smoke @auth
  Scenario: Successful login with user credentials
    Given path '/auth/login'
    And request { email: '#(userEmail)', password: '#(userPassword)' }
    When method POST
    Then status 200
    And match response.token == '#string'
    And match response.user.email == userEmail
    And match response.user.role == 'user'

  @negative @auth
  Scenario: Login with invalid credentials returns 401
    Given path '/auth/login'
    And request { email: 'invalid@test.com', password: 'wrongpassword' }
    When method POST
    Then status 401
    And match response.error == 'Unauthorized'
    And match response.message == 'Invalid credentials'

  @negative @auth
  Scenario: Login without email returns 400
    Given path '/auth/login'
    And request { password: 'somepassword' }
    When method POST
    Then status 400
    And match response.error == 'Bad Request'

  @negative @auth
  Scenario: Login without password returns 400
    Given path '/auth/login'
    And request { email: 'test@test.com' }
    When method POST
    Then status 400
    And match response.error == 'Bad Request'

  @smoke @auth
  Scenario: Successful user registration
    * def uniqueEmail = 'test_' + timestamp() + '@test.com'
    Given path '/auth/register'
    And request { email: '#(uniqueEmail)', password: 'password123', name: 'Test User' }
    When method POST
    Then status 201
    And match response.token == '#string'
    And match response.user.email == uniqueEmail
    And match response.user.role == 'user'

  @negative @auth
  Scenario: Registration with existing email returns 409
    Given path '/auth/register'
    And request { email: '#(adminEmail)', password: 'password123', name: 'Duplicate User' }
    When method POST
    Then status 409
    And match response.error == 'Conflict'
    And match response.message == 'Email already exists'

  @negative @auth
  Scenario: Registration without required fields returns 400
    Given path '/auth/register'
    And request { email: 'incomplete@test.com' }
    When method POST
    Then status 400
    And match response.error == 'Bad Request'
