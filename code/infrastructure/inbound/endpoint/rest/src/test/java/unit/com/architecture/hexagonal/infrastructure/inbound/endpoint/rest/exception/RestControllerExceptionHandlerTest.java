package com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.exception;

import com.architecture.hexagonal.contract.inbound.endpoint.rest.user.server.dto.ResponseErrorDto;
import com.architecture.hexagonal.domain.databuilder.model.vo.time.TestTime;
import com.architecture.hexagonal.domain.exception.IdempotencyRequestConflictException;
import com.architecture.hexagonal.infrastructure.inbound.endpoint.rest.databuilder.dto.ResponseErrorDtoTestDataBuilder;
import jakarta.validation.ConstraintViolationException;
import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.Set;
import org.assertj.core.api.AssertionsForClassTypes;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mockito;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;

@ExtendWith(MockitoExtension.class)
class RestControllerExceptionHandlerTest {

  @Spy private Clock clock = TestTime.FIXED_CLOCK;
  private RestControllerExceptionHandler restControllerExceptionHandler;

  @BeforeEach
  void setUp() {
    restControllerExceptionHandler = new RestControllerExceptionHandler(clock);
  }

  @Test
  void createResponseEntityShouldReturnResponseEntityWhenProblemDetailProvided() {
    final ResponseErrorDto responseErrorDto =
        ResponseErrorDtoTestDataBuilder.builder().build().responseErrorDto();

    final ResponseEntity<Object> responseExpected =
        new ResponseEntity<>(responseErrorDto, new HttpHeaders(), responseErrorDto.getStatus());

    final ProblemDetail problemDetail = ProblemDetail.forStatus(responseErrorDto.getStatus());
    problemDetail.setDetail(responseErrorDto.getDetail());

    final ResponseEntity<Object> response =
        restControllerExceptionHandler.createResponseEntity(
            problemDetail,
            new HttpHeaders(),
            HttpStatusCode.valueOf(responseErrorDto.getStatus()),
            null);

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(clock).instant();
  }

  @Test
  void handleConstraintViolationExceptionShouldReturn400() {
    final ConstraintViolationException ex =
        new ConstraintViolationException("constraint violated", Set.of());

    final ResponseEntity<Object> response =
        restControllerExceptionHandler.handleConstraintViolationException(ex, null);

    final ResponseErrorDto expected =
        ResponseErrorDtoTestDataBuilder.builder()
            .status(HttpStatus.BAD_REQUEST.value())
            .title(HttpStatus.BAD_REQUEST.getReasonPhrase())
            .detail(ex.getMessage())
            .date(OffsetDateTime.now(TestTime.FIXED_CLOCK))
            .build()
            .responseErrorDto();

    final ResponseEntity<Object> responseExpected =
        new ResponseEntity<>(expected, new HttpHeaders(), expected.getStatus());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(clock).instant();
  }

  @Test
  void handleIdempotencyRequestConflictExceptionShouldReturn409() {
    final IdempotencyRequestConflictException ex =
        new IdempotencyRequestConflictException("Idempotency key conflict");

    final ResponseEntity<Object> response =
        restControllerExceptionHandler.handleIdempotencyRequestConflictException(ex, null);

    final ResponseErrorDto expected =
        ResponseErrorDtoTestDataBuilder.builder()
            .status(HttpStatus.CONFLICT.value())
            .title(HttpStatus.CONFLICT.getReasonPhrase())
            .detail(ex.getMessage())
            .date(OffsetDateTime.now(TestTime.FIXED_CLOCK))
            .build()
            .responseErrorDto();

    AssertionsForClassTypes.assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    AssertionsForClassTypes.assertThat(response.getBody())
        .usingRecursiveComparison()
        .isEqualTo(expected);
    Mockito.verify(clock).instant();
  }

  @Test
  void handleNonControlledExceptionShouldReturn500() {
    final RuntimeException ex = new RuntimeException("unexpected error");

    final ResponseEntity<Object> response =
        restControllerExceptionHandler.handleNonControlledException(ex, null);

    final ResponseErrorDto expected =
        ResponseErrorDtoTestDataBuilder.builder()
            .status(HttpStatus.INTERNAL_SERVER_ERROR.value())
            .title(HttpStatus.INTERNAL_SERVER_ERROR.getReasonPhrase())
            .detail(ex.getMessage())
            .date(OffsetDateTime.now(TestTime.FIXED_CLOCK))
            .build()
            .responseErrorDto();

    final ResponseEntity<Object> responseExpected =
        new ResponseEntity<>(expected, new HttpHeaders(), expected.getStatus());

    AssertionsForClassTypes.assertThat(response)
        .usingRecursiveComparison()
        .isEqualTo(responseExpected);

    Mockito.verify(clock).instant();
  }
}
