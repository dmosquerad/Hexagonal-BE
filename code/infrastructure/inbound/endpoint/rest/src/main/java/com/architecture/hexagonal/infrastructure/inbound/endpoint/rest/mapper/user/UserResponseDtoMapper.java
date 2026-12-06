package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserReadDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UserResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.UsersResponseDto;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.EmailConverter;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.converter.HttpStatusConverter;
import java.time.OffsetDateTime;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(
    config = MapstructConfig.class,
    uses = {EmailConverter.class, HttpStatusConverter.class})
public interface UserResponseDtoMapper {

  @Mapping(source = "user.userId", target = "userId")
  @Mapping(source = "user.name", target = "name")
  @Mapping(source = "email", target = "email", qualifiedByName = EmailConverter.TO_EMAIL)
  UserReadDto toUserReadDto(User user);

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "user")
  @Mapping(target = "pagination", ignore = true)
  UserResponseDto toUserResponseDto(User user, OffsetDateTime date);

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "pageResult.data")
  @Mapping(target = "pagination", source = "pageResult")
  UsersResponseDto toUsersResponseDto(PaginationResultVo<User> pageResult, OffsetDateTime date);
}
