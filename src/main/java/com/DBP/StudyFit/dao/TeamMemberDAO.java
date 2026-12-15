package com.DBP.StudyFit.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.DBP.StudyFit.JDBCUtil;
import com.DBP.StudyFit.domain.Team;
import com.DBP.StudyFit.domain.TeamMember;
import com.DBP.StudyFit.domain.TeamMemberRole;
import com.DBP.StudyFit.domain.User;
import org.springframework.stereotype.Repository;

@Repository
public class TeamMemberDAO {
    private static final String INSERT_SQL =
            "INSERT INTO team_member " +
                    "(team_member_id, team_id, member_id, role, joined_at) " +
                    "VALUES (seq_team_member.NEXTVAL, ?, ?, ?, SYSTIMESTAMP)";

    // 팀 생성 직후 생성자를 팀장으로 등록
    public int insertLeader(Connection conn, Integer teamId, Integer memberId)
            throws SQLException {
        return insert(conn, teamId, memberId, TeamMemberRole.LEADER);
    }

    // 가입 승인 처리 중 신청자를 일반 팀원으로 등록
    public int insertMember(Connection conn, Integer teamId, Integer memberId)
            throws SQLException {
        return insert(conn, teamId, memberId, TeamMemberRole.MEMBER);
    }

    private int insert(Connection conn, Integer teamId, Integer memberId, TeamMemberRole role)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(INSERT_SQL)) {
            ps.setLong(1, teamId);
            ps.setLong(2, memberId);
            ps.setString(3, role.name());
            return ps.executeUpdate();
        }
    }

    // 특정 팀에서 회원의 소속 정보를 조회
    public Optional<TeamMember> findByTeamIdAndMemberId(
            Connection conn, Integer teamId, Integer memberId) throws SQLException {
        String sql = "SELECT team_id, member_id, role, joined_at " +
                "FROM team_member WHERE team_id = ? AND member_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teamId);
            ps.setLong(2, memberId);
            try (ResultSet rs = ps.executeQuery()) { // 없을 경우
                return rs.next() ? Optional.of(mapTeamMember(rs)) : Optional.empty();
            }
        }
    }

    // 팀원 목록(회원 이름 포함)을 팀장 우선, 가입 일시순으로 조회
    public List<TeamMember> findMembersByTeamId(Connection conn, Integer teamId)
            throws SQLException {
        String sql =
                "SELECT tm.team_id, tm.member_id, tm.role, tm.joined_at, m.member_name " +
                        "FROM team_member tm JOIN member m ON m.member_id = tm.member_id " +
                        "WHERE tm.team_id = ? " +
                        "ORDER BY CASE WHEN tm.role = 'LEADER' THEN 0 ELSE 1 END, " +
                        "tm.joined_at, tm.member_id";
        List<TeamMember> members = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeamMember member = mapTeamMember(rs);
                    User user = new User();
                    user.setName(rs.getString("member_name"));
                    member.setUser(user);
                    members.add(member);
                }
            }
        }
        return members;
    }

    // 회원이 소속된 팀(팀 제목 포함)을 최근 가입순으로 조회
    public List<TeamMember> findTeamsByMemberId(Connection conn, Integer memberId)
            throws SQLException {
        String sql =
                "SELECT tm.team_id, tm.member_id, tm.role, tm.joined_at, t.title AS team_title " +
                        "FROM team_member tm JOIN team t ON t.team_id = tm.team_id " +
                        "WHERE tm.member_id = ? " +
                        "ORDER BY tm.joined_at DESC, tm.team_id DESC";
        List<TeamMember> teams = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    TeamMember member = mapTeamMember(rs);
                    Team team = new Team();
                    team.setTitle(rs.getString("team_title"));
                    member.setTeam(team);
                    teams.add(member);
                }
            }
        }
        return teams;
    }

    // 가입 여부 사전 확인용. 중복 등록 최종 방지는 DB UNIQUE 제약이 담당
    public boolean existsByTeamIdAndMemberId(Connection conn, Integer teamId, Integer memberId)
            throws SQLException {
        String sql = "SELECT COUNT(*) FROM team_member " +
                "WHERE team_id = ? AND member_id = ?";
        return countMembership(conn, sql, teamId, memberId) > 0;
    }

    // 해당 회원이 지정한 팀의 팀장인지 확인
    public boolean isLeader(Integer teamId, Integer memberId) {
        JDBCUtil jdbcUtil = new JDBCUtil();   // 메서드마다 새로 만든다
        String sql = "SELECT COUNT(*) FROM team_member " +
                "WHERE team_id = ? AND member_id = ? AND role = 'LEADER'";
        jdbcUtil.setSqlAndParameters(sql, new Object[] {teamId, memberId});
        try {
            ResultSet rs = jdbcUtil.executeQuery();
            if (rs == null) {   // JDBCUtil.executeQuery는 실패하면 null을 반환한다
                throw new IllegalStateException("팀장 여부 조회 중 DB 오류가 발생했습니다.");
            }
            return rs.next() && rs.getInt(1) > 0;
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalStateException("팀장 여부 조회 중 DB 오류가 발생했습니다.", e);
        } finally {
            jdbcUtil.close();
        }
    }

    // 팀장을 포함한 현재 팀 인원수를 반환한다.
    public int countByTeamId(Connection conn, Integer teamId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM team_member WHERE team_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teamId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("팀 인원수 조회 결과가 없습니다.");
                }
                return rs.getInt(1);
            }
        }
    }

    private int countMembership(Connection conn, String sql, Integer teamId, Integer memberId)
            throws SQLException {
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, teamId);
            ps.setLong(2, memberId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new SQLException("팀 소속 개수 조회 결과가 없습니다.");
                }
                return rs.getInt(1);
            }
        }
    }

    // domain.TeamMember 필드 타입(Integer teamId, Integer memberId, TeamMemberRole role)에 맞춰 매핑한다.
    private TeamMember mapTeamMember(ResultSet rs) throws SQLException {
        return new TeamMember(
                rs.getInt("team_id"),
                rs.getInt("member_id"),
                TeamMemberRole.valueOf(rs.getString("role")),
                readDateTime(rs, "joined_at"));
    }

    private LocalDateTime readDateTime(ResultSet rs, String column) throws SQLException {
        Timestamp value = rs.getTimestamp(column);
        return value == null ? null : value.toLocalDateTime();
    }

    // 구성원이면 소속 정보를, 아니면(또는 DB 오류면) Optional.empty() 를 반환한다.
    public Optional<TeamMember> findByTeamIdAndMemberId(Integer teamId, Integer memberId) {
        JDBCUtil jdbcUtil = new JDBCUtil();   // 메서드마다 새로 만든다 (싱글톤 DAO 필드에 두지 않는다)
        String sql = "SELECT team_id, member_id, role, joined_at " +
                "FROM team_member WHERE team_id = ? AND member_id = ?";
        jdbcUtil.setSqlAndParameters(sql, new Object[] {teamId, memberId});
        try {
            ResultSet rs = jdbcUtil.executeQuery();
            if (rs == null) {   // JDBCUtil.executeQuery는 실패하면 null을 반환한다
                throw new IllegalStateException("팀원 조회 중 DB 오류가 발생했습니다.");
            }
            return rs.next() ? Optional.of(mapTeamMember(rs)) : Optional.empty();
        } catch (IllegalStateException e) {
            throw e;
        } catch (Exception e) {
            e.printStackTrace();
            throw new IllegalStateException("팀원 조회 중 DB 오류가 발생했습니다.", e);
        } finally {
            jdbcUtil.close();
        }
    }

     // 팀 구성원의 회원 ID 목록을 가입 순으로 조회한다. (공통 가능 시간의 미등록 팀원 판별용)
     // 구성원이 없으면 빈 리스트, DB 오류가 나면 null 을 반환한다.
    public List<Long> findMemberIdsByTeamId(Integer teamId) {
        JDBCUtil jdbcUtil = new JDBCUtil();   // 메서드마다 새로 만든다
        String sql = "SELECT member_id FROM team_member WHERE team_id = ? ORDER BY joined_at, member_id";
        jdbcUtil.setSqlAndParameters(sql, new Object[] {teamId});
        try {
            ResultSet rs = jdbcUtil.executeQuery();
            if (rs == null) {   // JDBCUtil.executeQuery는 실패하면 null을 반환한다
                return null;
            }
            List<Long> memberIds = new ArrayList<>();
            while (rs.next()) {
                memberIds.add(rs.getLong("member_id"));
            }
            return memberIds;
        } catch (Exception ex) {
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return null;
    }
}