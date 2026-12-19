package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.databuilder.message;

import com.architecture.hexagonal.contract.inbound.messaging.kafka.model.MessageHeader;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;
import lombok.Builder;

@Builder
public class MessageHeaderTestDataBuilder {

  @Builder.Default
  private final UUID messageId = UUID.fromString("4059510b-ceb3-4d4c-913e-1759acbd63b1");

  @Builder.Default
  private final UUID idempotencyId = UUID.fromString("d0c28ce0-4b6e-4e98-8c96-8202cb4d4265");

  @Builder.Default
  private final OffsetDateTime messageDate = TestTime.FIXED_INSTANT.atOffset(ZoneOffset.UTC);

  public MessageHeader messageHeader() {
    final MessageHeader header = new MessageHeader();
    header.setMessageId(messageId);
    header.setMessageDate(messageDate);
    header.setIdempotencyId(idempotencyId);
    return header;
  }
}
