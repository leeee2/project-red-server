package com.project.red.module.auth.application.user;

import com.project.red.buildingblock.application.Result;
import com.project.red.module.auth.domain.user.UserId;
import lombok.NonNull;

public record RegisterMemberResult(@NonNull UserId userId) implements Result {}
