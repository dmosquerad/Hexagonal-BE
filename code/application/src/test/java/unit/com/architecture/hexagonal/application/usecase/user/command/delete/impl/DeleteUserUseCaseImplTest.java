package com.architecture.hexagonal.application.usecase.user.command.delete.impl;

import com.architecture.hexagonal.application.databuilder.model.command.user.DeleteUserInputTestDataBuilder;
import com.architecture.hexagonal.application.databuilder.transaction.SpyTransactionWriteBoundary;
import com.architecture.hexagonal.application.model.command.user.DeleteUserCommand;
import com.architecture.hexagonal.application.service.user.impl.UserServiceImpl;
import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.port.out.transaction.TransactionWriteBoundary;
import java.util.function.Supplier;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class DeleteUserUseCaseImplTest {

  @Mock private UserServiceImpl userServiceImpl;

  @Spy private TransactionWriteBoundary transactionBoundary = new SpyTransactionWriteBoundary();

  private DeleteUserUseCaseImpl deleteUserUseCaseImpl;

  @BeforeEach
  void setUp() {
    deleteUserUseCaseImpl = new DeleteUserUseCaseImpl(transactionBoundary, userServiceImpl);
  }

  @Test
  void applyShouldReturnDeletedUserWhenCommandIsExecuted() {
    final DeleteUserCommand command =
        DeleteUserInputTestDataBuilder.builder().build().deleteUserInput();
    final User user = UserTestDataBuilder.builder().build().user();
    Mockito.when(userServiceImpl.deleteUser(command.userId())).thenReturn(user);

    final User result = deleteUserUseCaseImpl.execute(command);

    AssertionsForClassTypes.assertThat(result).isSameAs(user);
    Mockito.verify(userServiceImpl).deleteUser(command.userId());
    Mockito.verify(transactionBoundary).execute(Mockito.<Supplier<User>>any());
  }
}
