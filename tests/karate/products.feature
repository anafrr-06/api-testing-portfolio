Feature: Products API Tests

  Background:
    * url baseUrl
    * def timestamp = function(){ return java.lang.System.currentTimeMillis() }

    # Get admin token for protected endpoints
    * path '/auth/login'
    * request { email: '#(adminEmail)', password: '#(adminPassword)' }
    * method POST
    * def adminToken = response.token

    # Get user token
    * path '/auth/login'
    * request { email: '#(userEmail)', password: '#(userPassword)' }
    * method POST
    * def userToken = response.token

  @smoke @products
  Scenario: List all products (public endpoint)
    Given path '/products'
    When method GET
    Then status 200
    And match response.data == '#array'
    And match response.pagination contains { page: 1, limit: 10 }
    And match each response.data contains { id: '#string', name: '#string', price: '#number', stock: '#number', category: '#string' }

  @smoke @products
  Scenario: Get product by ID
    Given path '/products/1'
    When method GET
    Then status 200
    And match response.id == '1'
    And match response.name == 'Laptop'
    And match response.price == 999.99
    And match response.category == 'electronics'

  @negative @products
  Scenario: Get non-existent product returns 404
    Given path '/products/non-existent-id'
    When method GET
    Then status 404
    And match response.error == 'Not Found'

  @smoke @products
  Scenario: Filter products by category
    Given path '/products'
    And param category = 'electronics'
    When method GET
    Then status 200
    And match response.data == '#array'
    And match each response.data contains { category: 'electronics' }

  @smoke @products
  Scenario: Filter products by price range
    Given path '/products'
    And param minPrice = 100
    And param maxPrice = 500
    When method GET
    Then status 200
    And match each response.data contains { price: '#? _ >= 100 && _ <= 500' }

  @smoke @products
  Scenario: Search products by name
    Given path '/products'
    And param search = 'laptop'
    When method GET
    Then status 200
    And match response.data[0].name contains 'Laptop'

  @smoke @products
  Scenario: Paginate products
    Given path '/products'
    And param page = 1
    And param limit = 2
    When method GET
    Then status 200
    And match response.pagination.page == 1
    And match response.pagination.limit == 2
    And match response.data == '#[_ <= 2]'

  @smoke @products
  Scenario: Admin can create a new product
    * def productName = 'Test Product ' + timestamp()
    Given path '/products'
    And header Authorization = 'Bearer ' + adminToken
    And request { name: '#(productName)', price: 49.99, stock: 100, category: 'test' }
    When method POST
    Then status 201
    And match response.id == '#string'
    And match response.name == productName
    And match response.price == 49.99
    And match response.stock == 100
    And match response.category == 'test'

  @negative @products
  Scenario: Regular user cannot create products
    Given path '/products'
    And header Authorization = 'Bearer ' + userToken
    And request { name: 'Unauthorized Product', price: 10.00, stock: 50, category: 'test' }
    When method POST
    Then status 403
    And match response.error == 'Forbidden'

  @negative @products
  Scenario: Create product without required fields returns 400
    Given path '/products'
    And header Authorization = 'Bearer ' + adminToken
    And request { name: 'Incomplete Product' }
    When method POST
    Then status 400
    And match response.error == 'Bad Request'

  @negative @products
  Scenario: Unauthenticated user cannot create products
    Given path '/products'
    And request { name: 'No Auth Product', price: 10.00, stock: 50, category: 'test' }
    When method POST
    Then status 401
    And match response.error == 'Unauthorized'

  @smoke @products
  Scenario: Admin can update a product
    # First create a product
    * def productName = 'Update Test ' + timestamp()
    * path '/products'
    * header Authorization = 'Bearer ' + adminToken
    * request { name: '#(productName)', price: 10.00, stock: 10, category: 'test' }
    * method POST
    * def productId = response.id

    Given path '/products', productId
    And header Authorization = 'Bearer ' + adminToken
    And request { price: 15.99, stock: 20 }
    When method PUT
    Then status 200
    And match response.price == 15.99
    And match response.stock == 20

  @smoke @products
  Scenario: Admin can delete a product
    # First create a product
    * def productName = 'Delete Test ' + timestamp()
    * path '/products'
    * header Authorization = 'Bearer ' + adminToken
    * request { name: '#(productName)', price: 10.00, stock: 10, category: 'test' }
    * method POST
    * def productId = response.id

    Given path '/products', productId
    And header Authorization = 'Bearer ' + adminToken
    When method DELETE
    Then status 204

    # Verify product is deleted
    Given path '/products', productId
    When method GET
    Then status 404

  @negative @products
  Scenario: Regular user cannot delete products
    Given path '/products/1'
    And header Authorization = 'Bearer ' + userToken
    When method DELETE
    Then status 403
    And match response.error == 'Forbidden'
