package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.adapter;

import com.architecture.hexagonal.domain.databuilder.model.entity.user.UserTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.criteria.user.UserEmailCriteriaTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.email.EmailBlockRulesVoTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.pagination.PaginationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.entity.user.User;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationVo;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config.PostgresqlIT;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config.PostgresqlTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data.UserDao;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.mapper.user.UserFromPostgresqlMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.repository.UserPostgresqlReadRepository;
import com.architecture.hexagonal.domain.model.vo.pagination.PaginationResultVo;
import jakarta.persistence.EntityManagerFactory;
import java.util.Collections;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;
import org.springframework.test.context.jdbc.Sql;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest(classes = {UserPostgresqlReadAdapterImpl.class})
@Transactional
@Sql(scripts = "/user/user.sql", executionPhase = Sql.ExecutionPhase.BEFORE_TEST_CLASS)
@ContextConfiguration(classes = PostgresqlTestApplication.class)
class UserPostgresqlReadAdapterImplTestIT extends PostgresqlIT {

  @Autowired
  UserPostgresqlReadAdapterImpl userPostgresqlReadAdapterImpl;

  @MockitoSpyBean
  UserPostgresqlReadRepository userPostgresqlReadRepository;

  @MockitoSpyBean
  UserFromPostgresqlMapper userFromPostgresqlMapper;

  @Autowired
  EntityManagerFactory entityManagerFactory;

  @Test
  void findUserByIdShouldReturnUserWhenUserExists() {
    final User user = UserTestDataBuilder
            .builder()
            .build()
            .user();

    final Optional<User> result = userPostgresqlReadAdapterImpl.findUserById(user.userId());

    AssertionsForClassTypes.assertThat(result)
        .usingRecursiveComparison()
        .ignoringFieldsOfTypes(UUID.class)
        .isEqualTo(Optional.of(user));

    Mockito.verify(userPostgresqlReadRepository).findByUserId(user.userId());
    Mockito.verify(userFromPostgresqlMapper).toUser(Mockito.any(UserDao.class));
  }

  @Test
  void findByUserIdShouldHitHibernateQueryCacheOnRepeatedRead() {
    final User user = UserTestDataBuilder.builder().build().user();
    final SessionFactory sessionFactory = entityManagerFactory.unwrap(SessionFactory.class);
    sessionFactory.getCache().evictQueryRegions();
    final Statistics statistics = sessionFactory.getStatistics();
    statistics.clear();

    AssertionsForClassTypes.assertThat(userPostgresqlReadRepository.findByUserId(user.userId()))
        .isPresent();
    AssertionsForClassTypes.assertThat(statistics.getQueryCacheMissCount()).isPositive();

    AssertionsForClassTypes.assertThat(userPostgresqlReadRepository.findByUserId(user.userId()))
        .isPresent();
    AssertionsForClassTypes.assertThat(statistics.getQueryCacheHitCount()).isPositive();
  }

  @Test
  void getAllUsersShouldReturnOnlyBlockedHostUsersWhenBlockHostFilterIsApplied() {
    final PaginationVo paginationVo = PaginationVoTestDataBuilder.builder().build().paginationVo();

    final PaginationResultVo<User> result = userPostgresqlReadAdapterImpl.getAllUsers(
        UserEmailCriteriaTestDataBuilder.builder()
            .blockEmail(true)
            .blockedRules(EmailBlockRulesVoTestDataBuilder.builder()
                .host(Set.of("example"))
                .build().emailBlockRulesVo())
            .build()
            .userEmailCriteria(),
            paginationVo);

    AssertionsForClassTypes.assertThat(result.data())
        .usingRecursiveComparison()
        .ignoringFieldsOfTypes(UUID.class)
        .isEqualTo(Collections.singleton(UserTestDataBuilder
            .builder()
            .build()
            .user()));
    AssertionsForClassTypes.assertThat(result.totalElements()).isEqualTo(1);
  }

}
