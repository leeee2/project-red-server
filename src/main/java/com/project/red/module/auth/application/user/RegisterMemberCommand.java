package com.project.red.module.auth.application.user;

import com.project.red.buildingblock.application.Command;
import lombok.NonNull;

public record RegisterMemberCommand(
    @NonNull String email, @NonNull String password, @NonNull String nickname) implements Command {}
