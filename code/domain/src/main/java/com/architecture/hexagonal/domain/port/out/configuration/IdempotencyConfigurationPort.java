package com.architecture.hexagonal.domain.port.out.configuration;

import com.architecture.hexagonal.domain.model.vo.idempotency.IdempotencyTtlConfigurationVo;

public interface IdempotencyConfigurationPort {

  IdempotencyTtlConfigurationVo getTtlConfiguration();
}
