package com.management.employee.model;

import com.fasterxml.jackson.annotation.JsonProperty;

import lombok.*;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class PayrollDTO {
    @JsonProperty("month")
    private String month;

    @JsonProperty("year")
    private String year;

    @JsonProperty("salary")
    private Double salary;

    @JsonProperty("monthly_bonus")
    private Double monthlyBonus;
}
