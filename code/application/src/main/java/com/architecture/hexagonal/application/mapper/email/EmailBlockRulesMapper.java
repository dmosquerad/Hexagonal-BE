package com.architecture.hexagonal.application.mapper.email;

import com.architecture.hexagonal.application.mapper.config.MapstructConfig;
import com.architecture.hexagonal.application.model.vo.email.EmailBlockRules;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;
import org.mapstruct.Mapper;

@Mapper(config = MapstructConfig.class)
public interface EmailBlockRulesMapper {
  EmailBlockRules toEmailBlockRules(EmailBlockRulesVo emailBlockRulesVo);
}
