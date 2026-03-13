package com.protfolio.api.demo.task;

import  org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    public Task create(@RequestBody CreateTaskRequest request) {
        Task task = new Task(request.title());
        return repository.save(task);
    }
}
