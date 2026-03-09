package io.tasklist.repository;

import io.tasklist.model.Tasklist;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TasklistRepository extends JpaRepository<Tasklist, UUID> {

    Page<Tasklist> findAll(Pageable pageable);
}
