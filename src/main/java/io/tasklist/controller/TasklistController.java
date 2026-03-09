package io.tasklist.controller;

import io.tasklist.dto.PageResponse;
import io.tasklist.dto.TasklistInput;
import io.tasklist.dto.TasklistResponse;
import io.tasklist.service.TasklistService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/tasklists")
@RequiredArgsConstructor
public class TasklistController {

    private final TasklistService service;

    @GetMapping
    public PageResponse<TasklistResponse> listTasklists(
        @RequestParam(defaultValue = "1") int page,
        @RequestParam(defaultValue = "20") int limit,
        @RequestParam(defaultValue = "created_at") String sort,
        @RequestParam(defaultValue = "desc") String order
    ) {
        return service.listTasklists(page, limit, sort, order);
    }

    @PostMapping
    public ResponseEntity<TasklistResponse> createTasklist(@Valid @RequestBody TasklistInput input) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.createTasklist(input));
    }

    @GetMapping("/{tasklistId}")
    public TasklistResponse getTasklist(@PathVariable UUID tasklistId) {
        return service.getTasklist(tasklistId);
    }

    @PutMapping("/{tasklistId}")
    public TasklistResponse updateTasklist(
        @PathVariable UUID tasklistId,
        @Valid @RequestBody TasklistInput input
    ) {
        return service.updateTasklist(tasklistId, input);
    }

    @DeleteMapping("/{tasklistId}")
    public ResponseEntity<Void> deleteTasklist(@PathVariable UUID tasklistId) {
        service.deleteTasklist(tasklistId);
        return ResponseEntity.noContent().build();
    }
}
