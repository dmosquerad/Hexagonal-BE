package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.config;

import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Role;
import org.springframework.scheduling.annotation.EnableScheduling;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@EnableScheduling
public class SchedulerConfig {}
