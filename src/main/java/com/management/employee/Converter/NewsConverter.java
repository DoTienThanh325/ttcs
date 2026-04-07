package com.management.employee.Converter;

import java.time.LocalDate;

import org.springframework.stereotype.Component;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;

import com.management.employee.Entity.NewsEntity;
import com.management.employee.Utils.StringUtils;
import com.management.employee.model.NewsDTO;

@Component
public class NewsConverter {
    @Autowired
    private ModelMapper modelMapper;

    public NewsEntity convertToEntity(NewsDTO newsDTO) {
        NewsEntity newsEntity = modelMapper.map(newsDTO, NewsEntity.class);
        newsEntity.setCreatedDate(LocalDate.now());
        return newsEntity;
    }

    public NewsDTO convertToDTO(NewsEntity newsEntity) {
        NewsDTO newsDTO = modelMapper.map(newsEntity, NewsDTO.class);
        if (newsEntity.getTitle() != null) {
            String slug = StringUtils.removeAccents(newsEntity.getTitle())
                    .toLowerCase()
                    .replaceAll("[^a-z0-9\\s-]", "-")
                    .replaceAll("\\s+", "-");
            newsDTO.setSlug(slug);
        }
        return newsDTO;
    }
}
