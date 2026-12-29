package com.architecture.hexagonal.infrastructure.outbound.database.postgresql.data;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.UUID;
import lombok.Data;
import lombok.experimental.FieldNameConstants;
import org.hibernate.annotations.Cache;
import org.hibernate.annotations.CacheConcurrencyStrategy;
import org.hibernate.annotations.UuidGenerator;

@Data
@Entity
@Cache(usage = CacheConcurrencyStrategy.READ_WRITE, region = "users")
@FieldNameConstants
@Table(name = "users")
public class UserDao {

  @Id @GeneratedValue @UuidGenerator UUID userId;

  @Column(nullable = false)
  String name;

  @Column(nullable = false, unique = true)
  String email;

  String description;
}
