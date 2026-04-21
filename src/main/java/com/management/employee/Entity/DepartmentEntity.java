package com.management.employee.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDate;
import java.util.*;

@Getter
@Setter
@Entity
@Table(name = "department")
public class DepartmentEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "founded_date")
    private String foundedDate;

    @OneToMany(mappedBy = "department", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
            CascadeType.MERGE }, orphanRemoval = true)
    @JsonIgnore
    private List<EmployeeEntity> employees = new ArrayList<>();

    @OneToOne(mappedBy = "department")
    @JsonIgnore
    private ManagerDepartmentEntity managerDepartment;
}
