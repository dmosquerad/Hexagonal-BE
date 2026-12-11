package com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.inbox;

import com.architecture.hexagonal.domain.model.entity.inbox.Inbox;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.dao.inbox.InboxDao;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.config.MapstructConfig;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfig.class)
public interface InboxRedisMapper {

  InboxDao toInboxDao(Inbox inbox);

  Inbox toInbox(InboxDao inboxDao);
}
