package com.architecture.hexagonal.application.usecase.user.query.findbyid.impl;

import com.architecture.hexagonal.application.databuilder.model.query.user.FindUserByUserIdInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionReadBoundary;
import com.architecture.hexagonal.application.model.query.user.FindUserByUserIdQuery;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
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
class FindUserByUserIdUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Spy private TransactionReadBoundary transactionBoundary = new SpyTransactionReadBoundary();

  private FindUserByUserIdUseCaseImpl findUserByUserIdUseCaseImpl;

  @BeforeEach
  void setUp() {
    findUserByUserIdUseCaseImpl =
        new FindUserByUserIdUseCaseImpl(transactionBoundary, userServiceImpl);
  }

  @Test
  void applyShouldReturnUserWhenQueryIsExecuted() {
    final FindUserByUserIdQuery query =
        FindUserByUserIdInputTestDataBuilder.builder().build().findUserByUserIdInput();
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(userServiceImpl.findUserById(query.userId())).thenReturn(user);

    final User result = findUserByUserIdUseCaseImpl.query(query);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(userServiceImpl).findUserById(query.userId());
    Mockito.verify(transactionBoundary).execute(Mockito.any());
  }
}
