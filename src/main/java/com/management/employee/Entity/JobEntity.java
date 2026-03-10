package com.management.employee.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@Entity
@Table(name = "Job")
public class JobEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer Id;

    @Column(name = "job_name", nullable = false)
    private String jobName;

    @Column(name = "salary_coefficient", nullable = false)
    private Double salaryCoefficient;
    
    @OneToMany(mappedBy = "job", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
            CascadeType.MERGE }, orphanRemoval = true)
    @JsonIgnore
    private List<EmployeeEntity> employees = new ArrayList<>();
}
