package com.management.employee.Service;

import java.util.List;

import com.management.employee.model.NewsDTO;

public interface NewsService {
    void createNews(NewsDTO newsDTO, Integer adminId);

    List<NewsDTO> findNewsList();
}
