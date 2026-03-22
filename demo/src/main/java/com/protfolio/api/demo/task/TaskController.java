package com.protfolio.api.demo.task;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import jakarta.validation.Valid;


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

    @GetMapping("/{id}")
    public TaskResponse selectById(@PathVariable Long id) {
        Task task = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));
        return TaskResponse.from(task);
    }

    @PutMapping("/{id}")
    public TaskResponse update(@PathVariable Long id, @Valid @RequestBody PutTaskRequest request) {

        // 既存データ取得
        Task task = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));

        // 変更点反映
        task.setTitle(request.title());
        task.setDone(request.done());

        // DB更新
        Task result = repository.save(task);

        // レスポンス変換
        return TaskResponse.from(result);
    }
  
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        // 既存データ取得
        Task task = repository.findById(id)
            .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"Task not found"));

        repository.delete(task);
    }
}
