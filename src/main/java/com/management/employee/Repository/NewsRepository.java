package com.management.employee.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.management.employee.Entity.NewsEntity;

@Repository
public interface NewsRepository extends JpaRepository<NewsEntity, Integer> {

}
