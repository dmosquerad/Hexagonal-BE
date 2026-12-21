package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencySynchronousRedisValueVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousRepositoryRedisAdapterImplTest {

  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder().findAndAddModules().build();

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private ValueOperations<String, String> valueOperations;
  @Mock private IdempotencyConfigurationPort configuration;

  private IdempotencySynchronousRepositoryRedisAdapterImpl adapter;
  private IdempotencyRequest<String> request;

  @BeforeEach
  void setUp() {
    adapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            Mappers.getMapper(IdempotencySynchronousRedisMapper.class),
            stringRedisTemplate,
            configuration);
    request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
  }

  @Test
  void returnsErrorWhenExistingReservationDisappearsBeforeReading() {
    Mockito.when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(
            valueOperations.setIfAbsent(
                ArgumentMatchers.anyString(),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.any(Duration.class)))
        .thenReturn(false);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString())).thenReturn(null);

    Assertions.assertThat(adapter.claim(request, String.class))
        .isEqualTo(IdempotencyClaimStatus.ERROR);
    Mockito.verify(valueOperations)
        .setIfAbsent(
            ArgumentMatchers.anyString(),
            ArgumentMatchers.anyString(),
            ArgumentMatchers.any(Duration.class));
  }

  @Test
  void returnsClaimedStatusWhenItIsStoredInRedis() {
    final IdempotencySynchronousRedisValueVo<String> stored =
        IdempotencySynchronousRedisValueVoTestDataBuilder.<String>builder()
            .status(IdempotencyClaimStatus.CLAIMED)
            .result(null)
            .build()
            .idempotencySynchronousRedisValueVo();
    Mockito.when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(
            valueOperations.setIfAbsent(
                ArgumentMatchers.anyString(),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.any(Duration.class)))
        .thenReturn(false);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString()))
        .thenReturn(stored.serializeValue());

    Assertions.assertThat(adapter.claim(request, String.class))
        .isEqualTo(IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void releasesWithoutFailingWhenReservationDoesNotExist() {
    Mockito.when(stringRedisTemplate.delete(ArgumentMatchers.anyString())).thenReturn(false);

    adapter.release(request);

    Mockito.verify(stringRedisTemplate).delete(ArgumentMatchers.anyString());
  }

  @Test
  void mapsCompletedStatusAndResultBeforeStoring() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final var ttlConfiguration =
        IdempotencyTtlConfigurationVoTestDataBuilder.builder()
            .build()
            .idempotencyTtlConfigurationVo();
    Mockito.when(configuration.getTtlConfiguration()).thenReturn(ttlConfiguration);
    final IdempotencySynchronousRedisValueVo<String> expected =
        IdempotencySynchronousRedisValueVoTestDataBuilder.<String>builder()
            .status(IdempotencyClaimStatus.COMPLETED)
            .result("completed-result")
            .build()
            .idempotencySynchronousRedisValueVo();

    adapter.complete(request, "completed-result");

    final ArgumentCaptor<String> storedValue = ArgumentCaptor.forClass(String.class);
    Mockito.verify(valueOperations)
        .set(
            ArgumentMatchers.anyString(),
            storedValue.capture(),
            ArgumentMatchers.eq(ttlConfiguration.completedTtl()));
    final IdempotencySynchronousRedisValueVo<String> actual =
        OBJECT_MAPPER.readValue(
            storedValue.getValue(),
            OBJECT_MAPPER
                .getTypeFactory()
                .constructParametricType(IdempotencySynchronousRedisValueVo.class, String.class));
    Assertions.assertThat(actual).isEqualTo(expected);
  }
}
