package io.tasklist.service;

import io.tasklist.dto.TasklistInput;
import io.tasklist.dto.TasklistResponse;
import io.tasklist.dto.PageResponse;
import io.tasklist.dto.Pagination;
import io.tasklist.exception.ResourceNotFoundException;
import io.tasklist.model.Tasklist;
import io.tasklist.repository.TasklistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class TasklistService {

    private final TasklistRepository repository;

    @Transactional(readOnly = true)
    public PageResponse<TasklistResponse> listTasklists(int page, int limit, String sort, String order) {
        Sort.Direction direction = "asc".equalsIgnoreCase(order) ? Sort.Direction.ASC : Sort.Direction.DESC;
        String sortField = switch (sort) {
            case "updated_at" -> "updatedAt";
            case "name" -> "name";
            default -> "createdAt";
        };
        PageRequest pageable = PageRequest.of(page - 1, limit, Sort.by(direction, sortField));
        Page<Tasklist> result = repository.findAll(pageable);
        List<TasklistResponse> data = result.getContent().stream().map(TasklistResponse::from).toList();
        Pagination pagination = Pagination.of(result.getTotalElements(), page, limit);
        return new PageResponse<>(data, pagination);
    }

    @Transactional
    public TasklistResponse createTasklist(TasklistInput input) {
        Tasklist tasklist = new Tasklist();
        tasklist.setName(input.getName());
        tasklist.setDescription(input.getDescription());
        tasklist.setColor(input.getColor());
        return TasklistResponse.from(repository.save(tasklist));
    }

    @Transactional(readOnly = true)
    public TasklistResponse getTasklist(UUID id) {
        return TasklistResponse.from(findById(id));
    }

    @Transactional
    public TasklistResponse updateTasklist(UUID id, TasklistInput input) {
        Tasklist tasklist = findById(id);
        tasklist.setName(input.getName());
        tasklist.setDescription(input.getDescription());
        tasklist.setColor(input.getColor());
        return TasklistResponse.from(repository.save(tasklist));
    }

    @Transactional
    public void deleteTasklist(UUID id) {
        Tasklist tasklist = findById(id);
        repository.delete(tasklist);
    }

    public Tasklist findById(UUID id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Tasklist não encontrada"));
    }
}
