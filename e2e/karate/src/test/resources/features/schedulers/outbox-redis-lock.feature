@scheduler
@redis
Feature: Outbox scheduler uses its Redis ShedLock

  Background:
    * def queueName = 'e2e-scheduler-outbox-queue'
    * call read('classpath:helpers/rabbitmq/purge-queue.feature') { queueName: '#(queueName)', rabbitMqManagementUrl: '#(rabbitMqManagementUrl)', rabbitMqAuth: '#(rabbitMqAuth)' }

  Scenario: Outbox processing waits for its Redis lock and resumes after release
    * def testEmail = 'outbox-redis-lock@test.com'
    Given url baseUrl + '/users'
    And header Content-Type = 'application/json'
    And request { name: 'Outbox Redis Lock', email: '#(testEmail)' }
    When method POST
    Then status 200
    * def createdUserId = response.data.userId
    * def cleanupUserId = createdUserId

    * call read('classpath:helpers/rabbitmq/purge-queue.feature') { queueName: '#(queueName)', rabbitMqManagementUrl: '#(rabbitMqManagementUrl)', rabbitMqAuth: '#(rabbitMqAuth)' }

    * def schedulerLockName = 'outboxScheduler'
    * def RedisClient = Java.type('io.lettuce.core.RedisClient')
    * def SetArgsBuilder = Java.type('io.lettuce.core.SetArgs$Builder')
    * def lockKey = redisLockPrefix + schedulerLockName
    * def lockToken = '00000000-0000-0000-0000-000000000202'
    * def redisClient = RedisClient.create(redisUri)
    * def redisConnection = redisClient.connect()
    * def acquireSchedulerLock =
      """
      function() {
        var deadline = java.lang.System.currentTimeMillis() + 30000;
        try {
          do {
            var result = redisConnection.sync().set(lockKey, lockToken, SetArgsBuilder.nx().px(120000));
            if (String(result) === 'OK') {
              karate.set('schedulerLockName', schedulerLockName);
              karate.set('schedulerLockToken', lockToken);
              return result;
            }
            java.lang.Thread.sleep(100);
          } while (java.lang.System.currentTimeMillis() < deadline);
          return null;
        } finally {
          redisConnection.close();
          redisClient.shutdown();
        }
      }
      """
    * def lockResult = acquireSchedulerLock()
    * match String(lockResult) == 'OK'
    * eval java.lang.Thread.sleep(2500)

    * def ConnectionString = Java.type('com.mongodb.ConnectionString')
    * def MongoClientSettings = Java.type('com.mongodb.MongoClientSettings')
    * def MongoClients = Java.type('com.mongodb.client.MongoClients')
    * def Document = Java.type('org.bson.Document')
    * def UuidRepresentation = Java.type('org.bson.UuidRepresentation')
    * def UUID = Java.type('java.util.UUID')
    * def mongoSettings = MongoClientSettings.builder().applyConnectionString(new ConnectionString(mongoUri)).uuidRepresentation(UuidRepresentation.STANDARD).build()
    * def mongoClient = MongoClients.create(mongoSettings)
    * eval
      """
      var now = new java.util.Date();
      var dateDao = new Document('date', now).append('zone', 'UTC');
      var messageHeader = new Document('_id', UUID.fromString('00000000-0000-0000-0000-000000000203')).append('messageDate', dateDao);
      var payload = new Document('messageHeader', messageHeader)
        .append('data', new Document('userId', UUID.fromString(createdUserId))
          .append('name', 'Outbox Redis Lock')
          .append('email', testEmail));
      var pendingOutbox = new Document('_id', UUID.fromString('00000000-0000-0000-0000-000000000204'))
        .append('aggregateType', 'USER')
        .append('aggregateId', UUID.fromString(createdUserId))
        .append('action', 'USER_CREATED')
        .append('payload', payload)
        .append('status', 'PENDING')
        .append('retryCount', 0)
        .append('createdAt', dateDao);
      try {
        mongoClient.getDatabase(mongoDatabase).getCollection('outbox').insertOne(pendingOutbox);
      } finally {
        mongoClient.close();
      }
      """

    * eval java.lang.Thread.sleep(3500)
    Given url rabbitMqManagementUrl + '/api/queues/%2F/' + queueName + '/get'
    And header Authorization = rabbitMqAuth
    And request { count: 100, ackmode: 'ack_requeue_false', encoding: 'auto' }
    When method POST
    Then status 200
    * def retryMessages = response.filter(function(item) { return JSON.parse(item.payload).data.userId == createdUserId; })
    * match retryMessages == '#[0]'

    * def releaseClient = RedisClient.create(redisUri)
    * def releaseConnection = releaseClient.connect()
    * def storedLockToken = releaseConnection.sync().get(lockKey)
    * if (String(storedLockToken) == lockToken) releaseConnection.sync().del(lockKey)
    * eval releaseConnection.close()
    * eval releaseClient.shutdown()

    * def result = call read('classpath:helpers/rabbitmq/consume-user-message.feature') { queueName: '#(queueName)', rabbitMqManagementUrl: '#(rabbitMqManagementUrl)', rabbitMqAuth: '#(rabbitMqAuth)', userId: '#(createdUserId)' }
    * match result.payload.data contains { userId: '#(createdUserId)', name: 'Outbox Redis Lock' }
    * match result.payload.data.email == testEmail
