package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.repository;

import com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data.UserDao;
import jakarta.persistence.QueryHint;
import java.util.Optional;
import java.util.UUID;
import org.hibernate.jpa.HibernateHints;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.QueryHints;

public interface UserPostgresqlReadRepository
    extends JpaRepository<UserDao, UUID>, JpaSpecificationExecutor<UserDao> {

  @QueryHints(
      @QueryHint(name = HibernateHints.HINT_CACHEABLE, value = "true"))
  Optional<UserDao> findByUserId(UUID uuid);
}
