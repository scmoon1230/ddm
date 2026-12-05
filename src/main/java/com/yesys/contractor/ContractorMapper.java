package com.yesys.contractor;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ContractorMapper {

	List<String> selectContractorAutoIdList();

    List<ContractorDTO> selectProjectRunContractorList();

	int selectContractorCount(ContractorDTO parameter);

	List<ContractorDTO> selectContractorList(ContractorDTO parameter);

	ContractorDTO selectContractorDetail(ContractorDTO parameter);

	int insertContractor(ContractorDTO parameter);

	int updateContractor(ContractorDTO parameter);

	int deleteContractor(ContractorDTO parameter);
}
