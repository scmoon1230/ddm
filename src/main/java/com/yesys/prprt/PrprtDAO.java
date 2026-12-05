package com.yesys.prprt;

import java.util.List;
import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class PrprtDAO {
	public int getCount(PrprtDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(PrprtMapper.class).selectPrprtCount(search);
		}
	}
	public List<PrprtDTO> getList(PrprtDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(PrprtMapper.class).selectPrprtList(page);
		}
	}
	public PrprtDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(PrprtMapper.class).selectPrprtDetail(id);
		}
	}
	public void insert(PrprtDTO prprt) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(PrprtMapper.class).insertPrprt(prprt);
		}
	}
	public void update(PrprtDTO prprt) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(PrprtMapper.class).updatePrprt(prprt);
		}
	}
}