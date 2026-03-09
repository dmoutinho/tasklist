package io.tasklist.repository;

import io.tasklist.model.Task;
import io.tasklist.model.TaskPriority;
import io.tasklist.model.TaskStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.UUID;

public interface TaskRepository extends JpaRepository<Task, UUID> {

    @Query("""
        SELECT t FROM Task t
        WHERE t.tasklist.id = :tasklistId
          AND (:status IS NULL OR t.status = :status)
          AND (:priority IS NULL OR t.priority = :priority)
          AND (:dueBefore IS NULL OR t.dueDate < :dueBefore)
          AND (:dueAfter IS NULL OR t.dueDate > :dueAfter)
          AND (:search IS NULL OR LOWER(t.title) LIKE LOWER(CONCAT('%', :search, '%'))
               OR LOWER(t.description) LIKE LOWER(CONCAT('%', :search, '%')))
        """)
    Page<Task> findByTasklistWithFilters(
        @Param("tasklistId") UUID tasklistId,
        @Param("status") TaskStatus status,
        @Param("priority") TaskPriority priority,
        @Param("dueBefore") OffsetDateTime dueBefore,
        @Param("dueAfter") OffsetDateTime dueAfter,
        @Param("search") String search,
        Pageable pageable
    );

    Optional<Task> findByIdAndTasklistId(UUID id, UUID tasklistId);
}
