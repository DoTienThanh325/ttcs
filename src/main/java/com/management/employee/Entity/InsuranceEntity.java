package com.management.employee.Entity;

import jakarta.persistence.*;
import lombok.*;
import java.util.*;

import com.fasterxml.jackson.annotation.JsonIgnore;

@Getter
@Setter
@Entity
@Table(name = "insurance")
public class InsuranceEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "insurance_name", nullable = false)
    private String insuranceName;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "employee_insurance", joinColumns = @JoinColumn(name = "insurance_id", nullable = false), inverseJoinColumns = @JoinColumn(name = "employee_id", nullable = false))
    @JsonIgnore
    private List<EmployeeEntity> employees = new ArrayList<>();
}
