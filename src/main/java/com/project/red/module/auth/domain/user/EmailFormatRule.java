package com.project.red.module.auth.domain.user;

import com.project.red.buildingblock.domain.BusinessRule;
import java.util.regex.Pattern;
import lombok.NonNull;

record EmailFormatRule(@NonNull String value) implements BusinessRule {
  private static final Pattern FORMAT = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

  @Override
  public boolean isBroken() {
    return !FORMAT.matcher(value).matches();
  }

  @Override
  public String getMessage() {
    return "an email address must look like name@example.com";
  }
}
