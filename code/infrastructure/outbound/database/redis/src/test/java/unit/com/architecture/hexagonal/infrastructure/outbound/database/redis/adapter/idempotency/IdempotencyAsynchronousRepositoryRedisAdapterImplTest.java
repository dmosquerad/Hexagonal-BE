package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencyAsynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.databuilder.data.vo.idempotency.IdempotencyAsynchronousRedisValueVoTestDataBuilder;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencyAsynchronousRedisMapper;
import java.time.Duration;
import java.util.Optional;
import java.util.UUID;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

@ExtendWith(MockitoExtension.class)
class IdempotencyAsynchronousRepositoryRedisAdapterImplTest {

  private static final Duration PROCESSING_TTL = Duration.ofSeconds(60);
  private static final Duration COMPLETED_TTL = Duration.ofHours(24);
  private static final ObjectMapper OBJECT_MAPPER =
      JsonMapper.builder().findAndAddModules().build();
  private static final IdempotencyAsynchronousRedisValueVo PROCESSING =
      IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
          .status(IdempotencyClaimStatus.PROCESSING)
          .build()
          .idempotencyAsynchronousRedisValueVo();
  private static final IdempotencyAsynchronousRedisValueVo COMPLETED =
      IdempotencyAsynchronousRedisValueVoTestDataBuilder.builder()
          .status(IdempotencyClaimStatus.COMPLETED)
          .build()
          .idempotencyAsynchronousRedisValueVo();

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private ValueOperations<String, String> valueOperations;
  @Mock private IdempotencyConfigurationPort idempotencyConfigurationPort;

  @Spy
  private IdempotencyAsynchronousRedisMapper mapper =
      Mappers.getMapper(IdempotencyAsynchronousRedisMapper.class);

  @Test
  void reserveShouldUseProcessingTtl() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000071");
    final String idempotencyKey = idempotencyId.toString();
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    Mockito.when(
            valueOperations.setIfAbsent(
                idempotencyKey, PROCESSING.serializeValue(), PROCESSING_TTL))
        .thenReturn(true);

    Assertions.assertThat(redisAdapter.reserve(idempotencyId)).isTrue();
    Mockito.verify(mapper).toIdempotencyAsynchronousProcessingRedisData(idempotencyId);
  }

  @Test
  void findShouldReadStoredJsonStatus() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000072");
    final String idempotencyKey = idempotencyId.toString();
    Mockito.when(valueOperations.get(idempotencyKey)).thenReturn(PROCESSING.serializeValue());

    Assertions.assertThat(redisAdapter.find(idempotencyId))
        .isEqualTo(
            Optional.of(
                IdempotencyResult.<Void>builder()
                    .idempotencyKey(idempotencyId)
                    .value(
                        IdempotencyResultValue.<Void>builder()
                            .status(IdempotencyClaimStatus.PROCESSING)
                            .result(Optional.empty())
                            .build())
                    .build()));
    Mockito.verify(mapper).toIdempotencyAsynchronousRedisData(idempotencyId);
    Mockito.verify(mapper).toIdempotencyResult(idempotencyId, IdempotencyClaimStatus.PROCESSING);
  }

  @Test
  void findShouldReturnEmptyWhenRedisContainsUnknownStatus() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000074");
    final String idempotencyKey = idempotencyId.toString();
    Mockito.when(valueOperations.get(idempotencyKey)).thenReturn("{\"status\":\"UNKNOWN\"}");

    Assertions.assertThat(redisAdapter.find(idempotencyId)).isEmpty();
    Mockito.verify(mapper).toIdempotencyAsynchronousRedisData(idempotencyId);
    Mockito.verify(mapper, Mockito.never()).toIdempotencyResult(Mockito.any(), Mockito.any());
  }

  @Test
  void findShouldReturnClaimedStatusStoredInRedis() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000077");
    Mockito.when(valueOperations.get(idempotencyId.toString()))
        .thenReturn("{\"status\":\"CLAIMED\"}");

    Assertions.assertThat(redisAdapter.find(idempotencyId))
        .contains(
            IdempotencyResult.<Void>builder()
                .idempotencyKey(idempotencyId)
                .value(
                    IdempotencyResultValue.<Void>builder()
                        .status(IdempotencyClaimStatus.CLAIMED)
                        .result(Optional.empty())
                        .build())
                .build());
    Mockito.verify(mapper).toIdempotencyResult(idempotencyId, IdempotencyClaimStatus.CLAIMED);
  }

  @Test
  void findShouldReturnRequestMismatchStatusStoredInRedis() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000078");
    Mockito.when(valueOperations.get(idempotencyId.toString()))
        .thenReturn("{\"status\":\"REQUEST_MISMATCH\"}");

    Assertions.assertThat(redisAdapter.find(idempotencyId))
        .contains(
            IdempotencyResult.<Void>builder()
                .idempotencyKey(idempotencyId)
                .value(
                    IdempotencyResultValue.<Void>builder()
                        .status(IdempotencyClaimStatus.REQUEST_MISMATCH)
                        .result(Optional.empty())
                        .build())
                .build());
    Mockito.verify(mapper)
        .toIdempotencyResult(idempotencyId, IdempotencyClaimStatus.REQUEST_MISMATCH);
  }

  @Test
  void saveShouldMarkKeyCompleted() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000075");
    final String idempotencyKey = idempotencyId.toString();
    Mockito.when(idempotencyConfigurationPort.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());

    redisAdapter.save(idempotencyId);
    Mockito.verify(mapper).toIdempotencyAsynchronousCompletedRedisData(idempotencyId);

    final ArgumentCaptor<String> storedValue = ArgumentCaptor.forClass(String.class);
    Mockito.verify(valueOperations)
        .set(
            ArgumentMatchers.eq(idempotencyKey),
            storedValue.capture(),
            ArgumentMatchers.eq(COMPLETED_TTL));
    final IdempotencyAsynchronousRedisValueVo actual =
        OBJECT_MAPPER.readValue(storedValue.getValue(), IdempotencyAsynchronousRedisValueVo.class);
    Assertions.assertThat(actual).isEqualTo(COMPLETED);
  }

  @Test
  void deleteShouldDeleteStatusKeyOnly() {
    final IdempotencyAsynchronousRepositoryRedisAdapterImpl redisAdapter =
        new IdempotencyAsynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, idempotencyConfigurationPort);
    final UUID idempotencyId = UUID.fromString("00000000-0000-0000-0000-000000000076");
    final String idempotencyKey = idempotencyId.toString();

    redisAdapter.delete(idempotencyId);

    Mockito.verify(mapper).toIdempotencyAsynchronousRedisData(idempotencyId);
    Mockito.verify(stringRedisTemplate).delete(idempotencyKey);
  }
}
