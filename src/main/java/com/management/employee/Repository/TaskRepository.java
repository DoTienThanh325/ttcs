package com.management.employee.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.TaskEntity;

public interface TaskRepository extends JpaRepository<TaskEntity, Integer> {

}
