package com.architecture.hexagonal.infrastructure.inbound.messaging.kafka.mapper.converter;

import com.architecture.hexagonal.domain.model.vo.email.EmailVo;
import com.architecture.hexagonal.domain.model.vo.email.factory.EmailVoFactory;
import lombok.experimental.UtilityClass;
import org.mapstruct.Named;

@UtilityClass
public class EmailVoConverter {

  public static final String TO_EMAIL_VO = "toEmailVo";

  @Named(TO_EMAIL_VO)
  public static EmailVo toEmailVo(final String email) {
    return EmailVoFactory.from(email);
  }
}
