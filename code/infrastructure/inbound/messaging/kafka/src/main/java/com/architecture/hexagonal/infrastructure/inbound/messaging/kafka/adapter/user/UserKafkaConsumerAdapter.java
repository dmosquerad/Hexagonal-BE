package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.adapter.user;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserCreatedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserDeletedPayload;
import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.UserUpdatedPayload;

public interface UserKafkaConsumerAdapter {

  void listenUserCreated(UserCreatedPayload message);

  void listenUserUpdated(UserUpdatedPayload message);

  void listenUserDeleted(UserDeletedPayload message);
}
