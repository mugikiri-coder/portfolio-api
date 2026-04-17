package com.protfolio.api.demo.task;

import java.util.List;

import org.slf4j.MDC;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;


@RestController
@RequestMapping("/tasks")
public class TaskController {
    
    private final TaskRepository repository;

    public TaskController(TaskRepository repository) {
        this.repository = repository;
    }

    private Task getTaskOrThrow(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));
    }
    
    @SecurityRequirement(name = "bearerAuth")
    @PostMapping
    public ResponseEntity<TaskResponse> create(@Valid @RequestBody CreateTaskRequest request) {
        Task task = new Task(request.title());
        Task result = repository.save(task);
        return ResponseEntity
            .status(HttpStatus.CREATED)
            .body(TaskResponse.from(result));
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping
    public List<TaskResponse> findAll() {
        return repository.findAll()
            .stream()
            .map(TaskResponse::from)
            .toList();
    }

    @SecurityRequirement(name = "bearerAuth")
    @GetMapping("/{id}")
    public TaskResponse findById(@PathVariable Long id) {
        Task task = getTaskOrThrow(id);
        return TaskResponse.from(task);
    }

    @SecurityRequirement(name = "bearerAuth")
    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody PutTaskRequest request) {

        // 既存データ取得
        Task task = getTaskOrThrow(id);

        // 変更点反映
        task.setTitle(request.title());
        task.setDone(request.done());

        // DB更新
        Task result = repository.save(task);

        // レスポンス変換
        return TaskResponse.from(result);
    }
  
    @SecurityRequirement(name = "bearerAuth")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        // 既存データ取得
        Task task = getTaskOrThrow(id);

        repository.delete(task);
    }
}
