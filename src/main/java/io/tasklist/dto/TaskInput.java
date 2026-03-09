package io.tasklist.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.tasklist.model.TaskPriority;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.time.OffsetDateTime;
import java.util.List;

@Data
public class TaskInput {

    @NotBlank
    @Size(min = 1, max = 200)
    private String title;

    @Size(max = 2000)
    private String description;

    private TaskPriority priority = TaskPriority.medium;

    @JsonProperty("due_date")
    private OffsetDateTime dueDate;

    private List<String> tags;
}
