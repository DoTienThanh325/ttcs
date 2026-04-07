package com.management.employee.model;

import java.util.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class TaskDTO {
    private Integer id;
    private String title;
    private String description;
    private String dueDate;
    private String priority;
    private String status;
    private String submitUrl;
    private ArrayList<Integer> staffId;
    private String personalStatus;
}
