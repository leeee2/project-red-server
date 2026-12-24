package com.project.red.module.auth.api.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

record RegisterMemberRequest(
    @NotNull(message = "an email address is required")
        @Email(
            regexp = "^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$",
            message = "an email address must look like name@example.com")
        String email,
    @NotNull(message = "a password is required")
        @Pattern(
            regexp = "^(?=.*\\p{L})(?=.*\\p{Nd}).{8,}$",
            message = "a password must be at least 8 characters and mix letters and digits")
        String password,
    @NotBlank(message = "a nickname is required")
        @Size(max = 20, message = "a nickname must be at most {max} characters")
        String nickname) {}
