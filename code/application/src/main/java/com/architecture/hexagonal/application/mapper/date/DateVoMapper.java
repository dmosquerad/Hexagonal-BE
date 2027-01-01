package com.architecture.hexagonal.application.mapper.date;

import com.architecture.hexagonal.application.mapper.config.MapstructConfig;
import com.architecture.hexagonal.application.mapper.converter.ZoneIdConverter;
import com.architecture.hexagonal.application.model.vo.time.Date;
import com.architecture.hexagonal.domain.model.vo.time.DateVo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class, uses = ZoneIdConverter.class)
public interface DateVoMapper {
  @Mapping(source = "zone", target = "zone", qualifiedByName = ZoneIdConverter.TO_ZONE_ID)
  DateVo toDateVo(Date date);
}
