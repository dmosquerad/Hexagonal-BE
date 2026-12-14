package com.architecture.hexagonal.domain.model.vo.idempotency;

import java.time.Duration;
import lombok.Builder;

@Builder
public record IdempotencyTtlConfigurationVo(Duration processingTtl, Duration completedTtl) {}
