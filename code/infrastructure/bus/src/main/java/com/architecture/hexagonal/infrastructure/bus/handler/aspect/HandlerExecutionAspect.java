package com.architecture.hexagonal.infrastructure.bus.handler.aspect;

import com.architecture.hexagonal.infrastructure.bus.handler.context.HandlerExecutionContext;
import com.architecture.hexagonal.infrastructure.bus.handler.decorator.HandlerExecutionDecorator;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.aop.support.AopUtils;
import org.springframework.beans.factory.config.BeanDefinition;
import org.springframework.context.annotation.Role;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Role(BeanDefinition.ROLE_INFRASTRUCTURE)
@RequiredArgsConstructor
public class HandlerExecutionAspect {

  private final HandlerExecutionDecorator handlerExecutionDecorator;

  @Around(
      "HandlerExecutionPointcuts.applicationUseCase() && "
          + "HandlerExecutionPointcuts.useCaseOperation()")
  public Object execute(final ProceedingJoinPoint joinPoint) {
    final Object[] arguments = joinPoint.getArgs();
    final Optional<Object> message =
        arguments.length == 0 ? Optional.empty() : Optional.of(arguments[0]);
    return handlerExecutionDecorator.decorate(
        new HandlerExecutionContext<>(
            AopUtils.getTargetClass(joinPoint.getTarget()).getSimpleName(),
            message,
            () -> proceed(joinPoint)));
  }

  private Object proceed(final ProceedingJoinPoint joinPoint) {
    try {
      return joinPoint.proceed();
    } catch (final RuntimeException | Error exception) {
      throw exception;
    } catch (final Throwable exception) {
      throw new IllegalStateException(exception);
    }
  }
}
