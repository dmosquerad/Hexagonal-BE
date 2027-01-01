package com.architecture.hexagonal.application.model.vo.payload;

import com.architecture.hexagonal.application.model.vo.time.Date;
import java.util.Objects;
import java.util.UUID;
import lombok.Builder;

@Builder
public record MessageHeader(UUID messageId, Date messageDate) {

  public MessageHeader {
    if (!Objects.nonNull(messageId)) {
      throw new IllegalArgumentException("messageId must not be null");
    }
    if (!Objects.nonNull(messageDate)) {
      throw new IllegalArgumentException("messageDate must not be null");
    }
  }
}
