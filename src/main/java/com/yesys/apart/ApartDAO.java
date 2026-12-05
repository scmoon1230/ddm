package com.yesys.apart;

import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.yesys.comm.MyBatisUtil;

public class ApartDAO {

	public List<String> getAutoIdList() {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ApartMapper.class).selectApartAutoIdList();
		}
	}

	// 개수
	public int getCount(ApartDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ApartMapper.class).selectApartCount(search);
		}
	}

	// 목록
	public List<ApartDTO> getList(ApartDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ApartMapper.class).selectApartList(page);
		}
	}

	// 상세
	public ApartDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			ApartDTO key = new ApartDTO();
			key.setId(id);
			return session.getMapper(ApartMapper.class).selectApartDetail(key);
		}
	}

	// 등록
	public void insert(ApartDTO apart) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ApartMapper.class).insertApart(apart);
		}
	}

	// 수정
	public void update(ApartDTO apart) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ApartMapper.class).updateApart(apart);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			ApartDTO key = new ApartDTO();
			key.setId(id);
			session.getMapper(ApartMapper.class).deleteApart(key);
		}
	}
}
