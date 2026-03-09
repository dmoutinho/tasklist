package io.tasklist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.tasklist.model.Tag;
import io.tasklist.model.Task;
import io.tasklist.model.TaskPriority;
import io.tasklist.model.TaskStatus;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data
public class TaskResponse {

    private UUID id;

    @JsonProperty("tasklist_id")
    private UUID tasklistId;

    private String title;
    private String description;
    private TaskPriority priority;
    private TaskStatus status;

    @JsonProperty("due_date")
    private OffsetDateTime dueDate;

    private List<String> tags;

    @JsonProperty("completed_at")
    private OffsetDateTime completedAt;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    public static TaskResponse from(Task task) {
        TaskResponse response = new TaskResponse();
        response.setId(task.getId());
        response.setTasklistId(task.getTasklist().getId());
        response.setTitle(task.getTitle());
        response.setDescription(task.getDescription());
        response.setPriority(task.getPriority());
        response.setStatus(task.getStatus());
        response.setDueDate(task.getDueDate());
        response.setTags(task.getTags().stream().map(Tag::getSlug).toList());
        response.setCompletedAt(task.getCompletedAt());
        response.setCreatedAt(task.getCreatedAt());
        response.setUpdatedAt(task.getUpdatedAt());
        return response;
    }
}
