package com.project.red.module.auth.domain.user;

@FunctionalInterface
public interface PasswordEncoder {
  String encode(String rawPassword);
}
