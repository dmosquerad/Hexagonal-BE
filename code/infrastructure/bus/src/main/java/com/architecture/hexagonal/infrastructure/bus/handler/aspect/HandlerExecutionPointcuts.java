package com.architecture.hexagonal.infrastructure.bus.handler.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class HandlerExecutionPointcuts {

  @Pointcut(
      "@within(org.springframework.stereotype.Component) && "
          + "within(com.architecture.hexagonal.application.usecase..*)")
  public void applicationUseCase() {}

  @Pointcut(
      "execution(* java.util.function.Function+.apply(..)) || "
          + "execution(* java.util.function.Supplier+.get()) || "
          + "execution(* *..execute(..)) || execution(* *..query(..))")
  public void useCaseOperation() {}
}
