Feature: Create User - POST /users

  Background:
    * url baseUrl

  Scenario: Create user with valid data returns 200 with created user payload
    * def UUID = Java.type('java.util.UUID')
    * def idempotencyKey = UUID.randomUUID().toString()
    * def testEmail = 'create-user@test.com'
    * def createRequest = { name: 'Test CreateUser', email: '#(testEmail)' }
    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And header Idempotency-Key = idempotencyKey
    And request createRequest
    When method POST
    Then status 200
    And match response.status == 200
    And match response.date == '#string'
    And match response.data.userId == '#string'
    * def firstResponse = response
    * def cleanupUserId = firstResponse.data.userId
    And match firstResponse.data.name == 'Test CreateUser'
    And match firstResponse.data.email == testEmail

    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And header Idempotency-Key = idempotencyKey
    And request createRequest
    When method POST
    Then status 200
    And match response == firstResponse

  Scenario: Response structure contains all required fields
    * def testEmail = 'schema-user@test.com'
    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And request { name: 'Schema Test User', email: '#(testEmail)' }
    When method POST
    Then status 200
    * def cleanupUserId = response.data.userId
    And match response == { date: '#string', status: 200, data: { userId: '#string', name: '#string', email: '#string' }, pagination: '#null' }
