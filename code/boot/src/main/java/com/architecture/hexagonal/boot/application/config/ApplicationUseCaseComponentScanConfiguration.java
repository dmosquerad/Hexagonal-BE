package com.architecture.hexagonal.boot.application.config;

import com.architecture.hexagonal.domain.annotation.ApplicationUseCase;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Role;

@Configuration
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@ComponentScan(
    basePackages = ApplicationUseCaseComponentScanConfiguration.APPLICATION_BASE_PACKAGE,
    useDefaultFilters = false,
    includeFilters =
        @ComponentScan.Filter(type = FilterType.ANNOTATION, classes = ApplicationUseCase.class))
public class ApplicationUseCaseComponentScanConfiguration {
  public static final String APPLICATION_BASE_PACKAGE =
      "com.architecture.hexagonal.application.usecase";
}
