package com.DBP.StudyFit.manager;

import com.DBP.StudyFit.dao.GoalDAO;
import com.DBP.StudyFit.dao.TeamMemberDAO;
import com.DBP.StudyFit.domain.Goal;
import com.DBP.StudyFit.domain.GoalScope;
import com.DBP.StudyFit.domain.Team;
import com.DBP.StudyFit.domain.TeamMember;
import com.DBP.StudyFit.dto.GoalForm;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
public class GoalManager {
    static final int MAX_TITLE = 200;
    static final int MAX_DESCRIPTION = 2000;

    private final GoalDAO goalDAO;
    private final TeamMemberDAO teamMemberDAO;

    public GoalManager(GoalDAO goalDAO, TeamMemberDAO teamMemberDAO) {
        this.goalDAO = goalDAO;
        this.teamMemberDAO = teamMemberDAO;
    }

    public List<Goal> getGoals(Integer teamId, GoalScope scope, Integer userId) {
        requireScope(scope);
        return goalDAO.findByScope(teamId, scope, scope == GoalScope.PERSONAL ? userId : null);
    }

    public Goal getGoal(Integer goalId) {
        Goal goal = goalDAO.findById(goalId);
        if (goal == null) {
            throw new IllegalArgumentException("목표를 찾을 수 없습니다.");
        }
        return goal;
    }

    public boolean canCreateGoal(Integer teamId, GoalScope scope, Integer userId) {
        requireScope(scope);
        Optional<TeamMember> member = findMember(teamId, userId);
        if (!member.isPresent()) {
            return false;
        }
        return scope == GoalScope.PERSONAL || member.get().isLeader();
    }

    public void validateCreatePermission(Integer teamId, GoalScope scope, Integer userId) {
        requireScope(scope);
        Optional<TeamMember> member = findMember(teamId, userId);
        if (!member.isPresent()) {
            throw new SecurityException("해당 팀의 팀원이 아닙니다.");
        }
        if (scope == GoalScope.TEAM && !member.get().isLeader()) {
            throw new SecurityException("팀 목표는 팀장만 등록할 수 있습니다.");
        }
    }

    public void validateManagePermission(Goal goal, Integer userId) {
        Optional<TeamMember> member = findMember(goal.getTeam().getTeamId(), userId);
        if (!member.isPresent()) {
            throw new SecurityException("해당 팀의 팀원이 아닙니다.");
        }
        if (goal.isTeamGoal()) {
            if (!member.get().isLeader()) {
                throw new SecurityException("팀 목표는 팀장만 변경할 수 있습니다.");
            }
        } else if (!goal.isOwnedBy(userId)) {
            throw new SecurityException("개인 목표는 본인만 변경할 수 있습니다.");
        }
    }

    public Map<String, String> createGoal(Integer teamId, GoalScope scope, Integer userId, GoalForm form) {
        requireScope(scope);
        Map<String, String> errors = new LinkedHashMap<>();
        String title = blankToNull(form == null ? null : form.getTitle());
        String description = blankToNull(form == null ? null : form.getDescription());
        validate(title, description, form == null ? null : form.getDueDate(), errors);
        if (!errors.isEmpty()) {
            return errors;
        }

        Team team = new Team();
        team.setTeamId(teamId);
        TeamMember creator = new TeamMember(teamId, userId, null, null);
        TeamMember owner = (scope == GoalScope.PERSONAL) ? creator : null;

        goalDAO.insert(new Goal(team, owner, creator, title, description, scope, form.getDueDate()));
        return errors;
    }

    private void validate(String title, String description, LocalDate dueDate, Map<String, String> errors) {
        if (title == null) {
            errors.put("title", "목표 제목을 입력해 주세요.");
        } else if (title.length() > MAX_TITLE) {
            errors.put("title", "목표 제목은 " + MAX_TITLE + "자 이내로 입력해 주세요.");
        }
        if (description != null && description.length() > MAX_DESCRIPTION) {
            errors.put("description", "설명은 " + MAX_DESCRIPTION + "자 이내로 입력해 주세요.");
        }
        if (dueDate == null) {
            errors.put("dueDate", "마감일을 입력해 주세요.");
        }
    }

    public void updateAchievement(Integer goalId, boolean achieved) {
        if (!goalDAO.updateAchievement(goalId, achieved)) {
            throw new IllegalStateException("목표 달성 여부 변경에 실패했습니다.");
        }
    }

    private static void requireScope(GoalScope scope) {
        if (scope == null) {
            throw new IllegalArgumentException("목표 범위가 필요합니다.");
        }
    }

    private Optional<TeamMember> findMember(Integer teamId, Integer userId) {
        return teamMemberDAO.findByTeamIdAndMemberId(teamId, userId);
    }

    private static String blankToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}