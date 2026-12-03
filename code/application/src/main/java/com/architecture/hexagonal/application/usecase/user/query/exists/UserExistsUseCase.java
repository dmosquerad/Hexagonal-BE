package com.architecture.hexagonal.application.usecase.user.query.exists;

import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.port.in.query.QueryBus;

@FunctionalInterface
public interface UserExistsUseCase extends QueryBus<UserExistsQuery, Void> {}
