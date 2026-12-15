package com.DBP.StudyFit.dto;


public class AttendanceInput {
    private Integer memberId;     // 출석 대상 팀원의 회원 ID (TeamMember.memberId 와 같은 타입)
    private String status;     // PRESENT / LATE / ABSENT, 비어 있으면 미기록

    public AttendanceInput() {
    }

    public AttendanceInput(Integer memberId, String status) {
        this.memberId = memberId;
        this.status = status;
    }

    public boolean isBlank() {
        return status == null || status.trim().isEmpty();
    }

    public Integer getMemberId() {
        return memberId;
    }

    public void setMemberId(Integer memberId) {
        this.memberId = memberId;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}