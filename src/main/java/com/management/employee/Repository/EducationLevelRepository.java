package com.management.employee.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.EducationLevelEntity;

public interface EducationLevelRepository extends JpaRepository<EducationLevelEntity, Integer> {

}
