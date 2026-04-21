package com.management.employee.Service;

import com.management.employee.model.JobDTO;

import java.util.List;

public interface JobService {
    List<JobDTO> getAllJobs();

    void addJob(JobDTO jobDTO);
}
