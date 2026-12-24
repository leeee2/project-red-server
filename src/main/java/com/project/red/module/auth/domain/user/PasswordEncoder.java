package com.project.red.module.auth.domain.user;

public interface PasswordEncoder {
  String encode(String rawPassword);
}
