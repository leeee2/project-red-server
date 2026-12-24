package com.project.red.module.auth.domain.user;

@FunctionalInterface
public interface EmailDuplicationChecker {
  boolean isDuplicated(String email);
}
