package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.BusinessRule;
import lombok.NonNull;

record PasswordStrengthRule(@NonNull String value) implements BusinessRule {
  private static final int MIN_LENGTH = 8;

  @Override
  public boolean isBroken() {
    return value.length() < MIN_LENGTH
        || value.chars().noneMatch(Character::isLetter)
        || value.chars().noneMatch(Character::isDigit);
  }

  @Override
  public String getMessage() {
    return "a password must be at least %d characters and mix letters and digits"
        .formatted(MIN_LENGTH);
  }
}
