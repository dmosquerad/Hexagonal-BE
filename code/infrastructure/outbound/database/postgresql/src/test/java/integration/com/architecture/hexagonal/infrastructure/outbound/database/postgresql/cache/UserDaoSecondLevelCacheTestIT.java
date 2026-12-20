package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.cache;

import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config.PostgresqlIT;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config.PostgresqlTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data.UserDao;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.testutils.data.UserDaoTestDataBuilder;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest(classes = PostgresqlTestApplication.class)
@ContextConfiguration(classes = PostgresqlTestApplication.class)
class UserDaoSecondLevelCacheTestIT extends PostgresqlIT {

  @Autowired EntityManagerFactory entityManagerFactory;

  @Test
  void shouldLoadUserFromDatabaseOnSecondLevelCacheMiss() {
    final UserDao expectedUser =
        UserDaoTestDataBuilder.builder()
            .userId(null)
            .name("cache-test")
            .email("cache-test-miss@example.com")
            .build()
            .userDao();

    final EntityManager persistEntityManager = entityManagerFactory.createEntityManager();
    try {
      persistEntityManager.getTransaction().begin();
      persistEntityManager.persist(expectedUser);
      persistEntityManager.getTransaction().commit();
    } finally {
      persistEntityManager.close();
    }

    final UUID userId = expectedUser.getUserId();
    final Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    entityManagerFactory.getCache().evict(UserDao.class, userId);
    statistics.clear();

    final EntityManager firstReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao firstRead;
    try {
      firstReadEntityManager.getTransaction().begin();
      firstRead = firstReadEntityManager.find(UserDao.class, userId);
      firstReadEntityManager.getTransaction().commit();
    } finally {
      firstReadEntityManager.close();
    }

    Assertions.assertThat(firstRead).usingRecursiveComparison().isEqualTo(expectedUser);
    Assertions.assertThat(statistics.getSecondLevelCacheMissCount()).isPositive();
  }

  @Test
  void shouldReturnUserFromSecondLevelCacheInAnotherPersistenceContext() {
    final UserDao expectedUser =
        UserDaoTestDataBuilder.builder()
            .userId(null)
            .name("cache-test")
            .email("cache-test-hit@example.com")
            .build()
            .userDao();

    final EntityManager persistEntityManager = entityManagerFactory.createEntityManager();
    try {
      persistEntityManager.getTransaction().begin();
      persistEntityManager.persist(expectedUser);
      persistEntityManager.getTransaction().commit();
    } finally {
      persistEntityManager.close();
    }

    final UUID userId = expectedUser.getUserId();
    final Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    entityManagerFactory.getCache().evict(UserDao.class, userId);
    statistics.clear();

    final EntityManager firstReadEntityManager = entityManagerFactory.createEntityManager();
    try {
      firstReadEntityManager.getTransaction().begin();
      firstReadEntityManager.find(UserDao.class, userId);
      firstReadEntityManager.getTransaction().commit();
    } finally {
      firstReadEntityManager.close();
    }

    final long missesAfterFirstLoad = statistics.getSecondLevelCacheMissCount();
    final EntityManager secondReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao secondRead;
    try {
      secondReadEntityManager.getTransaction().begin();
      secondRead = secondReadEntityManager.find(UserDao.class, userId);
      secondReadEntityManager.getTransaction().commit();
    } finally {
      secondReadEntityManager.close();
    }

    Assertions.assertThat(secondRead).usingRecursiveComparison().isEqualTo(expectedUser);
    Assertions.assertThat(statistics.getSecondLevelCacheHitCount()).isPositive();
    Assertions.assertThat(statistics.getSecondLevelCacheMissCount()).isEqualTo(missesAfterFirstLoad);
  }

  @Test
  void shouldRefreshCachedUserAfterUpdate() {
    final UserDao expectedUser =
        UserDaoTestDataBuilder.builder()
            .userId(null)
            .name("cache-test")
            .email("cache-test-update@example.com")
            .build()
            .userDao();

    final EntityManager persistEntityManager = entityManagerFactory.createEntityManager();
    try {
      persistEntityManager.getTransaction().begin();
      persistEntityManager.persist(expectedUser);
      persistEntityManager.getTransaction().commit();
    } finally {
      persistEntityManager.close();
    }

    final UUID userId = expectedUser.getUserId();
    final Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    entityManagerFactory.getCache().evict(UserDao.class, userId);
    statistics.clear();

    final EntityManager firstReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao firstRead;
    try {
      firstReadEntityManager.getTransaction().begin();
      firstRead = firstReadEntityManager.find(UserDao.class, userId);
      firstReadEntityManager.getTransaction().commit();
    } finally {
      firstReadEntityManager.close();
    }
    Assertions.assertThat(firstRead).usingRecursiveComparison().isEqualTo(expectedUser);

    final EntityManager updateEntityManager = entityManagerFactory.createEntityManager();
    try {
      updateEntityManager.getTransaction().begin();
      final UserDao userToUpdate = updateEntityManager.find(UserDao.class, userId);
      userToUpdate.setName("updated-cache-test");
      updateEntityManager.getTransaction().commit();
    } finally {
      updateEntityManager.close();
    }

    final UserDao updatedExpectedUser =
        UserDaoTestDataBuilder.builder()
            .userId(userId)
            .name("updated-cache-test")
            .email("cache-test-update@example.com")
            .build()
            .userDao();

    final EntityManager updatedReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao updatedRead;
    try {
      updatedReadEntityManager.getTransaction().begin();
      updatedRead = updatedReadEntityManager.find(UserDao.class, userId);
      updatedReadEntityManager.getTransaction().commit();
    } finally {
      updatedReadEntityManager.close();
    }

    Assertions.assertThat(updatedRead).usingRecursiveComparison().isEqualTo(updatedExpectedUser);
  }
}
