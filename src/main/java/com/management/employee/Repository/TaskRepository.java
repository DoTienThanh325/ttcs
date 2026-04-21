package com.management.employee.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.TaskEntity;

public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {
    List<TaskEntity> findByManagerId(Integer managerId);

    void deleteById(Integer taskId);
}
