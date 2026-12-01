package com.architecture.hexagonal.application.usecase.email.query.getblockedrules;

import com.architecture.hexagonal.application.port.in.query.QueryHandler;
import com.architecture.hexagonal.domain.model.vo.email.EmailBlockRulesVo;

public interface GetBlockedRulesUseCase extends QueryHandler.WithoutInput<EmailBlockRulesVo> {}
