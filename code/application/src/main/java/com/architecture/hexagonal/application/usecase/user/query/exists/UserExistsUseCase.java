package com.architecture.hexagonal.application.usecase.user.query.exists;

import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.port.in.query.QueryHandler;

public interface UserExistsUseCase extends QueryHandler.WithInput<UserExistsQuery, Void> {}
