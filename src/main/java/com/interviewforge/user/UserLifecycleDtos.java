package com.interviewforge.user;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public final class UserLifecycleDtos {
    private UserLifecycleDtos() { }
    public record DeleteAccountRequest(@NotBlank @Size(max = 72) String passwordConfirmation) { }
}
