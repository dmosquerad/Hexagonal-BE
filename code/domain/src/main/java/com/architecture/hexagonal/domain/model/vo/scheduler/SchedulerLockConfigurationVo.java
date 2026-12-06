package com.architecture.hexagonal.domain.model.vo.scheduler;

import java.time.Duration;
import lombok.Builder;

@Builder
public record SchedulerLockConfigurationVo(
    String schedulerName, Duration lockAtMostFor, Runnable task) {}
