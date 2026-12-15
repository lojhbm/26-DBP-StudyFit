package com.DBP.StudyFit.dao;
import com.DBP.StudyFit.JDBCUtil;
import com.DBP.StudyFit.domain.StudyProfile;
import com.DBP.StudyFit.domain.StudyType;
import org.springframework.stereotype.Repository;

import java.sql.*;

@Repository
public class StudyProfileDAO {

    // 첫 설문 결과 저장 (학습 성향 설문)
    // updated_at은 DEFAULT SYSDATE로 자동 입력됨
    // 저장된 행 수를 반환함 (실패 시 0을 반환)
    public int create(StudyProfile profile) {
        JDBCUtil jdbcUtil = new JDBCUtil();
        StringBuffer insert = new StringBuffer();
        insert.append("INSERT INTO study_profile (member_id, study_time, activity_mode, planning_style, ");
        insert.append("study_intensity, communication_style, study_method, type_code) ");
        insert.append("VALUES (?, ?, ?, ?, ?, ?, ?, ?)");

        jdbcUtil.setSqlAndParameters(insert.toString(), new Object[] {
                profile.getUserId(), profile.getStudyTime(), profile.getActivityMode(),
                profile.getPlanningStyle(), profile.getStudyIntensity(),
                profile.getCommunicationStyle(), profile.getStudyMethod(), typeCodeOf(profile)});

        try {
            int result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
            return result;
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return 0;
    }

    public StudyProfile findProfileByUserId(int userId) {
        try (Connection connection = new JDBCUtil().getConnection()) {
            return findProfileByUserId(connection, userId);
        } catch (SQLException ex) {
            ex.printStackTrace();
            return null;
        }
    }

    public StudyProfile findProfileByUserId(Connection connection, int userId)
            throws SQLException {
        String sql = """
                SELECT member_id, study_time, activity_mode, planning_style,
                       study_intensity, communication_style, study_method,
                       type_code, updated_at
                FROM study_profile
                WHERE member_id = ?
                """;

        JDBCUtil jdbc = new JDBCUtil();
        jdbc.setSqlAndParameters(sql, new Object[] {userId});
        try (PreparedStatement statement = jdbc.prepareStatement(connection);
             ResultSet rows = statement.executeQuery()) {
            if (!rows.next()) {
                return null;
            }

            StudyProfile profile = new StudyProfile(
                    rows.getInt("member_id"),
                    rows.getString("study_time"),
                    rows.getString("activity_mode"),
                    rows.getString("planning_style"),
                    rows.getString("study_intensity"),
                    rows.getString("communication_style"),
                    rows.getString("study_method"));
            String typeCode = rows.getString("type_code");
            profile.setStudyType(StudyType.fromCode(typeCode == null ? null : typeCode.trim()));
            profile.setUpdatedAt(rows.getTimestamp("updated_at"));
            return profile;
        }
    }

    // 설문 재검사: 응답과 유형을 덮어쓰고 갱신 일시 기록
    // 수정된 행 수를 반환함 (실패 시 0을 반환)
    public int update(StudyProfile profile) {
        JDBCUtil jdbcUtil = new JDBCUtil();
        StringBuffer update = new StringBuffer();
        update.append("UPDATE study_profile SET study_time = ?, activity_mode = ?, planning_style = ?, ");
        update.append("study_intensity = ?, communication_style = ?, study_method = ?, ");
        update.append("type_code = ?, updated_at = SYSDATE ");
        update.append("WHERE member_id = ?");

        jdbcUtil.setSqlAndParameters(update.toString(), new Object[] {
                profile.getStudyTime(), profile.getActivityMode(), profile.getPlanningStyle(),
                profile.getStudyIntensity(), profile.getCommunicationStyle(), profile.getStudyMethod(),
                typeCodeOf(profile), profile.getUserId()});

        try {
            int result = jdbcUtil.executeUpdate();
            jdbcUtil.commit();
            return result;
        } catch (Exception ex) {
            jdbcUtil.rollback();
            ex.printStackTrace();
        } finally {
            jdbcUtil.close();
        }
        return 0;
    }

private String typeCodeOf(StudyProfile profile) {
        // StudyType 객체 → DB에 저장할 코드 문자열 (예: "101")
        return profile.getStudyType() == null ? null : profile.getStudyType().getTypeCode();
    }
}
