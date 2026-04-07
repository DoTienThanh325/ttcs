package com.management.employee.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Builder
@Table(name = "employee_dependents")
@NoArgsConstructor
@AllArgsConstructor
public class EmployeeDependentsEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "relationship", nullable = false)
    private String relationship;

    @Column(name = "birthday")
    private LocalDate birthday;

    @Column(name = "deduction_start_date")
    private LocalDate deductionStartDate;

    @Column(name = "deduction_end_date")
    private LocalDate deductionEndDate;

    @ManyToOne
    @JoinColumn(name = "employee_id", nullable = false)
    @JsonIgnore
    private EmployeeEntity employee;
}
