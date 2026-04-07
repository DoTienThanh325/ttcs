package com.management.employee.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor // Bắt buộc phải có cái này cho ModelMapper
@AllArgsConstructor
public class EducationLevelDTO {
    private String institution;
    private String major;
    private String qualification;
}
