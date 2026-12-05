package com.yesys.agency;

import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.yesys.comm.MyBatisUtil;

public class AgencyDAO {

	// 개수
	public int getCount(AgencyDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(AgencyMapper.class).selectAgencyCount(search);
		}
	}

	// 목록
	public List<AgencyDTO> getList(AgencyDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(AgencyMapper.class).selectAgencyList(page);
		}
	}

	// 상세
	public AgencyDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			AgencyDTO key = new AgencyDTO();
			key.setId(id);
			return session.getMapper(AgencyMapper.class).selectAgencyDetail(key);
		}
	}

	// 등록
	public void insert(AgencyDTO agency) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(AgencyMapper.class).insertAgency(agency);
		}
	}

	// 수정
	public void update(AgencyDTO agency) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(AgencyMapper.class).updateAgency(agency);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			AgencyDTO key = new AgencyDTO();
			key.setId(id);
			session.getMapper(AgencyMapper.class).deleteAgency(key);
		}
	}
}