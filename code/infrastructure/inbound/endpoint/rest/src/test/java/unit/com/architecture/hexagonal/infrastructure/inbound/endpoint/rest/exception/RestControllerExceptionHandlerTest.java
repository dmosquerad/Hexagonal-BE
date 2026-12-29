package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.exception;

import com.architecture.hexagonal.application.exception.IdempotencyInProgressException;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestConflictException;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestMismatchException;
import com.architecture.hexagonal.domain.exception.InvalidIdempotencyStatusException;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestHeaderNames;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.constant.RestProblemDetailTypes;
import io.micrometer.tracing.Span;
import io.micrometer.tracing.TraceContext;
import io.micrometer.tracing.Tracer;
import jakarta.validation.ConstraintViolationException;
import java.net.URI;
import java.util.Set;
import java.util.UUID;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.mockito.Mockito;
import org.springframework.beans.factory.support.StaticListableBeanFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.ServletWebRequest;

class RestControllerExceptionHandlerTest {

  private final RestControllerExceptionHandler handler =
      new RestControllerExceptionHandler(
          new StaticListableBeanFactory().getBeanProvider(Tracer.class));

  @ParameterizedTest
  @EnumSource(
      value = HttpStatus.class,
      names = {"CONFLICT", "BAD_GATEWAY"})
  void handleRestApiExceptionShouldUseTheSpecifiedStatusAndDetail(final HttpStatus status) {
    final RestApiException exception = new RestApiException(status, "Safe error detail");

    final ResponseEntity<Object> response = handler.handleRestApiException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode()).isEqualTo(status);
    assertProblemDetail(response, status, "Safe error detail");
  }

  @Test
  void handleConstraintViolationExceptionShouldReturnProblemDetail() {
    final ConstraintViolationException exception =
        new ConstraintViolationException("constraint violated", Set.of());

    final ResponseEntity<Object> response =
        handler.handleConstraintViolationException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    assertProblemDetail(response, HttpStatus.BAD_REQUEST, exception.getMessage());
  }

  @Test
  void handleIdempotencyRequestConflictExceptionShouldReturnProblemDetail() {
    final IdempotencyRequestConflictException exception =
        new IdempotencyRequestConflictException("Idempotency key conflict");

    final ResponseEntity<Object> response =
        handler.handleIdempotencyRequestConflictException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertProblemDetail(response, HttpStatus.CONFLICT, exception.getMessage());
  }

  @Test
  void handleIdempotencyInProgressExceptionShouldReturnConflict() {
    final IdempotencyInProgressException exception =
        new IdempotencyInProgressException(
            UUID.randomUUID(), "Idempotency operation is in progress: ");

    final ResponseEntity<Object> response =
        handler.handleIdempotencyInProgressException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    assertProblemDetail(response, HttpStatus.CONFLICT, exception.getMessage());
  }

  @Test
  void handleInvalidIdempotencyStatusExceptionShouldReturnUnprocessableEntity() {
    final InvalidIdempotencyStatusException exception =
        new InvalidIdempotencyStatusException("Invalid idempotency status");

    final ResponseEntity<Object> response =
        handler.handleInvalidIdempotencyStatusException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode())
        .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    assertProblemDetail(response, HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage());
  }

  @Test
  void handleIdempotencyRequestMismatchShouldReturnUnprocessableEntity() {
    final IdempotencyRequestMismatchException exception =
        new IdempotencyRequestMismatchException("Different request body");
    final ResponseEntity<Object> response = handler.handleDomainException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode())
        .isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    assertProblemDetail(response, HttpStatus.UNPROCESSABLE_ENTITY, exception.getMessage());
  }

  @Test
  void handleNonControlledExceptionShouldReturnProblemDetail() {
    final RuntimeException exception = new RuntimeException("unexpected error");

    final ResponseEntity<Object> response = handler.handleNonControlledException(exception, null);

    AssertionsForClassTypes.assertThat(response.getStatusCode())
        .isEqualTo(HttpStatus.INTERNAL_SERVER_ERROR);
    assertProblemDetail(response, HttpStatus.INTERNAL_SERVER_ERROR, exception.getMessage());
  }

  @Test
  void createResponseEntityShouldPreserveExistingProblemTypeAndHeaders() {
    final ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
    final URI type = URI.create("https://example.com/problems/invalid-request");
    problem.setType(type);
    final HttpHeaders headers = new HttpHeaders();
    headers.add("X-Test", "value");
    final ServletWebRequest request =
        new ServletWebRequest(new MockHttpServletRequest("GET", "/api/users"));

    final ResponseEntity<Object> response =
        handler.createResponseEntity(problem, headers, HttpStatus.BAD_REQUEST, request);

    AssertionsForClassTypes.assertThat(problem.getType()).isEqualTo(type);
    AssertionsForClassTypes.assertThat(problem.getInstance()).isEqualTo(URI.create("/api/users"));
    AssertionsForClassTypes.assertThat(response.getHeaders().getFirst("X-Test")).isEqualTo("value");
  }

  @Test
  void createResponseEntityShouldIncludeCurrentTraceId() {
    final Tracer tracer = Mockito.mock(Tracer.class);
    final Span span = Mockito.mock(Span.class);
    final TraceContext context = Mockito.mock(TraceContext.class);
    Mockito.when(tracer.currentSpan()).thenReturn(span);
    Mockito.when(span.context()).thenReturn(context);
    Mockito.when(context.traceId()).thenReturn("4bf92f3577b34da6a3ce929d0e0e4736");
    final StaticListableBeanFactory beans = new StaticListableBeanFactory();
    beans.addBean("tracer", tracer);
    final RestControllerExceptionHandler tracedHandler =
        new RestControllerExceptionHandler(beans.getBeanProvider(Tracer.class));
    final ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

    final HttpHeaders headers = new HttpHeaders();
    headers.add("X-Test", "value");
    final ResponseEntity<Object> response =
        tracedHandler.createResponseEntity(
            problem, HttpHeaders.readOnlyHttpHeaders(headers), HttpStatus.BAD_REQUEST, null);

    AssertionsForClassTypes.assertThat(problem.getProperties()).isNull();
    AssertionsForClassTypes.assertThat(
            response.getHeaders().getFirst(RestHeaderNames.TRACE_ID_HEADER))
        .isEqualTo("4bf92f3577b34da6a3ce929d0e0e4736");
    AssertionsForClassTypes.assertThat(response.getHeaders().getFirst("X-Test")).isEqualTo("value");
  }

  @Test
  void createResponseEntityShouldOmitTraceIdWhenNoSpanIsActive() {
    final Tracer tracer = Mockito.mock(Tracer.class);
    final StaticListableBeanFactory beans = new StaticListableBeanFactory();
    beans.addBean("tracer", tracer);
    final RestControllerExceptionHandler tracedHandler =
        new RestControllerExceptionHandler(beans.getBeanProvider(Tracer.class));
    final ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);

    final ResponseEntity<Object> response =
        tracedHandler.createResponseEntity(
            problem, new HttpHeaders(), HttpStatus.BAD_REQUEST, null);

    AssertionsForClassTypes.assertThat(problem.getProperties()).isNull();
    AssertionsForClassTypes.assertThat(
            response.getHeaders().getFirst(RestHeaderNames.TRACE_ID_HEADER))
        .isNull();
  }

  private void assertProblemDetail(
      final ResponseEntity<Object> response, final HttpStatus status, final String detail) {
    final ProblemDetail expected = ProblemDetail.forStatusAndDetail(status, detail);
    expected.setType(RestProblemDetailTypes.ABOUT_BLANK);
    AssertionsForClassTypes.assertThat(response.getBody()).isEqualTo(expected);
  }
}
