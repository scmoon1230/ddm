package com.yesys.projectrun;

import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.yesys.comm.MyBatisUtil;

public class ProjectRunDAO {

	// 개수
	public int getCount(ProjectRunDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ProjectRunMapper.class).selectProjectRunCount(search);
		}
	}

	// 목록
	public List<ProjectRunDTO> getList(ProjectRunDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ProjectRunMapper.class).selectProjectRunList(page);
		}
	}

	// 상세
	public ProjectRunDTO getDetail(ProjectRunDTO key) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ProjectRunMapper.class).selectProjectRunDetail(key);
		}
	}

	// 등록
	public void insert(ProjectRunDTO projectRun) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ProjectRunMapper.class).insertProjectRun(projectRun);
		}
	}

	// 수정
	public void update(ProjectRunDTO projectRun) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ProjectRunMapper.class).updateProjectRun(projectRun);
		}
	}

	// 삭제
	public void delete(ProjectRunDTO key) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ProjectRunMapper.class).deleteProjectRun(key);
		}
	}
}
