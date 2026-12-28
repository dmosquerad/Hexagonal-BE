package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.mapper.user;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.CreateUser200ResponseDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfDataInnerDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseAllOfPaginationDto;
import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.GetAllUsers200ResponseDto;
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
  GetAllUsers200ResponseAllOfDataInnerDto toUserReadDto(User user);

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "user")
  @Mapping(target = "pagination", ignore = true)
  CreateUser200ResponseDto toCreateUser200ResponseDto(User user, OffsetDateTime date);

  @Mapping(target = "date", source = "date")
  @Mapping(
      target = "status",
      constant = "OK",
      qualifiedByName = HttpStatusConverter.TO_HTTP_STATUS_CODE)
  @Mapping(target = "data", source = "pageResult.data")
  @Mapping(target = "pagination", source = "pageResult")
  GetAllUsers200ResponseDto toGetAllUsers200ResponseDto(
      PaginationResultVo<User> pageResult, OffsetDateTime date);

  @Mapping(target = "page", source = "page")
  @Mapping(target = "size", source = "size")
  @Mapping(target = "totalElements", source = "totalElements")
  @Mapping(target = "totalPages", source = "totalPages")
  GetAllUsers200ResponseAllOfPaginationDto toPaginationDto(PaginationResultVo<User> pageResult);
}
