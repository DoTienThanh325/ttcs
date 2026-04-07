package com.management.employee.Enum;

public enum PriorityEnum {
    LOW(4),
    MEDIUM(3),
    HIGH(2),
    URGENT(1);

    private final int priority;

    PriorityEnum(int priority) {
        this.priority = priority;
    }

    public int getPriority() {
        return priority;
    }

    public static PriorityEnum fromPriority(int priority) {
        for (PriorityEnum priorityEnum : PriorityEnum.values()) {
            if (priorityEnum.getPriority() == priority) {
                return priorityEnum;
            }
        }
        throw new IllegalArgumentException("Invalid priority: " + priority);
    }
}
