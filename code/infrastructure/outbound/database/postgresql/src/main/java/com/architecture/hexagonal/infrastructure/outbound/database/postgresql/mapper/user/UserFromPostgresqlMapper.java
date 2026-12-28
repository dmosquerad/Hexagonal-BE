package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.mapper.user;

import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data.UserDao;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.mapper.config.MapstructConfig;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.mapper.converter.EmailVoConverter;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(config = MapstructConfig.class, uses = EmailVoConverter.class)
public interface UserFromPostgresqlMapper {
  @Mapping(source = "description", target = "description")
  @Mapping(source = "email", target = "email", qualifiedByName = EmailVoConverter.TO_EMAIL_VO)
  User toUser(UserDao userDao);
}
