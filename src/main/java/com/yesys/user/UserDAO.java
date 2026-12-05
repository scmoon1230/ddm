package com.yesys.user;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class UserDAO {
    public Integer getPagePreference(String id, String mode) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserMapper.class).selectPagePreference(id, mode);
        }
    }
    public void updatePagePreference(String id, String mode, int size) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
            session.getMapper(UserMapper.class).updatePagePreference(id, mode, size);
        }
    }

	// 개수
	public int getCount(UserDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(UserMapper.class).selectUserCount(search);
		}
	}

	// 목록
	public List<UserDTO> getList(UserDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(UserMapper.class).selectUserList(page);
		}
	}

	// 상세
	public UserDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(UserMapper.class).selectUserDetail(id);
		}
	}

    public UserDTO getByLoginId(String loginId) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserMapper.class).selectUserByLoginId(loginId);
        }
    }
	// 등록
	public void insert(UserDTO user) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(UserMapper.class).insertUser(user);
		}
	}

	// 수정
	public void update(UserDTO user) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(UserMapper.class).updateUser(user);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(UserMapper.class).deleteUser(id);
		}
	}
}