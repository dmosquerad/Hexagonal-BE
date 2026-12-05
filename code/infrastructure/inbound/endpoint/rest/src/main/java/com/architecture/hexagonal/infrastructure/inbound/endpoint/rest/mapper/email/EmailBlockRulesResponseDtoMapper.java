package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.EmailBlockRulesResponseDto;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.mapstruct.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.HttpStatusConverter;
import java.time.OffsetDateTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
    config = MapstructConfig.class,
    uses = {EmailBlockRulesDtoMapper.class, HttpStatusConverter.class})
public interface EmailBlockRulesResponseDtoMapper {

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "emailBlockRulesVo")
  EmailBlockRulesResponseDto toEmailBlockRulesResponseDto(
      EmailBlockRulesVo emailBlockRulesVo, OffsetDateTime date);
}
