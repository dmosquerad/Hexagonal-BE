package com.architecture.hexagonal.domain.port.out.repository.scheduler;

import com.architecture.hexagonal.domain.model.vo.scheduler.SchedulerLockConfigurationVo;

public interface SchedulerLockPort {

  void executeWithLock(SchedulerLockConfigurationVo lockConfiguration);
}
