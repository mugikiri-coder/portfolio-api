package com.protfolio.api.demo.user;

import jakarta.validation.constraints.NotBlank;

public record RegisterUserRequest(
    @NotBlank(message = "must not be blank")
    String email, 
    String password) {
}
