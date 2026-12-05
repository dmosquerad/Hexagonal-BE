package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.config.mapstruct.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.HttpStatusConverter;
import java.time.OffsetDateTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
    config = MapstructConfig.class,
    uses = {UserReadDtoMapper.class, HttpStatusConverter.class})
public interface UserResponseDtoMapper {

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "user")
  @Mapping(target = "pagination", ignore = true)
  UserResponseDto toUserResponseDto(User user, OffsetDateTime date);
}
