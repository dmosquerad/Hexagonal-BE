package com.architecture.hexagonal.application.integration.usecase.user.query.findbyid.impl;

import com.architecture.hexagonal.application.mapper.user.UserEventMapperImpl;
import com.architecture.hexagonal.application.mapper.user.UserEventMapper;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.databuilder.model.query.user.FindUserByUserIdInputTestDataBuilder;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.application.usecase.user.query.findbyid.impl.FindUserByUserIdUseCaseImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.event.user.UserCreatedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserDeletedEvent;
import com.architecture.hexagonal.domain.model.event.user.UserUpdatedEvent;
import com.architecture.hexagonal.domain.port.out.event.EventPublisher;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryReadPort;
import com.architecture.hexagonal.domain.port.out.repository.user.UserRepositoryWritePort;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

@SpringJUnitConfig(
    {FindUserByUserIdUseCaseImpl.class, UserServiceImpl.class, UserEventMapperImpl.class,
      SpyTransactionReadBoundary.class})
class FindUserByUserIdUseCaseImplTestIT {

  @MockitoBean private UserRepositoryReadPort userRepositoryReadPort;
  @MockitoBean private UserRepositoryWritePort userRepositoryWritePort;
  @MockitoBean private EventPublisher<UserCreatedEvent> userCreatedEventPublisher;
  @MockitoBean private EventPublisher<UserDeletedEvent> userDeletedEventPublisher;
  @MockitoBean private EventPublisher<UserUpdatedEvent> userUpdatedEventPublisher;
  @MockitoSpyBean private SpyTransactionReadBoundary transactionReadBoundary;
  @MockitoSpyBean private UserEventMapper userEventMapper;
  @Autowired private FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  @Test
  void findUserByUserIdUseCaseShouldReturnUserWhenQueryIsExecuted() {
    final FindUserByUserIdQuery query =
        FindUserByUserIdInputTestDataBuilder.builder().build().findUserByUserIdInput();
    final User user =
        UserTestDataBuilder.builder().userId(query.userId()).build().user();

    Mockito.when(userRepositoryReadPort.findUserById(query.userId()))
        .thenReturn(Optional.of(user));

    final User result = findUserByUserIdUseCaseImpl.query(query);

    Assertions.assertThat(result).isSameAs(user);
    Mockito.verify(transactionReadBoundary).execute(ArgumentMatchers.any());
    Mockito.verify(userRepositoryReadPort).findUserById(query.userId());
    Mockito.verifyNoInteractions(userEventMapper);
  }
}
