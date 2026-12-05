package com.yesys.contractor;

import java.util.List;

import org.apache.ibatis.session.SqlSession;

import com.yesys.comm.MyBatisUtil;

public class ContractorDAO {
    public List<ContractorDTO> getProjectRunContractorList() {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(ContractorMapper.class).selectProjectRunContractorList();
        }
    }


	public List<String> getAutoIdList() {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ContractorMapper.class).selectContractorAutoIdList();
		}
	}

	// 개수
	public int getCount(ContractorDTO search) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ContractorMapper.class).selectContractorCount(search);
		}
	}

	// 목록
	public List<ContractorDTO> getList(ContractorDTO page) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			return session.getMapper(ContractorMapper.class).selectContractorList(page);
		}
	}

	// 상세
	public ContractorDTO getDetail(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
			ContractorDTO key = new ContractorDTO();
			key.setId(id);
			return session.getMapper(ContractorMapper.class).selectContractorDetail(key);
		}
	}

	// 등록
	public void insert(ContractorDTO contractor) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ContractorMapper.class).insertContractor(contractor);
		}
	}

	// 수정
	public void update(ContractorDTO contractor) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			session.getMapper(ContractorMapper.class).updateContractor(contractor);
		}
	}

	// 삭제
	public void delete(String id) {
		try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
			ContractorDTO key = new ContractorDTO();
			key.setId(id);
			session.getMapper(ContractorMapper.class).deleteContractor(key);
		}
	}
}
