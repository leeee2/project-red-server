package com.project.red.module.auth.api.user;

import com.project.red.buildingblock.application.CommandHandler;
import com.project.red.module.auth.application.user.RegisterMemberCommand;
import com.project.red.module.auth.application.user.RegisterMemberResult;
import jakarta.validation.Valid;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
class RegisterMemberController {
  private final CommandHandler<RegisterMemberCommand, RegisterMemberResult> registerMemberHandler;

  @PostMapping("/api/signup")
  @ResponseStatus(HttpStatus.CREATED)
  RegisterMemberResponse signUp(@Valid @RequestBody @NonNull RegisterMemberRequest request) {
    var result =
        registerMemberHandler.handle(
            new RegisterMemberCommand(request.email(), request.password(), request.nickname()));

    return new RegisterMemberResponse(result.userId().getValue());
  }
}
