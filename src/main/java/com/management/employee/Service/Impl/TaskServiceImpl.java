package com.management.employee.Service.Impl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.TaskAssignmentEntity;
import com.management.employee.Entity.TaskEntity;
import com.management.employee.Enum.PriorityEnum;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Repository.TaskAssignmentRepository;
import com.management.employee.Repository.TaskRepository;
import com.management.employee.Service.TaskService;
import com.management.employee.Utils.DateFormatter;
import com.management.employee.model.TaskDTO;

import jakarta.transaction.Transactional;

import java.util.*;

@Service
public class TaskServiceImpl implements TaskService {
    @Autowired
    private EmployeeRepository employeeRepository;

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private TaskAssignmentRepository taskAssignmentRepository;

    @Autowired
    private SimpMessagingTemplate simpMessagingTemplate;

    @Transactional
    @Override
    public void createTask(Integer employeeId, TaskDTO taskDTO) {
        EmployeeEntity manager = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Manager not found"));
        TaskEntity taskEntity = TaskEntity.builder()
                .title(taskDTO.getTitle())
                .description(taskDTO.getDescription())
                .createdDate(LocalDate.now())
                .dueDate(DateFormatter.parseVietnamese(taskDTO.getDueDate()))
                .priority(taskDTO.getPriority())
                .status("IN_PROGRESS")
                .manager(manager)
                .build();

        List<TaskAssignmentEntity> taskAssignments = new ArrayList<>();
        for (Integer staffId : taskDTO.getStaffId()) {
            EmployeeEntity staff = employeeRepository.findById(staffId)
                    .orElseThrow(() -> new RuntimeException("Staff not found"));
            TaskAssignmentEntity taskAssignment = TaskAssignmentEntity.builder()
                    .task(taskEntity)
                    .staff(staff)
                    .personalStatus(taskDTO.getPersonalStatus())
                    .assignedDate(LocalDate.now())
                    .build();
            taskAssignments.add(taskAssignment);
        }

        taskEntity.setTaskAssignments(taskAssignments);
        taskRepository.save(taskEntity);

        // Notify assigned staff
        for (Integer staffId : taskDTO.getStaffId()) {
            simpMessagingTemplate.convertAndSend("/topic/tasks/" + staffId, taskDTO);
        }
    }

    @Override
    public List<TaskDTO> getAllTasks(Integer employeeId) {
        List<TaskAssignmentEntity> taskAssignmentEntities = taskAssignmentRepository.findAllByStaffId(employeeId);
        List<TaskDTO> taskDTOs = new ArrayList<>();
        for (TaskAssignmentEntity taskAssignmentEntity : taskAssignmentEntities) {
            TaskDTO taskDTO = TaskDTO.builder()
                    .id(taskAssignmentEntity.getTask().getId())
                    .title(taskAssignmentEntity.getTask().getTitle())
                    .description(taskAssignmentEntity.getTask().getDescription())
                    .dueDate(DateFormatter.formatToVietnamese(taskAssignmentEntity.getTask().getDueDate()))
                    .priority(taskAssignmentEntity.getTask().getPriority())
                    .status(taskAssignmentEntity.getTask().getStatus())
                    .personalStatus(taskAssignmentEntity.getPersonalStatus())
                    .submitUrl(taskAssignmentEntity.getSubmitUrl())
                    .build();
            taskDTOs.add(taskDTO);
        }

        taskDTOs.sort((a, b) -> {
            int pCmp = PriorityEnum.valueOf(a.getPriority()).getPriority()
                    - PriorityEnum.valueOf(b.getPriority()).getPriority();
            if (pCmp != 0) {
                return pCmp;
            }
            LocalDate dateA = DateFormatter.parseVietnamese(a.getDueDate());
            LocalDate dateB = DateFormatter.parseVietnamese(b.getDueDate());
            if (dateA == null && dateB == null)
                return 0;
            if (dateA == null)
                return 1;
            if (dateB == null)
                return -1;
            return dateA.compareTo(dateB);
        });
        return taskDTOs;
    }

    @Override
    public void updateTaskAssignment(Integer employeeId, Map<String, String> requestBody) {
        Integer taskId = Integer.parseInt(requestBody.get("taskId"));
        String submitUrl = requestBody.get("submitUrl");
        TaskAssignmentEntity taskAssignmentEntity = taskAssignmentRepository.findByTaskIdAndStaffId(taskId, employeeId);
        if (taskAssignmentEntity == null) {
            throw new RuntimeException("Task assignment not found");
        }
        if (submitUrl == null || submitUrl.trim().isEmpty()) {
            throw new RuntimeException("Submit URL cannot be empty");
        }
        TaskEntity taskEntity = taskAssignmentEntity.getTask();
        if (taskEntity == null) {
            throw new RuntimeException("Task not found");
        }
        taskAssignmentEntity.setSubmitUrl(submitUrl);
        taskAssignmentEntity.setCompletedDate(LocalDate.now());
        String personalStatus;
        if (taskEntity.getDueDate() != null && LocalDate.now().isAfter(taskEntity.getDueDate())) {
            personalStatus = "LATE";
        } else {
            personalStatus = "COMPLETED";
        }
        taskAssignmentEntity.setPersonalStatus(personalStatus);

        taskAssignmentRepository.save(taskAssignmentEntity);

        // Notify manager via WebSocket that the staff has completed the task
        Integer managerId = taskEntity.getManager().getId();
        EmployeeEntity staff = taskAssignmentEntity.getStaff();
        Map<String, Object> notification = new HashMap<>();
        notification.put("taskId", taskId);
        notification.put("taskTitle", taskEntity.getTitle());
        notification.put("staffId", employeeId);
        notification.put("staffName", staff.getName());
        notification.put("submitUrl", submitUrl);
        notification.put("personalStatus", personalStatus);
        notification.put("completedDate", LocalDate.now().toString());
        simpMessagingTemplate.convertAndSend("/topic/tasks/manager/" + managerId, notification);
    }

    @Override
    public List<TaskDTO> getAssignedByUser(Integer employeeId) {
        List<TaskEntity> tasks = taskRepository.findByManagerId(employeeId);
        List<TaskDTO> taskDTOs = new ArrayList<>();
        for (TaskEntity taskEntity : tasks) {
            TaskDTO taskDTO = TaskDTO.builder()
                    .id(taskEntity.getId())
                    .title(taskEntity.getTitle())
                    .description(taskEntity.getDescription())
                    .dueDate(DateFormatter.formatToVietnamese(taskEntity.getDueDate()))
                    .priority(taskEntity.getPriority())
                    .status(taskEntity.getStatus())
                    .build();
            taskDTOs.add(taskDTO);
        }

        taskDTOs.sort((a, b) -> {
            int pCmp = PriorityEnum.valueOf(a.getPriority()).getPriority()
                    - PriorityEnum.valueOf(b.getPriority()).getPriority();
            if (pCmp != 0) {
                return pCmp;
            }
            LocalDate dateA = DateFormatter.parseVietnamese(a.getDueDate());
            LocalDate dateB = DateFormatter.parseVietnamese(b.getDueDate());
            if (dateA == null && dateB == null)
                return 0;
            if (dateA == null)
                return 1;
            if (dateB == null)
                return -1;
            return dateA.compareTo(dateB);
        });
        return taskDTOs;
    }

    @Override
    public void updateTask(TaskDTO taskDTO) {
        TaskEntity taskEntity = taskRepository.findById(taskDTO.getId())
                .orElseThrow(() -> new RuntimeException("Task not found"));
        taskEntity.setStatus(taskDTO.getStatus());
        taskRepository.save(taskEntity);
    }

    @Override
    public void deleteTask(Integer taskId) {
        taskRepository.deleteById(taskId);
    }
}
