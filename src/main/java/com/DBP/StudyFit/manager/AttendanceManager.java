package com.DBP.StudyFit.manager;

import com.DBP.StudyFit.JDBCUtil;
import com.DBP.StudyFit.dao.AttendanceDAO;
import com.DBP.StudyFit.dao.TeamMemberDAO;
import com.DBP.StudyFit.domain.Attendance;
import com.DBP.StudyFit.domain.AttendanceStatus;
import com.DBP.StudyFit.domain.TeamMember;
import com.DBP.StudyFit.domain.TeamMemberRole;
import com.DBP.StudyFit.domain.TeamSchedule;
import com.DBP.StudyFit.dto.AttendanceForm;
import com.DBP.StudyFit.dto.AttendanceInput;
import org.springframework.stereotype.Service;

import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
public class AttendanceManager {

    private final AttendanceDAO attendanceDAO;
    private final TeamMemberDAO teamMemberDAO;

    public AttendanceManager(AttendanceDAO attendanceDAO, TeamMemberDAO teamMemberDAO) {
        this.attendanceDAO = attendanceDAO;
        this.teamMemberDAO = teamMemberDAO;
    }

    public List<TeamMember> getMembers(Integer teamId) {
        try (Connection conn = new JDBCUtil().getConnection()) {
            return teamMemberDAO.findMembersByTeamId(conn, teamId);
        } catch (SQLException e) {
            throw new IllegalStateException("팀원 목록 조회 중 DB 오류가 발생했습니다.", e);
        }
    }

    public AttendanceForm getAttendanceSheet(TeamSchedule schedule, List<TeamMember> members) {
        Map<Integer, AttendanceStatus> recorded = new HashMap<>();
        for (Attendance attendance : attendanceDAO.findBySchedule(schedule.getTeamScheduleId())) {
            recorded.put(attendance.getMember().getMemberId(), attendance.getStatus());
        }

        List<AttendanceInput> entries = new ArrayList<>();
        for (TeamMember member : members) {
            AttendanceStatus status = recorded.get(member.getMemberId());
            entries.add(new AttendanceInput(member.getMemberId(), status == null ? "" : status.name()));
        }
        return new AttendanceForm(schedule.getTeamScheduleId(), entries);
    }

    public Map<String, String> saveAttendance(TeamSchedule schedule, Integer userId,
                                              List<TeamMember> members, AttendanceForm form) {
        Map<String, String> errors = new LinkedHashMap<>();
        Map<Integer, TeamMember> memberById = new HashMap<>();
        for (TeamMember member : members) {
            memberById.put(member.getMemberId(), member);
        }

        List<AttendanceInput> entries = form == null ? null : form.getAttendanceEntries();
        List<Attendance> toSave = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        LocalDateTime now = LocalDateTime.now();
        TeamMember recorder = new TeamMember(schedule.getTeam().getTeamId(), userId,
                TeamMemberRole.LEADER, null);

        if (entries != null) {
            for (int i = 0; i < entries.size(); i++) {
                AttendanceInput entry = entries.get(i);
                if (entry == null || entry.isBlank()) {
                    continue; // 미기록: 검사·저장 대상 아님
                }

                TeamMember member = entry.getMemberId() == null ? null : memberById.get(entry.getMemberId());
                if (member == null) {
                    errors.put(key(i, "memberId"), "이 팀의 팀원이 아닙니다.");
                } else if (!seen.add(entry.getMemberId())) {
                    errors.put(key(i, "memberId"), "같은 팀원이 중복되었습니다.");
                }

                AttendanceStatus status = parseStatus(entry.getStatus());
                if (status == null) {
                    errors.put(key(i, "status"), "올바른 출석 상태를 선택해 주세요.");
                }

                if (member != null && status != null && !errors.containsKey(key(i, "memberId"))) {
                    Attendance attendance = new Attendance();
                    attendance.setSchedule(schedule);
                    attendance.setMember(member);
                    attendance.record(recorder, status, now);
                    toSave.add(attendance);
                }
            }
        }

        if (errors.isEmpty() && toSave.isEmpty()) {
            errors.put("attendanceEntries", "저장할 출석 상태를 선택해 주세요.");
        }
        if (!errors.isEmpty()) {
            return errors;
        }

        attendanceDAO.upsertAll(toSave);
        return errors;
    }

    private static String key(int index, String field) {
        return "attendanceEntries[" + index + "]." + field;
    }

    // 잘못된 값은 null 로 돌려주고, 입력 오류로 처리한다.
    private static AttendanceStatus parseStatus(String value) {
        try {
            return AttendanceStatus.from(value);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}