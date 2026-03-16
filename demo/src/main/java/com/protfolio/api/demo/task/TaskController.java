package com.protfolio.api.demo.task;

import java.util.List;

import  org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }
    
    @PostMapping
    public Task create(@RequestBody CreateTaskRequest request) {
        Task task = new Task(request.title());
        return repository.save(task);
    }

    @GetMapping
    public List<TaskResponse> select() {
        return repository.findAll()
            .stream()
            .map(TaskResponse::from)
            .toList();
    }
}
