package com.DBP.StudyFit.manager;

import java.sql.Connection;
import java.sql.SQLException;

import org.springframework.stereotype.Service;

import com.DBP.StudyFit.JDBCUtil;
import com.DBP.StudyFit.dao.JoinApplicationDAO;
import com.DBP.StudyFit.dao.UserDAO;
import com.DBP.StudyFit.domain.User;
import com.DBP.StudyFit.exception.*;
// 회원가입, 로그인, 회원 정보 조회·수정, 회원 탈퇴
@Service
public class UserManager {
    private final UserDAO userDAO;
    private final JoinApplicationDAO joinApplicationDAO;

    public UserManager(UserDAO userDAO, JoinApplicationDAO joinApplicationDAO) {
        this.userDAO = userDAO;
        this.joinApplicationDAO = joinApplicationDAO;
    }

    // 이메일·학번 중복 검사 후 회원 저장
    // 생성된 회원번호를 반환
    public int create(User user) throws SQLException, ExistingUserException {
        if (userDAO.existingEmail(user.getEmail())) {
            throw new ExistingUserException("이미 가입된 이메일입니다.");
        }
        if (userDAO.existingStudentId(user.getStudentId())) {
            throw new ExistingUserException("이미 가입된 학번입니다.");
        }

        int newId = userDAO.create(user);
        if (newId == -1) {
            throw new SQLException("회원가입 처리 중 오류가 발생했습니다.");
        }
        return newId;
    }

    // 이메일로 회원을 찾고 탈퇴 여부와 비밀번호를 확인함
    // 성공하면 User 객체를 반환함 (세션에 저장)
    public User login(String email, String password)
            throws UserNotFoundException, PasswordMismatchException {
        User user = userDAO.findUserByEmail(email);
        if (user == null || isWithdrawn(user)) {
            throw new UserNotFoundException("존재하지 않는 회원입니다.");
        }
        if (!user.getPassword().equals(password)) {
            throw new PasswordMismatchException("비밀번호가 일치하지 않습니다.");
        }
        return user;
    }

    // 회원번호로 회원 조회 (마이페이지, 프로필 수정 폼)
    // 없거나 탈퇴한 회원이면 예외 발생
    public User findUser(int userId) throws UserNotFoundException {
        User user = userDAO.findUserById(userId);
        if (user == null || isWithdrawn(user)) {
            throw new UserNotFoundException("존재하지 않는 회원입니다.");
        }
        return user;
    }

    // 이름, 성별, 전공 수정
    // 수정된 행 수를 반환함
    public int update(User user) throws SQLException {
        int result = userDAO.update(user);
        if (result == 0) {
            throw new SQLException("회원 정보 수정 중 오류가 발생했습니다.");
        }
        return result;
    }

    // 현재 비밀번호 확인 후 새 비밀번호로 변경
    public int changePassword(int userId, String currentPassword, String newPassword)
            throws SQLException, UserNotFoundException, PasswordMismatchException {
        checkPassword(userId, currentPassword);

        int result = userDAO.changePassword(userId, newPassword);
        if (result == 0) {
            throw new SQLException("비밀번호 변경 중 오류가 발생했습니다.");
        }
        return result;
    }

    // 비밀번호 확인 후 대기 중인 가입 신청 거절과 회원 비활성화를 한 트랜잭션으로 처리
    public int withdraw(int userId, String password)
            throws SQLException, UserNotFoundException, PasswordMismatchException {
        checkPassword(userId, password);

        try (Connection conn = new JDBCUtil().getConnection()) {
            conn.setAutoCommit(false);
            try {
                joinApplicationDAO.rejectPendingByMember(conn, userId);

                int result = userDAO.withdraw(conn, userId);
                if (result == 0) {
                    throw new IllegalStateException("이미 탈퇴했거나 존재하지 않는 회원입니다.");
                }
                conn.commit();
                return result;
            } catch (SQLException | RuntimeException e) {
                conn.rollback();
                throw e;
            }
        }
    }

    // 입력한 비밀번호가 회원의 비밀번호와 같은지 확인 (비밀번호 변경, 탈퇴)
    private void checkPassword(int userId, String password)
            throws UserNotFoundException, PasswordMismatchException {
        User user = findUser(userId);
        if (!user.getPassword().equals(password)) {
            throw new PasswordMismatchException("비밀번호가 일치하지 않습니다.");
        }
    }

    // 탈퇴한 회원인지 확인
    private boolean isWithdrawn(User user) {
        return "W".equals(user.getStatus());
    }
}
