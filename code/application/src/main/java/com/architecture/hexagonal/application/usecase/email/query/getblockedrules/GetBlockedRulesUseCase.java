package com.architecture.hexagonal.application.usecase.email.query.getblockedrules;

import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;

@FunctionalInterface
public interface GetBlockedRulesUseCase extends QueryBus.WithoutInput<EmailBlockRulesVo> {}
