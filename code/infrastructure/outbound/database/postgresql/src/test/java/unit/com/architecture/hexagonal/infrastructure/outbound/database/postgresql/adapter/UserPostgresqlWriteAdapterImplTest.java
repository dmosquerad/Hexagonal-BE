package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.adapter;

import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data.UserDao;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.mapper.user.UserDaoMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.mapper.user.UserFromPostgresqlMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.repository.UserPostgresqlWriteRepository;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.testutils.data.UserDaoTestDataBuilder;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UserPostgresqlWriteAdapterImplTest {

  @Mock private UserPostgresqlWriteRepository userPostgresqlWriteRepository;

  @Spy
  private UserFromPostgresqlMapper userFromPostgresqlMapper =
      Mappers.getMapper(UserFromPostgresqlMapper.class);

  @Spy private UserDaoMapper userDaoMapper = Mappers.getMapper(UserDaoMapper.class);
  private UserPostgresqlWriteAdapterImpl userPostgresqlWriteAdapterImpl;

  @BeforeEach
  void setUp() {
    userPostgresqlWriteAdapterImpl =
        new UserPostgresqlWriteAdapterImpl(
            userPostgresqlWriteRepository, userFromPostgresqlMapper, userDaoMapper);
  }

  @Test
  void saveUserShouldPersistUserWhenUserIsValid() {
    final User user = UserTestDataBuilder.builder().build().user();
    final UserDao userDao = UserDaoTestDataBuilder.builder().build().userDao();

    Mockito.when(userPostgresqlWriteRepository.save(userDao)).thenReturn(userDao);

    final User result = userPostgresqlWriteAdapterImpl.saveUser(user);

    AssertionsForClassTypes.assertThat(result)
        .usingRecursiveComparison()
        .ignoringFieldsOfTypes(UUID.class)
        .isEqualTo(user);

    Mockito.verify(userDaoMapper).toUserDao(user);
    Mockito.verify(userPostgresqlWriteRepository).save(userDao);
    Mockito.verify(userFromPostgresqlMapper).toUser(userDao);
  }

  @Test
  void deleteUserShouldReturnUserWhenUserExists() {
    final User user = UserTestDataBuilder.builder().build().user();
    final UserDao userDao = UserDaoTestDataBuilder.builder().build().userDao();

    Mockito.when(userPostgresqlWriteRepository.deleteByUserId(user.getId()))
        .thenReturn(Optional.of(userDao));

    final Optional<User> result = userPostgresqlWriteAdapterImpl.deleteUser(user.getId());

    AssertionsForClassTypes.assertThat(result)
        .usingRecursiveComparison()
        .ignoringFieldsOfTypes(UUID.class)
        .isEqualTo(Optional.of(user));

    Mockito.verify(userPostgresqlWriteRepository).deleteByUserId(user.getId());
    Mockito.verify(userFromPostgresqlMapper).toUser(userDao);
  }

  @Test
  void deleteUserShouldReturnEmptyWhenUserNotFound() {
    final UserDao userDao = UserDaoTestDataBuilder.builder().build().userDao();

    Mockito.when(userPostgresqlWriteRepository.deleteByUserId(userDao.getUserId()))
        .thenReturn(Optional.empty());

    final Optional<User> result = userPostgresqlWriteAdapterImpl.deleteUser(userDao.getUserId());

    AssertionsForClassTypes.assertThat(result).isEqualTo(Optional.empty());

    Mockito.verify(userPostgresqlWriteRepository).deleteByUserId(userDao.getUserId());
    Mockito.verify(userFromPostgresqlMapper, Mockito.never()).toUser(userDao);
  }
}
