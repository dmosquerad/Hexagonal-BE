package com.architecture.hexagonal.infrastructure.bus.handler.aspect;

import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;

@Aspect
public class HandlerExecutionPointcuts {

  @Pointcut("@within(com.architecture.hexagonal.domain.annotation.ApplicationUseCase)")
  public void applicationUseCase() {}

  @Pointcut(
      "execution(* java.util.function.Function+.apply(..)) || "
          + "execution(* java.util.function.Supplier+.get()) || "
          + "execution(* *..execute(..)) || execution(* *..query(..))")
  public void useCaseOperation() {}
}
