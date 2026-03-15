package com.protfolio.api.demo.task;

import  org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }
    
    @PostMapping
    public Tasks create(@RequestBody CreateTaskRequest request) {
        Tasks task = new Tasks(request.title());
        return repository.save(task);
    }
}
