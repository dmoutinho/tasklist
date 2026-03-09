package io.tasklist.service;

import io.tasklist.dto.PageResponse;
import io.tasklist.dto.Pagination;
import io.tasklist.dto.TaskInput;
import io.tasklist.dto.TaskPatch;
import io.tasklist.dto.TaskResponse;
import io.tasklist.exception.ConflictException;
import io.tasklist.exception.ResourceNotFoundException;
import io.tasklist.model.Tag;
import io.tasklist.model.Task;
import io.tasklist.model.TaskPriority;
import io.tasklist.model.TaskStatus;
import io.tasklist.model.Tasklist;
import io.tasklist.repository.TagRepository;
import io.tasklist.repository.TaskRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TaskService {

    private final TaskRepository taskRepository;
    private final TagRepository tagRepository;
    private final TasklistService tasklistService;

    @Transactional(readOnly = true)
    public PageResponse<TaskResponse> listTasks(UUID tasklistId, int page, int limit,
                                                 TaskStatus status, TaskPriority priority,
                                                 String tag, OffsetDateTime dueBefore,
                                                 OffsetDateTime dueAfter, String search) {
        tasklistService.findById(tasklistId);
        PageRequest pageable = PageRequest.of(page - 1, limit);
        Page<Task> result = taskRepository.findByTasklistWithFilters(
            tasklistId, status, priority, dueBefore, dueAfter, search, pageable
        );

        List<TaskResponse> data = result.getContent().stream()
            .filter(t -> tag == null || t.getTags().stream().anyMatch(tg -> tg.getSlug().equals(tag)))
            .map(TaskResponse::from)
            .toList();

        Pagination pagination = Pagination.of(result.getTotalElements(), page, limit);
        return new PageResponse<>(data, pagination);
    }

    @Transactional
    public TaskResponse createTask(UUID tasklistId, TaskInput input) {
        Tasklist tasklist = tasklistService.findById(tasklistId);
        Task task = new Task();
        task.setTasklist(tasklist);
        applyInput(task, input);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional(readOnly = true)
    public TaskResponse getTask(UUID tasklistId, UUID taskId) {
        return TaskResponse.from(findTask(tasklistId, taskId));
    }

    @Transactional
    public TaskResponse updateTask(UUID tasklistId, UUID taskId, TaskInput input) {
        Task task = findTask(tasklistId, taskId);
        applyInput(task, input);
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse patchTask(UUID tasklistId, UUID taskId, TaskPatch patch) {
        Task task = findTask(tasklistId, taskId);
        if (patch.getTitle() != null) task.setTitle(patch.getTitle());
        if (patch.getDescription() != null) task.setDescription(patch.getDescription());
        if (patch.getStatus() != null) task.setStatus(patch.getStatus());
        if (patch.getPriority() != null) task.setPriority(patch.getPriority());
        if (patch.getDueDate() != null) task.setDueDate(patch.getDueDate());
        if (patch.getTags() != null) task.setTags(resolveTags(patch.getTags()));
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public void deleteTask(UUID tasklistId, UUID taskId) {
        Task task = findTask(tasklistId, taskId);
        taskRepository.delete(task);
    }

    @Transactional
    public TaskResponse completeTask(UUID tasklistId, UUID taskId) {
        Task task = findTask(tasklistId, taskId);
        if (task.getStatus() == TaskStatus.completed) {
            throw new ConflictException("A tarefa já está concluída");
        }
        task.setStatus(TaskStatus.completed);
        task.setCompletedAt(OffsetDateTime.now());
        return TaskResponse.from(taskRepository.save(task));
    }

    @Transactional
    public TaskResponse reopenTask(UUID tasklistId, UUID taskId) {
        Task task = findTask(tasklistId, taskId);
        task.setStatus(TaskStatus.pending);
        task.setCompletedAt(null);
        return TaskResponse.from(taskRepository.save(task));
    }

    private Task findTask(UUID tasklistId, UUID taskId) {
        tasklistService.findById(tasklistId);
        return taskRepository.findByIdAndTasklistId(taskId, tasklistId)
            .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada"));
    }

    private void applyInput(Task task, TaskInput input) {
        task.setTitle(input.getTitle());
        task.setDescription(input.getDescription());
        task.setPriority(input.getPriority() != null ? input.getPriority() : TaskPriority.medium);
        task.setDueDate(input.getDueDate());
        if (input.getTags() != null) {
            task.setTags(resolveTags(input.getTags()));
        }
    }

    private List<Tag> resolveTags(List<String> slugs) {
        List<Tag> tags = new ArrayList<>();
        for (String slug : slugs) {
            Tag tag = tagRepository.findById(slug).orElseGet(() -> {
                Tag newTag = new Tag(slug, slug, null);
                return tagRepository.save(newTag);
            });
            tags.add(tag);
        }
        return tags;
    }
}
