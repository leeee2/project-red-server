package com.project.red.buildingblock.domain;

import lombok.NonNull;

public abstract class ValueObject {
  protected static void checkRule(@NonNull BusinessRule rule) {
    if (rule.isBroken()) {
      throw new BusinessRuleViolationException(rule);
    }
  }
}
