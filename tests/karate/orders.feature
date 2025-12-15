Feature: Orders API Tests

  Background:
    * url baseUrl
    * def timestamp = function(){ return java.lang.System.currentTimeMillis() }

    # Get admin token
    * path '/auth/login'
    * request { email: '#(adminEmail)', password: '#(adminPassword)' }
    * method POST
    * def adminToken = response.token

    # Get user token and ID
    * path '/auth/login'
    * request { email: '#(userEmail)', password: '#(userPassword)' }
    * method POST
    * def userToken = response.token
    * def userId = response.user.id

  @smoke @orders
  Scenario: User can create an order
    Given path '/orders'
    And header Authorization = 'Bearer ' + userToken
    And request { items: [{ productId: '1', quantity: 1 }, { productId: '2', quantity: 2 }] }
    When method POST
    Then status 201
    And match response.id == '#string'
    And match response.userId == userId
    And match response.items == '#[2]'
    And match response.total == '#number'
    And match response.status == 'pending'
    And match response.createdAt == '#string'
    And match each response.items contains { productId: '#string', productName: '#string', quantity: '#number', unitPrice: '#number', total: '#number' }

  @smoke @orders
  Scenario: Order total is calculated correctly
    Given path '/orders'
    And header Authorization = 'Bearer ' + userToken
    And request { items: [{ productId: '2', quantity: 3 }] }
    When method POST
    Then status 201
    # Mouse price is 29.99, quantity 3 = 89.97
    And match response.total == 89.97
    And match response.items[0].unitPrice == 29.99
    And match response.items[0].total == 89.97

  @negative @orders
  Scenario: Create order without items returns 400
    Given path '/orders'
    And header Authorization = 'Bearer ' + userToken
    And request { items: [] }
    When method POST
    Then status 400
    And match response.error == 'Bad Request'
    And match response.message == 'Items array is required and cannot be empty'

  @negative @orders
  Scenario: Create order with non-existent product returns 400
    Given path '/orders'
    And header Authorization = 'Bearer ' + userToken
    And request { items: [{ productId: 'fake-product', quantity: 1 }] }
    When method POST
    Then status 400
    And match response.message contains 'not found'

  @negative @orders
  Scenario: Create order without authentication returns 401
    Given path '/orders'
    And request { items: [{ productId: '1', quantity: 1 }] }
    When method POST
    Then status 401
    And match response.error == 'Unauthorized'

  @smoke @orders
  Scenario: User can view their own orders
    # First create an order
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    Given path '/orders'
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 200
    And match response.data == '#array'
    And match response.data[*].userId contains userId

  @smoke @orders
  Scenario: Admin can view all orders
    Given path '/orders'
    And header Authorization = 'Bearer ' + adminToken
    When method GET
    Then status 200
    And match response.data == '#array'

  @smoke @orders
  Scenario: User can view their own order by ID
    # First create an order
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    Given path '/orders', orderId
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 200
    And match response.id == orderId
    And match response.userId == userId

  @negative @orders
  Scenario: User cannot view another user's order
    # Create order as admin
    * path '/orders'
    * header Authorization = 'Bearer ' + adminToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def adminOrderId = response.id

    # Try to access as regular user
    Given path '/orders', adminOrderId
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 403
    And match response.error == 'Forbidden'

  @smoke @orders
  Scenario: Admin can update order status
    # First create an order
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    Given path '/orders', orderId, 'status'
    And header Authorization = 'Bearer ' + adminToken
    And request { status: 'confirmed' }
    When method PATCH
    Then status 200
    And match response.status == 'confirmed'
    And match response.updatedAt == '#string'

  @negative @orders
  Scenario: Regular user cannot update order status
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    Given path '/orders', orderId, 'status'
    And header Authorization = 'Bearer ' + userToken
    And request { status: 'confirmed' }
    When method PATCH
    Then status 403
    And match response.error == 'Forbidden'

  @negative @orders
  Scenario: Update order with invalid status returns 400
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    Given path '/orders', orderId, 'status'
    And header Authorization = 'Bearer ' + adminToken
    And request { status: 'invalid_status' }
    When method PATCH
    Then status 400
    And match response.error == 'Bad Request'

  @smoke @orders
  Scenario: User can cancel their pending order
    # Create an order
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    Given path '/orders', orderId
    And header Authorization = 'Bearer ' + userToken
    When method DELETE
    Then status 204

    # Verify order is deleted
    Given path '/orders', orderId
    And header Authorization = 'Bearer ' + userToken
    When method GET
    Then status 404

  @negative @orders
  Scenario: User cannot cancel non-pending order
    # Create and confirm an order
    * path '/orders'
    * header Authorization = 'Bearer ' + userToken
    * request { items: [{ productId: '2', quantity: 1 }] }
    * method POST
    * def orderId = response.id

    * path '/orders', orderId, 'status'
    * header Authorization = 'Bearer ' + adminToken
    * request { status: 'confirmed' }
    * method PATCH

    Given path '/orders', orderId
    And header Authorization = 'Bearer ' + userToken
    When method DELETE
    Then status 400
    And match response.message == 'Only pending orders can be cancelled'

  @smoke @orders
  Scenario: Filter orders by status
    Given path '/orders'
    And header Authorization = 'Bearer ' + adminToken
    And param status = 'pending'
    When method GET
    Then status 200
    And match each response.data contains { status: 'pending' }
