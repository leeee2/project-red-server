package com.project.red.module.auth.domain.user;

public interface PasswordEncoder {
  EncodedPassword encode(Password password);
}
