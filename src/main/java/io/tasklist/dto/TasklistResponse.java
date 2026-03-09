package io.tasklist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.tasklist.model.Tasklist;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.UUID;

@Data
public class TasklistResponse {

    private UUID id;
    private String name;
    private String description;
    private String color;

    @JsonProperty("task_count")
    private long taskCount;

    @JsonProperty("completed_count")
    private long completedCount;

    @JsonProperty("created_at")
    private OffsetDateTime createdAt;

    @JsonProperty("updated_at")
    private OffsetDateTime updatedAt;

    public static TasklistResponse from(Tasklist tasklist) {
        TasklistResponse response = new TasklistResponse();
        response.setId(tasklist.getId());
        response.setName(tasklist.getName());
        response.setDescription(tasklist.getDescription());
        response.setColor(tasklist.getColor());
        response.setTaskCount(tasklist.getTaskCount());
        response.setCompletedCount(tasklist.getCompletedCount());
        response.setCreatedAt(tasklist.getCreatedAt());
        response.setUpdatedAt(tasklist.getUpdatedAt());
        return response;
    }
}
