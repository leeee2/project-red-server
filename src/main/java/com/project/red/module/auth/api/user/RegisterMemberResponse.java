package com.project.red.module.auth.api.user;

import java.util.UUID;
import lombok.NonNull;

record RegisterMemberResponse(@NonNull UUID userId) {}
