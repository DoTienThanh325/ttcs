package com.management.employee.Entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import java.util.*;
import java.time.LocalDate;

@Getter
@Setter
@Entity
@Table(name = "employee")
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class EmployeeEntity {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Integer id;

        @Column(name = "name")
        private String name;

        @Column(name = "birthday")
        private LocalDate birthday;

        @Column(name = "gender")
        private String gender;

        @Column(name = "email")
        private String email;

        @Column(name = "address")
        private String address;

        @Column(name = "phone_number")
        private String phoneNumber;

        // Hợp đồng lao động
        @OneToOne(mappedBy = "employee", cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private ContractEntity contract;

        // Mã phòng ban
        @ManyToOne
        @JoinColumn(name = "department_id", nullable = false)
        @JsonIgnore
        private DepartmentEntity department;

        // Mã chức vụ
        @ManyToOne
        @JoinColumn(name = "job_id", nullable = false)
        @JsonIgnore
        private JobEntity job;

        // Trình độ học vấn
        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<EducationLevelEntity> educationLevels = new ArrayList<>();

        // Tài khoản nhân viên
        @OneToOne(mappedBy = "employee", cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private EmployeeAccountEntity employeeAccount;

        // Người phụ thuộc
        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<EmployeeDependentsEntity> employeeDependents = new ArrayList<>();

        // Bảo hiểm xã hội
        @ManyToMany(mappedBy = "employees", fetch = FetchType.LAZY)
        @JsonIgnore
        private List<InsuranceEntity> insurances = new ArrayList<>();

        // Quản lý nghỉ phép
        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<LeaveManagementEntity> leaveManagements = new ArrayList<>();

        // Quản lý công việc
        @OneToMany(mappedBy = "manager", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<TaskEntity> tasks = new ArrayList<>();

        // Quản lý bảng lương
        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<PayrollEntity> payrolls = new ArrayList<>();

        // Quản lý khen thưởng kỷ luật
        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<RewardDisciplineEntity> rewardDisciplines = new ArrayList<>();

        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<TimesheetManagementEntity> timesheetManagements = new ArrayList<>();

        @OneToMany(mappedBy = "staff", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<TaskAssignmentEntity> taskAssignmentEntities = new ArrayList<>();

        @OneToMany(mappedBy = "employee", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<ManagerDepartmentEntity> managerDepartmentEntities = new ArrayList<>();

        // Tin tức
        @OneToMany(mappedBy = "admin", fetch = FetchType.LAZY, cascade = { CascadeType.PERSIST,
                        CascadeType.MERGE }, orphanRemoval = true)
        @JsonIgnore
        private List<NewsEntity> newsEntities = new ArrayList<>();
}