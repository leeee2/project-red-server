package com.project.red.buildingblock.domain;

import lombok.Getter;
import lombok.NonNull;

@Getter
public final class BusinessRuleViolationException extends RuntimeException {
  private final String code;

  public BusinessRuleViolationException(@NonNull BusinessRule rule) {
    super(rule.getMessage());

    this.code = rule.getCode();
  }
}
