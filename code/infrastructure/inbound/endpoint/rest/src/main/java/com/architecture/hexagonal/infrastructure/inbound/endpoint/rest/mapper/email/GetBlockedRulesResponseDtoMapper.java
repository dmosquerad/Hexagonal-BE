package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.email;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseAllOfDataDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.email.server.dto.GetBlockedRules200ResponseDto;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.HttpStatusConverter;
import java.time.OffsetDateTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class, uses = HttpStatusConverter.class)
public interface GetBlockedRulesResponseDtoMapper {

  GetBlockedRules200ResponseAllOfDataDto toGetBlockedRulesDataDto(EmailBlockRulesVo source);

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "emailBlockRulesVo")
  GetBlockedRules200ResponseDto toGetBlockedRules200ResponseDto(
      EmailBlockRulesVo emailBlockRulesVo, OffsetDateTime date);
}
