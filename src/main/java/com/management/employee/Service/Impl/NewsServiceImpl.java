package com.management.employee.Service.Impl;

import java.util.List;
import java.util.stream.Collectors;

import org.hibernate.query.named.NamedObjectRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.management.employee.Converter.NewsConverter;
import com.management.employee.Entity.EmployeeEntity;
import com.management.employee.Entity.NewsEntity;
import com.management.employee.Repository.EmployeeRepository;
import com.management.employee.Repository.NewsRepository;
import com.management.employee.Service.NewsService;
import com.management.employee.model.NewsDTO;

@Service
public class NewsServiceImpl implements NewsService {
    @Autowired
    private NewsConverter newsConverter;

    @Autowired
    private NewsRepository newsRepository;

    @Autowired
    private EmployeeRepository employeeRepository;

    @Override
    public void createNews(NewsDTO newsDTO, Integer adminId) {
        NewsEntity newsEntity = newsConverter.convertToEntity(newsDTO);
        EmployeeEntity employeeEntity = employeeRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        newsEntity.setAdmin(employeeEntity);
        newsRepository.save(newsEntity);
    }

    @Override
    public List<NewsDTO> findNewsList() {
        List<NewsEntity> newsList = newsRepository.findAll();
        return newsList.stream().map(newsConverter::convertToDTO).collect(Collectors.toList());
    }

}
