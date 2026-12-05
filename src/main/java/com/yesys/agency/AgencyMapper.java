package com.yesys.agency;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface AgencyMapper {

	int selectAgencyCount(AgencyDTO parameter);

	List<AgencyDTO> selectAgencyList(AgencyDTO parameter);

	AgencyDTO selectAgencyDetail(AgencyDTO parameter);

	int insertAgency(AgencyDTO parameter);

	int updateAgency(AgencyDTO parameter);

	int deleteAgency(AgencyDTO parameter);
}