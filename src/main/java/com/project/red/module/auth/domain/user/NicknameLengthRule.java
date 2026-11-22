package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.BusinessRule;
import lombok.NonNull;

record NicknameLengthRule(@NonNull String value) implements BusinessRule {
  private static final int MAX_LENGTH = 20;

  @Override
  public boolean isBroken() {
    return value.isBlank() || value.length() > MAX_LENGTH;
  }

  @Override
  public String getMessage() {
    return "a nickname must not be blank and must be at most %d characters".formatted(MAX_LENGTH);
  }
}
