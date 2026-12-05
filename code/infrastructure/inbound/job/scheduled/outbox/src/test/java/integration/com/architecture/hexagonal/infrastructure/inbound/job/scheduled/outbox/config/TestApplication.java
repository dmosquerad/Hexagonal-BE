package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@EnableAutoConfiguration
@ComponentScan(
    basePackages =
        "com.architecture.hexagonal.infrastructure.inbound.job.scheduled.outbox.adapter")
public class TestApplication {

}