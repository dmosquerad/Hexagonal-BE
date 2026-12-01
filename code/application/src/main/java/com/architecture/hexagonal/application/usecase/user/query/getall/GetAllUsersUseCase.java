package com.architecture.hexagonal.application.usecase.user.query.getall;

import com.architecture.hexagonal.application.model.query.user.GetUsersFilteredQuery;
import com.architecture.hexagonal.application.port.in.query.QueryHandler;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;

public interface GetAllUsersUseCase
    extends QueryHandler.WithInput<GetUsersFilteredQuery, PaginationResultVo<User>> {}
