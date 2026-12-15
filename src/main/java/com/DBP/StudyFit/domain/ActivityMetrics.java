package com.DBP.StudyFit.domain;

import java.util.List;
import java.util.Objects;

public class ActivityMetrics {

    private static final double PRESENT_WEIGHT = 1.0;
    private static final double LATE_WEIGHT = 0.5;
    private static final double ABSENT_WEIGHT = 0.0;
    private static final double ATTENDANCE_SCORE_RATIO = 0.5;   // 활동 점수에서 출석률이 차지하는 비중
    private static final double GOAL_SCORE_RATIO = 0.5;         // 활동 점수에서 목표 달성률이 차지하는 비중
    private static final double MAX_SCORE = 100.0;

    private final Double attendanceRate;        // 미집계면 null
    private final Double goalAchievementRate;   // 미집계면 null
    private final Double activityScore;         // 미집계면 null
    private final int attendanceRecordCount;    // 계산에 쓴 출석 기록 수
    private final int goalTotalCount;           // 계산에 쓴 목표 수
    private final int goalAchievedCount;        // 그중 달성한 목표 수

    private ActivityMetrics(Double attendanceRate, Double goalAchievementRate, Double activityScore,
                            int attendanceRecordCount, int goalTotalCount, int goalAchievedCount) {
        this.attendanceRate = attendanceRate;
        this.goalAchievementRate = goalAchievementRate;
        this.activityScore = activityScore;
        this.attendanceRecordCount = attendanceRecordCount;
        this.goalTotalCount = goalTotalCount;
        this.goalAchievedCount = goalAchievedCount;
    }

    public static ActivityMetrics calculate(List<AttendanceStatus> attendanceStatuses,
                                            int goalTotalCount, int goalAchievedCount) {
        if (goalTotalCount < 0 || goalAchievedCount < 0 || goalAchievedCount > goalTotalCount) {
            throw new IllegalArgumentException("목표 수가 올바르지 않습니다.");
        }

        int attendanceCount = attendanceStatuses == null ? 0 : attendanceStatuses.size();
        Double attendanceRate = null;
        if (attendanceCount > 0) {
            double total = 0;
            for (AttendanceStatus status : attendanceStatuses) {
                total += weightOf(status);
            }
            attendanceRate = total / attendanceCount;
        }

        Double goalRate = goalTotalCount > 0 ? (double) goalAchievedCount / goalTotalCount : null;

        Double score = null;
        if (attendanceRate != null && goalRate != null) {
            score = (attendanceRate * ATTENDANCE_SCORE_RATIO + goalRate * GOAL_SCORE_RATIO) * MAX_SCORE;
        }
        return new ActivityMetrics(attendanceRate, goalRate, score,
                attendanceCount, goalTotalCount, goalAchievedCount);
    }

    private static double weightOf(AttendanceStatus status) {
        if (status == null) {
            throw new IllegalArgumentException("출석 상태가 없는 기록이 있습니다.");
        }
        switch (status) {
            case PRESENT:
                return PRESENT_WEIGHT;
            case LATE:
                return LATE_WEIGHT;
            default:
                return ABSENT_WEIGHT;
        }
    }

    public boolean isHasHistory() {
        return attendanceRecordCount > 0 || goalTotalCount > 0;
    }

    public boolean isComplete() {
        return attendanceRate != null && goalAchievementRate != null && activityScore != null;
    }

    public Double getAttendanceRate() {
        return attendanceRate;
    }

    public Double getGoalAchievementRate() {
        return goalAchievementRate;
    }

    public Double getActivityScore() {
        return activityScore;
    }

    public int getAttendanceRecordCount() {
        return attendanceRecordCount;
    }

    public int getGoalTotalCount() {
        return goalTotalCount;
    }

    public int getGoalAchievedCount() {
        return goalAchievedCount;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof ActivityMetrics)) {
            return false;
        }
        ActivityMetrics that = (ActivityMetrics) o;
        return attendanceRecordCount == that.attendanceRecordCount
                && goalTotalCount == that.goalTotalCount
                && goalAchievedCount == that.goalAchievedCount
                && Objects.equals(attendanceRate, that.attendanceRate)
                && Objects.equals(goalAchievementRate, that.goalAchievementRate)
                && Objects.equals(activityScore, that.activityScore);
    }

    @Override
    public int hashCode() {
        return Objects.hash(attendanceRate, goalAchievementRate, activityScore,
                attendanceRecordCount, goalTotalCount, goalAchievedCount);
    }

    @Override
    public String toString() {
        return "ActivityMetrics{attendanceRate=" + attendanceRate
                + ", goalAchievementRate=" + goalAchievementRate
                + ", activityScore=" + activityScore
                + ", attendanceRecordCount=" + attendanceRecordCount
                + ", goalTotalCount=" + goalTotalCount
                + ", goalAchievedCount=" + goalAchievedCount + "}";
    }
}