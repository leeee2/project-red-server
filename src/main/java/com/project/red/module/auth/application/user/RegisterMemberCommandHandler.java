package com.project.red.module.auth.application.user;

import com.project.red.buildingblock.application.CommandHandler;
import com.project.red.module.auth.domain.user.Email;
import com.project.red.module.auth.domain.user.Nickname;
import com.project.red.module.auth.domain.user.Password;
import com.project.red.module.auth.domain.user.PasswordEncoder;
import com.project.red.module.auth.domain.user.User;
import com.project.red.module.auth.domain.user.UserRepository;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
class RegisterMemberCommandHandler
    implements CommandHandler<RegisterMemberCommand, RegisterMemberResult> {
  private final UserRepository userRepository;
  private final PasswordEncoder passwordEncoder;

  @Override
  @Transactional
  public RegisterMemberResult handle(@NonNull RegisterMemberCommand command) {
    var email = Email.of(command.email());
    var nickname = Nickname.of(command.nickname());
    var password = Password.of(command.password());

    var user =
        User.registerMember(
            email, passwordEncoder.encode(password), nickname, userRepository::existsByEmail);

    userRepository.save(user);

    return new RegisterMemberResult(user.getId());
  }
}
