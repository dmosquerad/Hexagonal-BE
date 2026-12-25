@error
Feature: Users Error Contract - 404 responses

  Background:
    * url baseUrl
    * def nonExistentId = '00000000-0000-0000-0000-000000000000'

  Scenario: GET non-existing user returns 404 with error schema
    Given url baseUrl + '/users/' + nonExistentId
    When method GET
    Then status 404
    And match response.status == 404
    And match response.type == 'about:blank'
    And match response.title == 'Not Found'
    And match response.detail == '#string'
    And match response.instance == '/api/users/' + nonExistentId
    And match response.date == '#notpresent'
    And match header Content-Type contains 'application/problem+json'

  Scenario: HEAD non-existing user returns 404
    Given url baseUrl + '/users/' + nonExistentId
    When method HEAD
    Then status 404

  Scenario: PUT non-existing user returns 404 with error schema
    * def emailForUpdate = 'update-not-found-user@test.com'
    Given url baseUrl + '/users/' + nonExistentId
    And header Content-Type = 'application/json'
    And request { name: 'Not Found User', email: '#(emailForUpdate)' }
    When method PUT
    Then status 404
    And match response.status == 404
    And match response.type == 'about:blank'
    And match response.title == 'Not Found'
    And match response.detail == '#string'

  Scenario: PATCH non-existing user returns 404 with error schema
    Given url baseUrl + '/users/' + nonExistentId
    And header Content-Type = 'application/json'
    And request { name: 'Ghost User' }
    When method PATCH
    Then status 404
    And match response.status == 404
    And match response.type == 'about:blank'
    And match response.title == 'Not Found'
    And match response.detail == '#string'

  Scenario: DELETE non-existing user returns 404 with error schema
    Given url baseUrl + '/users/' + nonExistentId
    When method DELETE
    Then status 404
    And match response.status == 404
    And match response.type == 'about:blank'
    And match response.title == 'Not Found'
    And match response.detail == '#string'