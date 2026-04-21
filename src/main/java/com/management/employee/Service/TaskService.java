package com.management.employee.Service;

import java.util.*;

import com.management.employee.model.TaskDTO;

public interface TaskService {
    void createTask(Integer employeeId, TaskDTO taskDTO);

    List<TaskDTO> getAllTasks(Integer employeeId);

    void updateTaskAssignment(Integer employeeId, Map<String, String> requestBody);

    List<TaskDTO> getAssignedByUser(Integer employeeId);

    void updateTask(TaskDTO taskDTO);

    void deleteTask(Integer taskId);
}
