package com.DBP.StudyFit.manager;

import com.DBP.StudyFit.dao.AttendanceDAO;
import com.DBP.StudyFit.dao.GoalDAO;
import com.DBP.StudyFit.domain.ActivityMetrics;
import com.DBP.StudyFit.domain.Attendance;
import com.DBP.StudyFit.domain.AttendanceStatus;
import com.DBP.StudyFit.domain.Goal;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class ActivityManager {

    private final AttendanceDAO attendanceDAO;
    private final GoalDAO goalDAO;

    public ActivityManager(AttendanceDAO attendanceDAO, GoalDAO goalDAO) {
        this.attendanceDAO = attendanceDAO;
        this.goalDAO = goalDAO;
    }

    public ActivityMetrics calculateActivityMetrics(Integer teamId, Integer userId) {
        if (teamId == null || userId == null) {
            throw new IllegalArgumentException("팀 ID와 회원 ID가 필요합니다.");
        }

        return summarize(attendanceDAO.findByTeamAndUser(teamId, userId),
                goalDAO.findForActivityMetrics(teamId, userId));
    }

    public ActivityMetrics calculateOverallActivityMetrics(Integer userId) {
        if (userId == null) {
            throw new IllegalArgumentException("회원 ID가 필요합니다.");
        }

        return summarize(attendanceDAO.findByUser(userId),
                goalDAO.findForActivityMetricsByUser(userId));
    }

    // 출석·목표 목록을 지표로 바꾼다. 계산 규칙은 ActivityMetrics 도메인에 있다.
    private ActivityMetrics summarize(List<Attendance> attendances, List<Goal> goals) {
        List<AttendanceStatus> statuses = new ArrayList<>();
        for (Attendance attendance : attendances) {
            statuses.add(attendance.getStatus());
        }

        int achieved = 0;
        for (Goal goal : goals) {
            if (goal.isCompleted()) {
                achieved++;
            }
        }

        return ActivityMetrics.calculate(statuses, goals.size(), achieved);
    }

    public String getShortageMessage(ActivityMetrics metrics) {
        if (metrics == null || metrics.isComplete()) {
            return null;
        }
        if (!metrics.isHasHistory()) {
            return "아직 출석 기록과 목표가 없어 활동 지표를 계산할 수 없습니다.";
        }
        if (metrics.getAttendanceRate() == null) {
            return "출석 기록이 없어 출석률과 활동 점수는 미집계입니다.";
        }
        return "달성 대상 목표가 없어 목표 달성률과 활동 점수는 미집계입니다.";
    }
}