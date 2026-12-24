package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.BusinessRule;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
final class EmailUniquenessRule implements BusinessRule {
  @NonNull private final String email;
  @NonNull private final EmailDuplicationChecker checker;

  @Override
  public boolean isBroken() {
    return checker.isDuplicated(email);
  }

  @Override
  public String getProblemType() {
    return "email-duplicated";
  }

  @Override
  public String getMessage() {
    return "that email address is already in use";
  }
}
