package com.architecture.hexagonal.domain.port.out.constants;

import lombok.experimental.UtilityClass;

@UtilityClass
public class MongoQualifier {

  public static final String INBOX_REPOSITORY_READ_MONGODB_ADAPTER =
      "inboxRepositoryReadMongodbAdapterImpl";
  public static final String INBOX_REPOSITORY_WRITE_MONGODB_ADAPTER =
      "inboxRepositoryWriteMongodbAdapterImpl";
  public static final String OUTBOX_REPOSITORY_READ_MONGODB_ADAPTER =
      "outboxRepositoryReadMongodbAdapterImpl";
  public static final String OUTBOX_REPOSITORY_WRITE_MONGODB_ADAPTER =
      "outboxRepositoryWriteMongodbAdapterImpl";
}
