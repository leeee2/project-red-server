package com.project.red.module.auth.domain.user;

@FunctionalInterface
public interface PasswordHasher {
  String hash(String rawPassword);
}
