package com.architecture.hexagonal.application.usecase.user.query.findbyid;

import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.port.in.query.QueryBus;
import com.architecture.hexagonal.domain.model.entity.user.User;

@FunctionalInterface
public interface FindUserByUserIdUseCase extends QueryBus<FindUserByUserIdQuery, User> {}
