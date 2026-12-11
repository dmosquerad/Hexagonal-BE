package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.outbox;

import com.architecture.hexagonal.domain.model.entity.outbox.Outbox;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.outbox.OutboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.config.MapstructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfig.class)
public interface OutboxRedisMapper {

  OutboxDao toOutboxDao(Outbox outbox);

  Outbox toOutbox(OutboxDao outboxDao);
}
