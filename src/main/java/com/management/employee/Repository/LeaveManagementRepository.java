package com.management.employee.Repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.management.employee.Entity.LeaveManagementEntity;

public interface LeaveManagementRepository extends JpaRepository<LeaveManagementEntity, Integer> {

    // Lead: lấy đơn của nhân viên cùng phòng (trừ chính lead)
    @Query("SELECT l FROM LeaveManagementEntity l " +
            "WHERE l.employee.department.id = :departmentId " +
            "AND l.employee.id <> :leadId")
    List<LeaveManagementEntity> findByDepartmentExcludingLead(
            @Param("departmentId") Integer departmentId,
            @Param("leadId") Integer leadId);

    // Manager: lấy đơn của các lead (role = 'LEAD') thuộc phòng manager quản lý
    @Query("SELECT l FROM LeaveManagementEntity l " +
            "JOIN ManagerDepartmentEntity md ON md.department.id = l.employee.department.id " +
            "WHERE md.employee.id = :managerId " +
            "AND l.employee.employeeAccount.role = 'LEAD'")
    List<LeaveManagementEntity> findLeavesByManagerId(@Param("managerId") Integer managerId);

    // Admin: lấy đơn của các manager (role = 'MANAGER')
    @Query("SELECT l FROM LeaveManagementEntity l " +
            "WHERE l.employee.employeeAccount.role = 'MANAGER'")
    List<LeaveManagementEntity> findLeavesByManagers();

    List<LeaveManagementEntity> findByEmployeeId(Integer employeeId);
}
