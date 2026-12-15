package com.DBP.StudyFit.domain;

import java.time.LocalDateTime;

public class Attendance {

    private Integer attendanceId;
    private TeamSchedule schedule;
    private TeamMember member;       // 출석 대상 팀원
    private AttendanceStatus status;
    private TeamMember recordedBy;   // 기록한 팀장
    private LocalDateTime recordedAt;

    // MyBatis / JDBC 매핑용 기본 생성자
    public Attendance() {
    }

    public Attendance(TeamSchedule schedule, TeamMember member, AttendanceStatus status,
                      TeamMember recordedBy, LocalDateTime recordedAt) {
        this.schedule = schedule;
        this.member = member;
        this.status = status;
        this.recordedBy = recordedBy;
        this.recordedAt = recordedAt;
    }

    public void record(TeamMember actor, AttendanceStatus status, LocalDateTime at) {
        if (actor == null || status == null || at == null) {
            throw new IllegalArgumentException("기록자, 출석 상태, 기록 시각은 필수입니다.");
        }
        this.recordedBy = actor;
        this.status = status;
        this.recordedAt = at;
    }

    public boolean isFor(Integer memberId) {
        return member != null && member.getMemberId() != null
                && memberId != null && member.getMemberId().longValue() == memberId.longValue();
    }

    public Integer getAttendanceId() {
        return attendanceId;
    }

    public void setAttendanceId(Integer attendanceId) {
        this.attendanceId = attendanceId;
    }

    public TeamSchedule getSchedule() {
        return schedule;
    }

    public void setSchedule(TeamSchedule schedule) {
        this.schedule = schedule;
    }

    public TeamMember getMember() {
        return member;
    }

    public void setMember(TeamMember member) {
        this.member = member;
    }

    public AttendanceStatus getStatus() {
        return status;
    }

    public void setStatus(AttendanceStatus status) {
        this.status = status;
    }

    public TeamMember getRecordedBy() {
        return recordedBy;
    }

    public void setRecordedBy(TeamMember recordedBy) {
        this.recordedBy = recordedBy;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime recordedAt) {
        this.recordedAt = recordedAt;
    }
}