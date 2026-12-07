package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.cache;

import static org.assertj.core.api.Assertions.assertThat;

import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config.PostgresqlIT;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.config.PostgresqlTestApplication;
import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data.UserDao;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import java.util.UUID;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ContextConfiguration;

@SpringBootTest(classes = PostgresqlTestApplication.class)
@ContextConfiguration(classes = PostgresqlTestApplication.class)
@DirtiesContext(classMode = DirtiesContext.ClassMode.AFTER_CLASS)
class UserDaoSecondLevelCacheTestIT extends PostgresqlIT {

  @Autowired EntityManagerFactory entityManagerFactory;

  UserDao expectedUser;
  UUID userId;
  Statistics statistics;

  @BeforeEach
  void persistUserAndClearCache() {
    expectedUser = new UserDao();
    expectedUser.setName("cache-test");
    expectedUser.setEmail("cache-test-" + UUID.randomUUID() + "@example.com");

    final EntityManager persistEntityManager = entityManagerFactory.createEntityManager();
    try {
      persistEntityManager.getTransaction().begin();
      persistEntityManager.persist(expectedUser);
      persistEntityManager.getTransaction().commit();
    } finally {
      persistEntityManager.close();
    }

    userId = expectedUser.getUserId();
    statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
    entityManagerFactory.getCache().evict(UserDao.class, userId);
    statistics.clear();
  }

  @Test
  void shouldLoadUserFromDatabaseOnSecondLevelCacheMiss() {
    final EntityManager firstReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao firstRead;
    try {
      firstReadEntityManager.getTransaction().begin();
      firstRead = firstReadEntityManager.find(UserDao.class, userId);
      firstReadEntityManager.getTransaction().commit();
    } finally {
      firstReadEntityManager.close();
    }

    assertThat(firstRead).usingRecursiveComparison().isEqualTo(expectedUser);
    assertThat(statistics.getSecondLevelCacheMissCount()).isPositive();
  }

  @Test
  void shouldReturnUserFromSecondLevelCacheInAnotherPersistenceContext() {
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

    assertThat(secondRead).usingRecursiveComparison().isEqualTo(expectedUser);
    assertThat(statistics.getSecondLevelCacheHitCount()).isPositive();
    assertThat(statistics.getSecondLevelCacheMissCount()).isEqualTo(missesAfterFirstLoad);
  }

  @Test
  void shouldRefreshCachedUserAfterUpdate() {
    final EntityManager firstReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao firstRead;
    try {
      firstReadEntityManager.getTransaction().begin();
      firstRead = firstReadEntityManager.find(UserDao.class, userId);
      firstReadEntityManager.getTransaction().commit();
    } finally {
      firstReadEntityManager.close();
    }
    assertThat(firstRead).usingRecursiveComparison().isEqualTo(expectedUser);

    final EntityManager updateEntityManager = entityManagerFactory.createEntityManager();
    try {
      updateEntityManager.getTransaction().begin();
      final UserDao userToUpdate = updateEntityManager.find(UserDao.class, userId);
      userToUpdate.setName("updated-cache-test");
      updateEntityManager.getTransaction().commit();
    } finally {
      updateEntityManager.close();
    }

    expectedUser.setName("updated-cache-test");

    final EntityManager updatedReadEntityManager = entityManagerFactory.createEntityManager();
    final UserDao updatedRead;
    try {
      updatedReadEntityManager.getTransaction().begin();
      updatedRead = updatedReadEntityManager.find(UserDao.class, userId);
      updatedReadEntityManager.getTransaction().commit();
    } finally {
      updatedReadEntityManager.close();
    }

    assertThat(updatedRead).usingRecursiveComparison().isEqualTo(expectedUser);
  }
}
