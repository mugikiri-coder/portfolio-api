package com.protfolio.api.demo.task;

import jakarta.validation.constraints.NotBlank;

public record PutTaskRequest(
    @NotBlank
    String title,
    boolean done
) {

}
