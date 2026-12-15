package com.DBP.StudyFit.domain;

public enum GoalScope {
    TEAM("T", "팀 목표"),
    PERSONAL("P", "개인 목표");

    private final String code;    // activity_goal.goal_scope 컬럼 값
    private final String label;

    GoalScope(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String getCode() {
        return code;
    }

    public static GoalScope fromCode(String code) {
        for (GoalScope scope : values()) {
            if (scope.code.equals(code)) {
                return scope;
            }
        }
        throw new IllegalArgumentException("잘못된 목표 범위 코드: " + code);
    }

    public String getLabel() {
        return label;
    }

    public static GoalScope from(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return GoalScope.valueOf(value.trim().toUpperCase());
    }
}