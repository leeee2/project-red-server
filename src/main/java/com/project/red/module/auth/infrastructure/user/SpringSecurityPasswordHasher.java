package com.project.red.module.auth.infrastructure.user;

import com.project.red.module.auth.domain.user.PasswordHasher;
import lombok.NonNull;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
final class SpringSecurityPasswordHasher implements PasswordHasher {
  private final PasswordEncoder delegate =
      PasswordEncoderFactories.createDelegatingPasswordEncoder();

  @Override
  public String hash(@NonNull String rawPassword) {
    return delegate.encode(rawPassword);
  }
}
