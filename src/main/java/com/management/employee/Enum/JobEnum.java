package com.management.employee.Enum;

public enum JobEnum {
    manager("Giám đốc"),
    lead("Trưởng phòng"),
    CEO("Giám đốc Điều hành");

    private final String jobName;

    JobEnum(String jobName) {
        this.jobName = jobName;
    }

    public String getJobName() {
        return jobName;
    }

}
