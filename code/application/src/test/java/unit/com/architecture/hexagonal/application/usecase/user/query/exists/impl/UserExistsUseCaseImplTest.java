package com.architecture.hexagonal.application.usecase.user.query.exists.impl;

import com.architecture.hexagonal.application.databuilder.model.query.user.UserExistsInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.model.query.user.UserExistsQuery;
import com.architecture.hexagonal.application.port.in.transaction.TransactionReadBoundary;
import com.architecture.hexagonal.application.service.user.UserService;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserExistsUseCaseImplTest {

  @Mock private UserService userService;

  @Spy private TransactionReadBoundary transactionBoundary = new SpyTransactionReadBoundary();

  @InjectMocks private UserExistsUseCaseImpl useCase;

  @Test
  void handleShouldReturnNullWhenQueryIsExecuted() {
    final UserExistsQuery query =
        UserExistsInputTestDataBuilder.builder().build().userExistsInput();
    final Void result = useCase.handle(query);

    AssertionsForClassTypes.assertThat(result).isNull();
    Mockito.verify(userService).existsUser(query.userId());
    Mockito.verifyNoMoreInteractions(userService);
    Mockito.verify(transactionBoundary).execute(Mockito.any());
  }
}
