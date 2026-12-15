package com.DBP.StudyFit.domain;

import java.time.LocalDate;

public class Goal {

    private Integer goalId;
    private Team team;
    private TeamMember owner;        // PERSONAL 목표의 소유자, TEAM 목표는 null
    private TeamMember createdBy;
    private String title;
    private String description;
    private GoalScope scope;
    private LocalDate dueDate;
    private GoalStatus status = GoalStatus.IN_PROGRESS;

    public Goal() {
    }

    public Goal(Team team, TeamMember owner, TeamMember createdBy, String title,
                String description, GoalScope scope, LocalDate dueDate) {
        this.team = team;
        this.owner = owner;
        this.createdBy = createdBy;
        this.title = title;
        this.description = description;
        this.scope = scope;
        this.dueDate = dueDate;
    }

    // 달성 처리 (진행 중 → 달성)
    public void complete() {
        this.status = GoalStatus.COMPLETED;
    }

    //달성 취소 (달성 → 진행 중)
    public void reopen() {
        this.status = GoalStatus.IN_PROGRESS;
    }

    // 달성 여부 변경
    public void changeAchievement(boolean achieved) {
        if (achieved) {
            complete();
        } else {
            reopen();
        }
    }

    public boolean isCompleted() {
        return status == GoalStatus.COMPLETED;
    }

    public boolean isTeamGoal() {
        return scope == GoalScope.TEAM;
    }

    public boolean isPersonalGoal() {
        return scope == GoalScope.PERSONAL;
    }

    // 해당 회원이 이 목표의 소유자인지 확인한다. 소유자가 없는 목표(TEAM)는 항상 false.
    public boolean isOwnedBy(Integer memberId) {
        return owner != null && owner.getMemberId() != null && memberId != null
                && owner.getMemberId().longValue() == memberId.longValue();
    }

    public Integer getGoalId() {
        return goalId;
    }

    public void setGoalId(Integer goalId) {
        this.goalId = goalId;
    }

    public Team getTeam() {
        return team;
    }

    public void setTeam(Team team) {
        this.team = team;
    }

    public TeamMember getOwner() {
        return owner;
    }

    public void setOwner(TeamMember owner) {
        this.owner = owner;
    }

    public TeamMember getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(TeamMember createdBy) {
        this.createdBy = createdBy;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public GoalScope getScope() {
        return scope;
    }

    public void setScope(GoalScope scope) {
        this.scope = scope;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    public void setDueDate(LocalDate dueDate) {
        this.dueDate = dueDate;
    }

    public GoalStatus getStatus() {
        return status;
    }

    public void setStatus(GoalStatus status) {
        this.status = status;
    }
}