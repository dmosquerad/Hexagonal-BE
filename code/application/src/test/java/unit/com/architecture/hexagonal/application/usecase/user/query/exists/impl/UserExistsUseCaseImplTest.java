package com.architecture.hexagonal.application.usecase.user.query.exists.impl;

import com.architecture.hexagonal.application.databuilder.model.query.user.UserExistsInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionReadBoundary;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserExistsUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Spy private TransactionReadBoundary transactionBoundary = new SpyTransactionReadBoundary();

  private UserExistsUseCaseImpl userExistsUseCaseImpl;

  @BeforeEach
  void setUp() {
    userExistsUseCaseImpl = new UserExistsUseCaseImpl(transactionBoundary, userServiceImpl);
  }

  @Test
  void applyShouldReturnNullWhenQueryIsExecuted() {
    final UserExistsQuery query =
        UserExistsInputTestDataBuilder.builder().build().userExistsInput();
    final Void result = userExistsUseCaseImpl.query(query);

    AssertionsForClassTypes.assertThat(result).isNull();
    Mockito.verify(userServiceImpl).existsUser(query.userId());
    Mockito.verifyNoMoreInteractions(userServiceImpl);
    Mockito.verify(transactionBoundary).execute(Mockito.any());
  }
}
