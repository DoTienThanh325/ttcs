package com.management.employee.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@Builder
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "task_assignment")
public class TaskAssignmentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "assigned_date")
    private LocalDate assignedDate;

    @Column(name = "personal_status")
    private String personalStatus;

    @Column(name = "completed_date")
    private LocalDate completedDate;

    @Column(name = "submit_url")
    private String submitUrl;

    @ManyToOne
    @JoinColumn(name = "staff_id", nullable = false)
    @JsonIgnore
    private EmployeeEntity staff;

    @ManyToOne
    @JoinColumn(name = "task_id", nullable = false)
    @JsonIgnore
    private TaskEntity task;
}
