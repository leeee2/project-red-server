package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.BusinessRule;
import lombok.NonNull;

record EmailUniquenessRule(@NonNull String email, @NonNull EmailDuplicationChecker checker)
    implements BusinessRule {
  @Override
  public boolean isBroken() {
    return checker.isDuplicated(email);
  }

  @Override
  public String getCode() {
    return "EMAIL_DUPLICATED";
  }

  @Override
  public String getMessage() {
    return "that email address is already in use";
  }
}
