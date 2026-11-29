package com.architecture.hexagonal.application.usecase.user.query.findbyid;

import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.port.in.query.QueryHandler;
import com.architecture.hexagonal.domain.model.entity.user.User;

public interface FindUserByUserIdUseCase
    extends QueryHandler.WithInput<FindUserByUserIdQuery, User> {}
