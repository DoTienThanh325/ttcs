package com.management.employee.Service.Impl;

import com.management.employee.Entity.JobEntity;
import com.management.employee.Repository.JobRepository;
import com.management.employee.Service.JobService;
import com.management.employee.model.JobDTO;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class JobServiceImpl implements JobService {
    @Autowired
    private JobRepository jobRepository;

    @Autowired
    private ModelMapper modelMapper;

    @Override
    public List<JobDTO> getAllJobs() {
        List<JobEntity> jobs = jobRepository.findAll();
        return jobs.stream().map(job -> modelMapper.map(job, JobDTO.class))
                .collect(Collectors.toList());
    }

    @Override
    public void addJob(JobDTO jobDTO) {
        JobEntity job = modelMapper.map(jobDTO, JobEntity.class);
        jobRepository.save(job);
    }
}
