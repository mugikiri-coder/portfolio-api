package com.protfolio.api.demo.task;

import jakarta.validation.constraints.NotBlank;

public record CreateTaskRequest(
    @NotBlank(message = "title is required.")
    String title
) {

}
