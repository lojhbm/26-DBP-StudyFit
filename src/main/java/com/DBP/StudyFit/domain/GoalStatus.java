package com.DBP.StudyFit.domain;

public enum GoalStatus {
    IN_PROGRESS("N", "진행 중"),
    COMPLETED("Y", "달성");

    private final String flag;    // activity_goal.achieved_flag 컬럼 값
    private final String label;

    GoalStatus(String flag, String label) {
        this.flag = flag;
        this.label = label;
    }

    public String getFlag() {
        return flag;
    }

    public static GoalStatus fromFlag(String flag) {
        for (GoalStatus status : values()) {
            if (status.flag.equals(flag)) {
                return status;
            }
        }
        throw new IllegalArgumentException("잘못된 달성 여부 플래그: " + flag);
    }

    public String getLabel() {
        return label;
    }

    // 달성 여부(achieved) → 상태
    public static GoalStatus of(boolean achieved) {
        return achieved ? COMPLETED : IN_PROGRESS;
    }

    public static GoalStatus from(String value) {
        return value == null ? null : GoalStatus.valueOf(value.trim().toUpperCase());
    }
}