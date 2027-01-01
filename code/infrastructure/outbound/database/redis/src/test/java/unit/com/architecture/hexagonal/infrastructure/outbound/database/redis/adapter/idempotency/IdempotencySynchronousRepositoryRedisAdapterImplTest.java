package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyClaimStatus;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResult;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyResultValue;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.data.vo.idempotency.IdempotencySynchronousRedisValueVo;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.message.IdempotencyRedisMessage;
import java.time.Duration;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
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

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousRepositoryRedisAdapterImplTest {

  @Mock private StringRedisTemplate stringRedisTemplate;
  @Mock private ValueOperations<String, String> valueOperations;
  @Mock private IdempotencyConfigurationPort configuration;

  @Spy
  private IdempotencySynchronousRedisMapper mapper =
      Mappers.getMapper(IdempotencySynchronousRedisMapper.class);

  private IdempotencySynchronousRepositoryRedisAdapterImpl adapter;
  private IdempotencyRequest<String> request;

  @BeforeEach
  void setUp() {
    adapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            mapper, stringRedisTemplate, configuration);
    request =
        IdempotencyRequestTestDataBuilder.<String>builder()
            .body("test@example.com|Test User")
            .build()
            .idempotencyRequest();
  }

  @Test
  void reserveUsesAtomicSetIfAbsentWithProcessingTtl() {
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        IdempotencyTtlConfigurationVoTestDataBuilder.builder()
            .build()
            .idempotencyTtlConfigurationVo();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    Mockito.when(configuration.getTtlConfiguration()).thenReturn(ttlConfiguration);
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(
            valueOperations.setIfAbsent(
                ArgumentMatchers.eq(key),
                ArgumentMatchers.anyString(),
                ArgumentMatchers.eq(ttlConfiguration.processingTtl())))
        .thenReturn(true);

    Assertions.assertThat(adapter.reserve(request)).isTrue();
    Mockito.verify(mapper).toIdempotencySynchronousProcessingRedisData(request);
  }

  @Test
  void reserveContinuesWithoutPersistingWhenValueCannotBeSerialized() {
    final IdempotencyRequest<FailingSerializationResult> requestWithUnserializableBody =
        IdempotencyRequestTestDataBuilder.<FailingSerializationResult>builder()
            .body(new FailingSerializationResult())
            .build()
            .idempotencyRequest();

    Assertions.assertThat(adapter.reserve(requestWithUnserializableBody)).isTrue();

    Mockito.verify(mapper)
        .toIdempotencySynchronousProcessingRedisData(requestWithUnserializableBody);
    Mockito.verifyNoInteractions(stringRedisTemplate, valueOperations, configuration);
  }

  @Test
  void findReturnsEmptyWhenKeyDisappears() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString())).thenReturn(null);

    Assertions.assertThat(adapter.find(request, String.class)).isEmpty();
    Mockito.verify(mapper).toIdempotencySynchronousRedisData(request);
  }

  @Test
  void findReturnsEmptyWhenStoredValueCannotBeDeserialized() {
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString())).thenReturn("{invalid-json");

    Assertions.assertThat(adapter.find(request, String.class)).isEmpty();
  }

  @Test
  void returnsClaimedStatusStoredInRedis() {
    final IdempotencySynchronousRedisValueVo<String, Object> stored =
        IdempotencySynchronousRedisValueVo.of(IdempotencyClaimStatus.CLAIMED, request.body(), null);
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString()))
        .thenReturn(stored.serializeValue());

    Assertions.assertThat(adapter.find(request, String.class))
        .contains(
            IdempotencyResult.<String>builder()
                .idempotencyKey(request.idempotencyId())
                .value(
                    IdempotencyResultValue.<String>builder()
                        .status(IdempotencyClaimStatus.CLAIMED)
                        .result(Optional.empty())
                        .build())
                .build());
  }

  @Test
  void returnsRequestMismatchStatusStoredInRedis() {
    final IdempotencySynchronousRedisValueVo<String, Object> stored =
        IdempotencySynchronousRedisValueVo.of(
            IdempotencyClaimStatus.REQUEST_MISMATCH, request.body(), null);
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString()))
        .thenReturn(stored.serializeValue());

    Assertions.assertThat(adapter.find(request, String.class))
        .contains(
            IdempotencyResult.<String>builder()
                .idempotencyKey(request.idempotencyId())
                .value(
                    IdempotencyResultValue.<String>builder()
                        .status(IdempotencyClaimStatus.REQUEST_MISMATCH)
                        .result(Optional.empty())
                        .build())
                .build());
  }

  @Test
  void returnsRequestMismatchWhenBodyFingerprintDiffers() {
    final IdempotencySynchronousRedisValueVo<String, Object> stored =
        IdempotencySynchronousRedisValueVo.of(
            IdempotencyClaimStatus.PROCESSING, "different request body", null);
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString()))
        .thenReturn(stored.serializeValue());

    Assertions.assertThat(adapter.find(request, String.class))
        .contains(
            IdempotencyResult.<String>builder()
                .idempotencyKey(request.idempotencyId())
                .value(
                    IdempotencyResultValue.<String>builder()
                        .status(IdempotencyClaimStatus.REQUEST_MISMATCH)
                        .result(Optional.empty())
                        .build())
                .build());
  }

  @Test
  void findsCompletedResultUsingRequestedType() {
    final IdempotencySynchronousRedisValueVo<String, Map<String, Integer>> stored =
        IdempotencySynchronousRedisValueVo.of(
            IdempotencyClaimStatus.COMPLETED, request.body(), Map.of("value", 42));
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.when(valueOperations.get(ArgumentMatchers.anyString()))
        .thenReturn(stored.serializeValue());

    Assertions.assertThat(adapter.find(request, Map.class))
        .contains(
            IdempotencyResult.<Map>builder()
                .idempotencyKey(request.idempotencyId())
                .value(
                    IdempotencyResultValue.<Map>builder()
                        .status(IdempotencyClaimStatus.COMPLETED)
                        .result(Optional.of(Map.of("value", 42)))
                        .build())
                .build());
  }

  @Test
  void deleteRemovesReservationWithoutReadingItsValue() {
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    Mockito.when(stringRedisTemplate.delete(key)).thenReturn(false);

    Mockito.clearInvocations(mapper);
    adapter.delete(request);

    Mockito.verify(mapper).toIdempotencySynchronousRedisData(request);
    Mockito.verify(stringRedisTemplate).delete(key);
    Mockito.verifyNoMoreInteractions(stringRedisTemplate);
  }

  @Test
  void propagatesDeleteFailure() {
    Mockito.when(stringRedisTemplate.delete(ArgumentMatchers.anyString()))
        .thenThrow(new IllegalStateException());

    Assertions.assertThatThrownBy(() -> adapter.delete(request))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void saveMapsCompletedStatusAndResultBeforeStoring() {
    final IdempotencyTtlConfigurationVo ttlConfiguration =
        IdempotencyTtlConfigurationVoTestDataBuilder.builder()
            .build()
            .idempotencyTtlConfigurationVo();
    final String key = mapper.toIdempotencySynchronousRedisData(request).key().getRedisKey();
    Mockito.when(configuration.getTtlConfiguration()).thenReturn(ttlConfiguration);
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);

    adapter.save(request, "completed-result");

    Mockito.verify(mapper).toIdempotencySynchronousCompletedRedisData(request, "completed-result");
    final ArgumentCaptor<String> stored = ArgumentCaptor.forClass(String.class);
    Mockito.verify(valueOperations)
        .set(
            ArgumentMatchers.eq(key),
            stored.capture(),
            ArgumentMatchers.eq(ttlConfiguration.completedTtl()));
    Assertions.assertThat(stored.getValue())
        .contains("\"result\":\"completed-result\"", "\"status\":\"COMPLETED\"");
    Mockito.verifyNoMoreInteractions(valueOperations);
  }

  @Test
  void saveSkipsPersistenceWhenValueCannotBeSerialized() {
    final IdempotencyRequest<FailingSerializationResult> requestWithUnserializableBody =
        IdempotencyRequestTestDataBuilder.<FailingSerializationResult>builder()
            .body(new FailingSerializationResult())
            .build()
            .idempotencyRequest();

    adapter.save(requestWithUnserializableBody, "result");

    Mockito.verify(mapper)
        .toIdempotencySynchronousCompletedRedisData(requestWithUnserializableBody, "result");
    Mockito.verifyNoInteractions(stringRedisTemplate, valueOperations, configuration);
  }

  @Test
  void propagatesSaveFailure() {
    Mockito.when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
    Mockito.when(stringRedisTemplate.opsForValue()).thenReturn(valueOperations);
    Mockito.doThrow(new IllegalStateException())
        .when(valueOperations)
        .set(
            ArgumentMatchers.anyString(),
            ArgumentMatchers.anyString(),
            ArgumentMatchers.any(Duration.class));

    Assertions.assertThatThrownBy(() -> adapter.save(request, "result"))
        .isInstanceOf(IllegalStateException.class);
  }

  @Test
  void fingerprintsMapOrderAndSupportsNull() {
    final LinkedHashMap<String, Object> first = new LinkedHashMap<>();
    first.put("b", List.of(1, 2));
    first.put("a", "value");
    final LinkedHashMap<String, Object> second = new LinkedHashMap<>();
    second.put("a", "value");
    second.put("b", List.of(1, 2));

    Assertions.assertThat(IdempotencySynchronousRedisValueVo.fingerprintBody(first))
        .isNotEqualTo(IdempotencySynchronousRedisValueVo.fingerprintBody(second))
        .isNotEqualTo(IdempotencySynchronousRedisValueVo.fingerprintBody(null));
  }

  @Test
  void serializeValueShouldThrowWhenResultCannotBeSerialized() {
    final IdempotencySynchronousRedisValueVo<String, FailingSerializationResult> value =
        IdempotencySynchronousRedisValueVo.of(
            IdempotencyClaimStatus.COMPLETED, request.body(), new FailingSerializationResult());

    Assertions.assertThatThrownBy(value::serializeValue)
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(IdempotencyRedisMessage.UNABLE_TO_SERIALIZE_IDEMPOTENCY_VALUE_MESSAGE);
  }

  @Test
  void deserializesBodyAndResultUsingTheirDeclaredTypes() {
    final RequestBody body = new RequestBody("Ada");
    final IdempotencySynchronousRedisValueVo<RequestBody, String> original =
        IdempotencySynchronousRedisValueVo.of(IdempotencyClaimStatus.COMPLETED, body, "done");
    final IdempotencySynchronousRedisValueVo<RequestBody, String> restored =
        IdempotencySynchronousRedisValueVo.deserializeValue(
            original.serializeValue(), RequestBody.class, String.class);

    Assertions.assertThat(restored.body()).isEqualTo(body);
    Assertions.assertThat(restored.result()).isEqualTo("done");
    Assertions.assertThat(restored.bodyFingerprint()).isEqualTo(original.bodyFingerprint());
  }

  @Test
  void mapsProcessingAndCompletedValuesWithNullBody() {
    final IdempotencyRequest<String> requestWithoutBody =
        IdempotencyRequestTestDataBuilder.<String>builder().body(null).build().idempotencyRequest();
    Assertions.assertThat(
            mapper.toIdempotencySynchronousProcessingRedisData(requestWithoutBody).value())
        .isEqualTo(
            IdempotencySynchronousRedisValueVo.of(IdempotencyClaimStatus.PROCESSING, null, null));
    Assertions.assertThat(
            mapper.toIdempotencySynchronousCompletedRedisData(requestWithoutBody, "result").value())
        .isEqualTo(
            IdempotencySynchronousRedisValueVo.of(
                IdempotencyClaimStatus.COMPLETED, null, "result"));
  }

  record RequestBody(String name) {}

  public static final class FailingSerializationResult {
    public String getValue() {
      throw new IllegalStateException();
    }
  }
}
