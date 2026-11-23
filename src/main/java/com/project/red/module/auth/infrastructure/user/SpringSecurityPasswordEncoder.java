package com.project.red.module.auth.infrastructure.user;

import com.project.red.module.auth.domain.user.EncodedPassword;
import com.project.red.module.auth.domain.user.Password;
import com.project.red.module.auth.domain.user.PasswordEncoder;
import lombok.NonNull;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.stereotype.Component;

@Component
class SpringSecurityPasswordEncoder implements PasswordEncoder {
  private final org.springframework.security.crypto.password.PasswordEncoder delegate =
      PasswordEncoderFactories.createDelegatingPasswordEncoder();

  @Override
  public EncodedPassword encode(@NonNull Password password) {
    return EncodedPassword.of(delegate.encode(password.getValue()));
  }
}
