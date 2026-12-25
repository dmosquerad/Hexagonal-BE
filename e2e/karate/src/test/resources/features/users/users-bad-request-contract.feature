@error
Feature: Users Bad Request Contract - 400 responses

  Background:
    * url baseUrl
    * def nonExistentId = '00000000-0000-0000-0000-000000000001'

  Scenario: POST without email returns 400
    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And request { name: 'No Email User' }
    When method POST
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'
    And match response.instance == '/api/users'
    And match header Content-Type contains 'application/problem+json'

  Scenario: POST without name returns 400
    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And request { email: 'no-name@test.com' }
    When method POST
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'

  Scenario: POST with invalid email format returns 400
    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And request { name: 'Bad Email User', email: 'not-an-email' }
    When method POST
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'

  Scenario: PUT without email returns 400
    Given url baseUrl + '/users/' + nonExistentId
    And header Content-Type = 'application/json'
    And request { name: 'Missing Email' }
    When method PUT
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'

  Scenario: PUT without name returns 400
    Given url baseUrl + '/users/' + nonExistentId
    And header Content-Type = 'application/json'
    And request { email: 'missing-name@test.com' }
    When method PUT
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'

  Scenario: PUT with invalid email format returns 400
    Given url baseUrl + '/users/' + nonExistentId
    And header Content-Type = 'application/json'
    And request { name: 'Test', email: 'not-an-email' }
    When method PUT
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'

  Scenario: PATCH with invalid email format returns 400
    Given url baseUrl + '/users/' + nonExistentId
    And header Content-Type = 'application/json'
    And request { email: 'not-an-email' }
    When method PATCH
    Then status 400
    And match response.status == 400
    And match response.type == 'about:blank'
    And match response.title == 'Bad Request'
