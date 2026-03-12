package com.management.employee.Repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.management.employee.Entity.JobEntity;

public interface JobRepository extends JpaRepository<JobEntity, Integer> {
    JobEntity findByJobName(String jobName);
}
