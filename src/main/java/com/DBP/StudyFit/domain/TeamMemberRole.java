package com.DBP.StudyFit.domain;


public enum TeamMemberRole {
    LEADER,   // 팀장
    MEMBER;   // 팀원

    public static TeamMemberRole from(String value) {
        return value == null ? null : TeamMemberRole.valueOf(value.trim().toUpperCase());
    }
}