package com.project.red.module.auth.application.user;

import com.project.red.buildingblock.application.CommandHandler;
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
    var user =
        User.registerMember(
            command.email(),
            command.password(),
            command.nickname(),
            passwordEncoder,
            userRepository::existsByEmail);

    userRepository.save(user);

    return new RegisterMemberResult(user.getId());
  }
}
