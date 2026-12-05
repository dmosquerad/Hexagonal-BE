package com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.config;

import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.context.annotation.ComponentScan;

@EnableAutoConfiguration
@ComponentScan(
    basePackages =
        "com.architecture.hexagonal.infrastructure.inbound.job.scheduled.inbox.adapter")
public class TestApplication {

}
