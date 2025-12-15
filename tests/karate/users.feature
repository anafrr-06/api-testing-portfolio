Feature: Users API Tests

  Background:
    * url baseUrl
    * def timestamp = function(){ return java.lang.System.currentTimeMillis() }

    # Get admin token
    * path '/auth/login'
    * request { email: '#(adminEmail)', password: '#(adminPassword)' }
    * method POST
    * def adminToken = response.token

    # Get user token
    * path '/auth/login'
    * request { email: '#(userEmail)', password: '#(userPassword)' }
    * method POST
    * def userToken = response.token
    * def userId = response.user.id

  @smoke @users
  Scenario: Admin can list all users
    Given path '/users'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200
    And match response.data == '#array'
    And match response.total == '#number'
    And match each response.data contains { id: '#string', email: '#string', name: '#string', role: '#string' }
    # Verify passwords are not exposed
    And match each response.data !contains { password: '#present' }

  @negative @users
  Scenario: Regular user cannot list all users
    Given path '/users'
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 403
    And match response.error == 'Forbidden'
    And match response.message == 'Admin access required'

  @negative @users
  Scenario: Unauthenticated request to users list returns 401
    Given path '/users'
    When method GET
    Then status 401
    And match response.error == 'Unauthorized'

  @smoke @users
  Scenario: User can view their own profile
    Given path '/users', userId
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 200
    And match response.id == userId
    And match response.email == userEmail
    And match response !contains { password: '#present' }

  @smoke @users
  Scenario: Admin can view any user profile
    Given path '/users', userId
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200
    And match response.id == userId

  @negative @users
  Scenario: User cannot view another user's profile
    # First get admin's ID
    * path '/auth/login'
    * request { email: '#(adminEmail)', password: '#(adminPassword)' }
    * method POST
    * def adminId = response.user.id

    Given path '/users', adminId
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 403
    And match response.error == 'Forbidden'

  @smoke @users
  Scenario: User can update their own profile
    Given path '/users', userId
    And header Authorization = 'Bearer ' + userToken
    And request { name: 'Updated Name' }
    When method PUT
    Then status 200
    And match response.name == 'Updated Name'

  @negative @users
  Scenario: User cannot update another user's profile
    * path '/auth/login'
    * request { email: '#(adminEmail)', password: '#(adminPassword)' }
    * method POST
    * def adminId = response.user.id

    Given path '/users', adminId
    And header Authorization = 'Bearer ' + userToken
    And request { name: 'Hacked Name' }
    When method PUT
    Then status 403
    And match response.error == 'Forbidden'

  @negative @users
  Scenario: Get non-existent user returns 404
    Given path '/users', 'non-existent-id'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 404
    And match response.error == 'Not Found'

  @smoke @users
  Scenario: Admin can delete a user
    # First create a user to delete
    * def uniqueEmail = 'delete_' + timestamp() + '@test.com'
    * path '/auth/register'
    * request { email: '#(uniqueEmail)', password: 'password123', name: 'To Delete' }
    * method POST
    * def newUserId = response.user.id

    Given path '/users', newUserId
    And header Authorization = 'Bearer ' + adminToken
    When method DELETE
    Then status 204

    # Verify user is deleted
    Given path '/users', newUserId
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 404

  @negative @users
  Scenario: Regular user cannot delete users
    * def uniqueEmail = 'nodelete_' + timestamp() + '@test.com'
    * path '/auth/register'
    * request { email: '#(uniqueEmail)', password: 'password123', name: 'Cannot Delete' }
    * method POST
    * def newUserId = response.user.id

    Given path '/users', newUserId
    And header Authorization = 'Bearer ' + userToken
    When method DELETE
    Then status 403
    And match response.error == 'Forbidden'
