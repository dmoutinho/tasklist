package io.tasklist.controller;

import io.tasklist.dto.PageResponse;
import io.tasklist.dto.TaskInput;
import io.tasklist.dto.TaskPatch;
import io.tasklist.dto.TaskResponse;
import io.tasklist.model.TaskPriority;
import io.tasklist.model.TaskStatus;
import io.tasklist.service.TaskService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.OffsetDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/tasklists/{tasklistId}/tasks")
@RequiredArgsConstructor
public class TaskController {

    private final TaskService service;

    @GetMapping
    public PageResponse<TaskResponse> listTasks(
        @PathVariable UUID tasklistId,
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit,
        @RequestParam(required = false) TaskStatus status,
        @RequestParam(required = false) TaskPriority priority,
        @RequestParam(required = false) String tag,
        @RequestParam(name = "due_before", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime dueBefore,
        @RequestParam(name = "due_after", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) OffsetDateTime dueAfter,
        @RequestParam(required = false) String search
    ) {
        return service.listTasks(tasklistId, page, limit, status, priority, tag, dueBefore, dueAfter, search);
    }

    @PostMapping
    public ResponseEntity<TaskResponse> createTask(
        @PathVariable UUID tasklistId,
        @Valid @RequestBody TaskInput input
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTask(tasklistId, input));
    }

    @GetMapping("/{taskId}")
    public TaskResponse getTask(@PathVariable UUID tasklistId, @PathVariable UUID taskId) {
        return service.getTask(tasklistId, taskId);
    }

    @PutMapping("/{taskId}")
    public TaskResponse updateTask(
        @PathVariable UUID tasklistId,
        @PathVariable UUID taskId,
        @Valid @RequestBody TaskInput input
    ) {
        return service.updateTask(tasklistId, taskId, input);
    }

    @PatchMapping("/{taskId}")
    public TaskResponse patchTask(
        @PathVariable UUID tasklistId,
        @PathVariable UUID taskId,
        @Valid @RequestBody TaskPatch patch
    ) {
        return service.patchTask(tasklistId, taskId, patch);
    }

    @DeleteMapping("/{taskId}")
    public ResponseEntity<Void> deleteTask(@PathVariable UUID tasklistId, @PathVariable UUID taskId) {
        service.deleteTask(tasklistId, taskId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{taskId}/complete")
    public TaskResponse completeTask(@PathVariable UUID tasklistId, @PathVariable UUID taskId) {
        return service.completeTask(tasklistId, taskId);
    }

    @PostMapping("/{taskId}/reopen")
    public TaskResponse reopenTask(@PathVariable UUID tasklistId, @PathVariable UUID taskId) {
        return service.reopenTask(tasklistId, taskId);
    }
}
