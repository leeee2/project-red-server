package com.project.red.buildingblock.domain;

import lombok.Getter;
import lombok.NonNull;

@Getter
public final class BusinessRuleViolationException extends RuntimeException {
  private final String problemType;

  public BusinessRuleViolationException(@NonNull BusinessRule rule) {
    super(rule.getMessage());

    this.problemType = rule.getProblemType();
  }
}
