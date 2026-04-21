package com.management.employee.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.management.employee.Entity.TaskAssignmentEntity;

@Repository
public interface TaskAssignmentRepository extends JpaRepository<TaskAssignmentEntity, Integer> {
    List<TaskAssignmentEntity> findAllByStaffId(Integer staffId);

    TaskAssignmentEntity findByTaskIdAndStaffId(Integer taskId, Integer staffId);

    List<TaskAssignmentEntity> findByTaskId(Integer taskId);
}
