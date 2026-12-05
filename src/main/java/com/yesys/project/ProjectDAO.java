package com.yesys.project;

import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.yesys.comm.MyBatisUtil;

public class ProjectDAO {

	// 개수
	public int getCount(ProjectDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ProjectMapper.class).selectProjectCount(search);
		}
	}

	// 목록
	public List<ProjectDTO> getList(ProjectDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ProjectMapper.class).selectProjectList(page);
		}
	}

	// 등록
	public ProjectDTO getDetail(ProjectDTO key) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ProjectMapper.class).selectProjectDetail(key);
		}
	}

	// 등록
	public void insert(ProjectDTO project) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ProjectMapper.class).insertProject(project);
		}
	}

	// 수정
	public void update(ProjectDTO project) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ProjectMapper.class).updateProject(project);
		}
	}

	// 삭제
	public void delete(ProjectDTO key) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ProjectMapper.class).deleteProject(key);
		}
	}
}