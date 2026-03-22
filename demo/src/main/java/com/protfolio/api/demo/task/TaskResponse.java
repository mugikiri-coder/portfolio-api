package com.protfolio.api.demo.task;

public record TaskResponse(
    Long id,
    String title,
    boolean done
) {
    public static TaskResponse from(Task task) {
        return new TaskResponse(
            task.getId(), 
            task.getTitle(), 
            task.isDone());
    }
}
