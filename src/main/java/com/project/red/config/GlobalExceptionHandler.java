package com.project.red.config;

import static java.util.stream.Collectors.joining;

import com.project.red.buildingblock.domain.BusinessRuleViolationException;
import java.net.URI;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
@Order(Ordered.HIGHEST_PRECEDENCE)
final class GlobalExceptionHandler {
  private static final String TYPE_BASE = "https://project-red.com/problems/";
  private static final String VALIDATION_FAILED = "validation-failed";

  @ExceptionHandler(BusinessRuleViolationException.class)
  ProblemDetail handleBusinessRuleViolation(BusinessRuleViolationException exception) {
    return problem(HttpStatus.CONFLICT, exception.getMessage(), exception.getProblemType());
  }

  @ExceptionHandler(MethodArgumentNotValidException.class)
  ProblemDetail handleMethodArgumentNotValid(MethodArgumentNotValidException exception) {
    var problem =
        problem(
            HttpStatus.UNPROCESSABLE_CONTENT, "the request has invalid fields", VALIDATION_FAILED);

    problem.setProperty("errors", invalidFields(exception));

    return problem;
  }

  private static ProblemDetail problem(HttpStatus status, String detail, String problemType) {
    var problem = ProblemDetail.forStatusAndDetail(status, detail);

    problem.setType(URI.create(TYPE_BASE + problemType));
    problem.setTitle(titleOf(problemType));

    return problem;
  }

  private static String titleOf(String problemType) {
    return Arrays.stream(problemType.split("-"))
        .map(word -> Character.toUpperCase(word.charAt(0)) + word.substring(1))
        .collect(joining(" "));
  }

  private static List<InvalidField> invalidFields(MethodArgumentNotValidException exception) {
    return exception.getFieldErrors().stream()
        .map(error -> new InvalidField("#/" + error.getField(), error.getDefaultMessage()))
        .sorted(Comparator.comparing(InvalidField::pointer).thenComparing(InvalidField::detail))
        .toList();
  }

  private record InvalidField(String pointer, String detail) {}
}
