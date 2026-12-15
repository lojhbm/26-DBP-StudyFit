package com.DBP.StudyFit.manager;

import java.sql.Connection;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.DBP.StudyFit.dao.StudyProfileDAO;
import com.DBP.StudyFit.domain.StudyProfile;
import com.DBP.StudyFit.domain.StudyType;

// 학습 성향 설문, 재검사, 설문 결과 조회
@Service
public class StudyProfileManager {
    private final StudyProfileDAO profileDAO;

    public StudyProfileManager(StudyProfileDAO profileDAO) {
        this.profileDAO = profileDAO;
    }

    // 첫 설문 결과 저장
    // - 이미 설문을 했으면 IllegalStateException (재검사)
    // - 미응답 항목이 있으면 IllegalArgumentException
    // 계산된 StudyType을 반환함
    public StudyType createProfile(StudyProfile profile) throws SQLException {
        if (hasProfile(profile.getUserId())) {
            throw new IllegalStateException("이미 학습 성향 설문을 완료했습니다. 재검사를 이용해 주세요.");
        }

        StudyType type = new StudyType();
        type.calculateType(profile);  // 미응답 검사 + 유형 계산
        profile.setStudyType(type);

        if (profileDAO.create(profile) == 0) {
            throw new SQLException("설문 결과 저장 중 오류가 발생했습니다.");
        }
        return type;
    }

    // 새 응답으로 유형을 다시 계산해서 덮어씀
    // 새로 계산된 StudyType을 반환함
    public StudyType retakeSurvey(int userId, String studyTime, String activityMode,
                                  String planningStyle, String studyIntensity,
                                  String communicationStyle, String studyMethod)
            throws SQLException {
        if (!hasProfile(userId)) {
            throw new IllegalStateException("아직 학습 성향 설문을 하지 않았습니다.");
        }

        StudyProfile profile = new StudyProfile();
        profile.setUserId(userId);
        profile.updateProfile(studyTime, activityMode, planningStyle,
                studyIntensity, communicationStyle, studyMethod);  // 값 갱신 + 유형 재계산

        if (profileDAO.update(profile) == 0) {
            throw new SQLException("재검사 결과 저장 중 오류가 발생했습니다.");
        }
        return profile.getStudyType();
    }

    // 회원번호로 설문 결과 조회 (설문 결과 화면, 마이페이지)
    public StudyProfile findProfile(int userId) {
        return profileDAO.findProfileByUserId(userId);
    }

    public StudyProfile findProfile(Connection connection, int userId) throws SQLException {
        return profileDAO.findProfileByUserId(connection, userId);
    }

    // 설문 완료 여부
    public boolean hasProfile(int userId) {
        return findProfile(userId) != null;
    }
}
