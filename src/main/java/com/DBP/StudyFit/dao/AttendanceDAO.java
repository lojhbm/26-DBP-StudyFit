package com.DBP.StudyFit.dao;

import com.DBP.StudyFit.JDBCUtil;
import com.DBP.StudyFit.domain.Attendance;
import com.DBP.StudyFit.domain.AttendanceStatus;
import com.DBP.StudyFit.domain.Team;
import com.DBP.StudyFit.domain.TeamMember;
import com.DBP.StudyFit.domain.TeamSchedule;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AttendanceDAO {

    public List<Attendance> findBySchedule(Integer scheduleId) {
        JDBCUtil jdbcUtil = new JDBCUtil();
        String query = "SELECT attendance_id, schedule_id, member_id, attendance_status, recorded_at, team_id " +
                "FROM attendance_record WHERE schedule_id = ? ORDER BY member_id";
        jdbcUtil.setSqlAndParameters(query, new Object[] {scheduleId});

        try {
            ResultSet rs = jdbcUtil.executeQuery();
            if (rs == null) {
                throw new IllegalStateException("출석 기록 조회 중 DB 오류가 발생했습니다.");
            }
            List<Attendance> records = new ArrayList<>();
            while (rs.next()) {
                records.add(map(rs));
            }
            return records;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalStateException("출석 기록 조회 중 DB 오류가 발생했습니다.", e);
        } finally {
            jdbcUtil.close();
        }
    }

    public List<Attendance> findByTeamAndUser(Integer teamId, Integer memberId) {
        JDBCUtil jdbcUtil = new JDBCUtil();
        String query = "SELECT attendance_id, schedule_id, member_id, attendance_status, recorded_at, team_id " +
                "FROM attendance_record WHERE team_id = ? AND member_id = ? ORDER BY schedule_id";
        jdbcUtil.setSqlAndParameters(query, new Object[] {teamId, memberId});

        try {
            ResultSet rs = jdbcUtil.executeQuery();
            if (rs == null) { // JDBCUtil.executeQuery()는 실패하면 예외 대신 null 을 반환한다.
                throw new IllegalStateException("팀원 출석 기록 조회 중 DB 오류가 발생했습니다.");
            }
            List<Attendance> records = new ArrayList<>();
            while (rs.next()) {
                records.add(map(rs));
            }
            return records;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalStateException("팀원 출석 기록 조회 중 DB 오류가 발생했습니다.", e);
        } finally {
            jdbcUtil.close();
        }
    }

    public List<Attendance> findByUser(Integer memberId) {
        if (memberId == null) {
            throw new IllegalArgumentException("출석 기록 조회에는 회원 ID가 필요합니다.");
        }

        JDBCUtil jdbcUtil = new JDBCUtil();
        String query = "SELECT attendance_id, schedule_id, member_id, attendance_status, recorded_at, team_id " +
                "FROM attendance_record WHERE member_id = ? ORDER BY team_id, schedule_id";
        jdbcUtil.setSqlAndParameters(query, new Object[] {memberId});

        try {
            ResultSet rs = jdbcUtil.executeQuery();
            if (rs == null) { // JDBCUtil.executeQuery()는 실패하면 예외 대신 null 을 반환한다.
                throw new IllegalStateException("회원 출석 기록 조회 중 DB 오류가 발생했습니다.");
            }
            List<Attendance> records = new ArrayList<>();
            while (rs.next()) {
                records.add(map(rs));
            }
            return records;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalStateException("회원 출석 기록 조회 중 DB 오류가 발생했습니다.", e);
        } finally {
            jdbcUtil.close();
        }
    }

    public void upsertAll(List<Attendance> attendances) {
        if (attendances == null || attendances.isEmpty()) {
            return;
        }
        for (Attendance attendance : attendances) {
            requireComplete(attendance);
        }

        JDBCUtil jdbcUtil = new JDBCUtil();
        String update = "UPDATE attendance_record SET attendance_status = ?, recorded_at = ? " +
                "WHERE schedule_id = ? AND member_id = ?";
        String insert = "INSERT INTO attendance_record " +
                "(attendance_id, schedule_id, member_id, attendance_status, recorded_at, team_id) " +
                "VALUES (seq_attendance_record.NEXTVAL, ?, ?, ?, ?, ?)";

        try {
            for (Attendance attendance : attendances) {
                Integer scheduleId = attendance.getSchedule().getTeamScheduleId();
                Integer memberId = attendance.getMember().getMemberId();
                String statusCode = attendance.getStatus().getCode();
                Timestamp recordedAt = Timestamp.valueOf(attendance.getRecordedAt());

                jdbcUtil.setSqlAndParameters(update, new Object[] {statusCode, recordedAt, scheduleId, memberId});
                int updated = jdbcUtil.executeUpdate();
                if (updated == 0) { // 기록이 없던 팀원 → 새로 등록
                    Integer teamId = attendance.getSchedule().getTeam().getTeamId();
                    jdbcUtil.setSqlAndParameters(insert,
                            new Object[] {scheduleId, memberId, statusCode, recordedAt, teamId});
                    if (jdbcUtil.executeUpdate() != 1) {
                        throw new IllegalStateException("출석 기록 저장 결과가 올바르지 않습니다.");
                    }
                } else if (updated != 1) {
                    throw new IllegalStateException("출석 기록 수정 결과가 올바르지 않습니다.");
                }
            }
            jdbcUtil.commit();

        } catch (IllegalStateException e) {
            jdbcUtil.rollback();
            throw e;
        } catch (Exception e) {
            jdbcUtil.rollback();
            e.printStackTrace();
            throw new IllegalStateException("출석 기록 저장 중 DB 오류가 발생했습니다.", e);
        } finally {
            jdbcUtil.close();
        }
    }

    private void requireComplete(Attendance attendance) {
        if (attendance == null
                || attendance.getSchedule() == null || attendance.getSchedule().getTeamScheduleId() == null
                || attendance.getSchedule().getTeam() == null
                || attendance.getMember() == null || attendance.getMember().getMemberId() == null
                || attendance.getStatus() == null
                || attendance.getRecordedAt() == null) {
            throw new IllegalArgumentException("출석 기록에는 일정, 팀, 팀원, 출석 상태, 기록 시각이 필요합니다.");
        }
    }

    private Attendance map(ResultSet rs) throws Exception {
        int teamId = rs.getInt("team_id");
        Team team = new Team();
        team.setTeamId(teamId);

        TeamSchedule schedule = new TeamSchedule();
        schedule.setTeamScheduleId(rs.getInt("schedule_id"));
        schedule.setTeam(team);

        Attendance attendance = new Attendance();
        attendance.setAttendanceId(rs.getInt("attendance_id"));
        attendance.setSchedule(schedule);
        attendance.setMember(new TeamMember(teamId, rs.getInt("member_id"), null, null));
        attendance.setStatus(AttendanceStatus.fromCode(rs.getString("attendance_status")));
        attendance.setRecordedAt(rs.getTimestamp("recorded_at").toLocalDateTime());
        return attendance;
    }
}