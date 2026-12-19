package com.architecture.hexagonal.infrastructure.outbound.database.redis.adapter.idempotency;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyRequestTestDataBuilder;
import com.architecture.hexagonal.domain.databuilder.model.vo.idempotency.IdempotencyTtlConfigurationVoTestDataBuilder;
import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyRequest;
import com.architecture.hexagonal.domain.port.out.configuration.IdempotencyConfigurationPort;
import com.architecture.hexagonal.infrastructure.outbound.database.redis.mapper.idempotency.IdempotencySynchronousRedisMapper;
import java.time.Duration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

@ExtendWith(MockitoExtension.class)
class IdempotencySynchronousRepositoryRedisAdapterImplTest {

  @Mock private StringRedisTemplate redisTemplate;
  @Mock private ValueOperations<String, String> values;
  @Mock private IdempotencyConfigurationPort configuration;

  private IdempotencySynchronousRepositoryRedisAdapterImpl adapter;
  private IdempotencyRequest<String> request;

  @BeforeEach
  void setUp() {
    adapter =
        new IdempotencySynchronousRepositoryRedisAdapterImpl(
            Mappers.getMapper(IdempotencySynchronousRedisMapper.class),
            redisTemplate,
            configuration);
    request = IdempotencyRequestTestDataBuilder.builder().build().idempotencyRequest();
  }

  @Test
  void failsWithoutRetryWhenExistingReservationDisappearsBeforeReading() {
    mockClaimDependencies();
    when(values.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(false);
    when(values.get(anyString())).thenReturn(null);

    assertThatThrownBy(() -> adapter.claim(request))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Redis idempotency reservation no longer exists");
    verify(values).setIfAbsent(anyString(), anyString(), any(Duration.class));
  }

  @Test
  void rejectsMissingRedisResponse() {
    mockClaimDependencies();
    when(values.setIfAbsent(anyString(), anyString(), any(Duration.class))).thenReturn(null);

    assertThatThrownBy(() -> adapter.claim(request))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage(IdempotencyRedisSupport.CLAIM_RESULT_MISSING_MESSAGE);
  }

  @Test
  void rejectsMissingReleaseResponse() {
    when(redisTemplate.delete(anyString())).thenReturn(null);

    assertThatThrownBy(() -> adapter.release(request))
        .isInstanceOf(IllegalStateException.class)
        .hasMessage("Redis did not return an idempotency release result");
  }

  private void mockClaimDependencies() {
    when(redisTemplate.opsForValue()).thenReturn(values);
    when(configuration.getTtlConfiguration())
        .thenReturn(
            IdempotencyTtlConfigurationVoTestDataBuilder.builder()
                .build()
                .idempotencyTtlConfigurationVo());
  }
}
