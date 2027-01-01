package com.architecture.hexagonal.application.model.command.inbox;

import com.architecture.hexagonal.application.model.vo.payload.MessageHeader;
import com.architecture.hexagonal.application.model.vo.time.Date;
import java.util.Objects;
import lombok.Builder;

@Builder(toBuilder = true)
public record RegisterInboxCommand(
    MessageHeader messageHeader,
    Object data,
    Object aggregateId,
    String aggregateType,
    String action,
    Date createdAt) {

  public RegisterInboxCommand {
    if (!Objects.nonNull(messageHeader)) {
      throw new IllegalArgumentException("messageHeader must not be null");
    }
    if (!Objects.nonNull(data)) {
      throw new IllegalArgumentException("data must not be null");
    }
    if (!Objects.nonNull(aggregateType)) {
      throw new IllegalArgumentException("aggregateType must not be null");
    }
    if (!Objects.nonNull(action)) {
      throw new IllegalArgumentException("action must not be null");
    }
    if (!Objects.nonNull(createdAt)) {
      throw new IllegalArgumentException("createdAt must not be null");
    }
  }
}
