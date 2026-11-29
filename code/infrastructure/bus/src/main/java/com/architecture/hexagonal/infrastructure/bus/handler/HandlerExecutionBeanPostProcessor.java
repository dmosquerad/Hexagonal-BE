package com.architecture.hexagonal.infrastructure.bus.handler;

import com.architecture.hexagonal.application.port.in.command.CommandHandler;
import com.architecture.hexagonal.application.port.in.query.QueryHandler;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.Optional;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.config.BeanPostProcessor;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
public class HandlerExecutionBeanPostProcessor implements BeanPostProcessor {

  private final HandlerExecutionDecorator handlerExecutionDecorator;

  @Override
  public Object postProcessAfterInitialization(final Object bean, final String beanName) {
    final Class<?> handlerType = bean.getClass();
    if (!isHandler(handlerType)) {
      return bean;
    }

    final Class<?>[] interfaces = handlerType.getInterfaces();

    if (interfaces.length == 0) {
      throw new IllegalStateException(
          "Application handlers must implement an interface: " + handlerType.getName());
    }

    final InvocationHandler decorator =
                (proxy, method, arguments) -> invoke(handlerType, bean, method, arguments);

    return Proxy.newProxyInstance(
                handlerType.getClassLoader(),
                interfaces,
                decorator);
  }

  private boolean isHandler(final Class<?> type) {
    return CommandHandler.class.isAssignableFrom(type) || QueryHandler.class.isAssignableFrom(type);
  }

  private Object invoke(
      final Class<?> handlerType,
      final Object handler,
      final Method method,
      final Object[] arguments) {
    if (!method.getName().equals("handle")) {
      return invokeTarget(handler, method, arguments);
    }

    final Supplier<Object> execution = () -> invokeTarget(handler, method, arguments);
    final int parameterCount = method.getParameterCount();
    if (parameterCount > 1) {
      throw new IllegalStateException("Handler method must have at most one parameter: " + method);
    }

    if (parameterCount == 1) {
      return handlerExecutionDecorator.decorate(
              HandlerExecutionContext.builder()
                      .handlerType(handlerType)
                      .message(Optional.of(arguments[0]))
                      .execution(execution)
                      .build());
    }

    return handlerExecutionDecorator.decorate(
        HandlerExecutionContext.builder()
            .handlerType(handlerType)
            .message(Optional.empty())
            .execution(execution)
            .build());
  }

  private Object invokeTarget(final Object target, final Method method, final Object[] arguments) {
    try {
        return method.invoke(target, arguments);
    } catch (final InvocationTargetException exception) {
        throw propagate(exception.getCause());
    } catch (final IllegalAccessException exception) {
        throw new IllegalStateException(exception);
    }
  }

  private RuntimeException propagate(final Throwable cause) {
    if (cause instanceof Error error) {
      throw error;
    }

    return cause instanceof RuntimeException runtimeException
        ? runtimeException
        : new IllegalStateException(cause);
  }
}
