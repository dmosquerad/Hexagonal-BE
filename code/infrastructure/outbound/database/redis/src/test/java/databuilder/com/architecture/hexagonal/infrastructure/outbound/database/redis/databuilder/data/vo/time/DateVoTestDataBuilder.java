package com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.time;

import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.time.DateVo;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import lombok.Builder;

@Builder
public class DateVoTestDataBuilder {

  @Builder.Default private Instant date = TestTime.FIXED_INSTANT;
  @Builder.Default private ZoneId zone = ZoneOffset.UTC;

  public DateVo dateVo() {
    return DateVo.builder().date(date).zone(zone).build();
  }
}
