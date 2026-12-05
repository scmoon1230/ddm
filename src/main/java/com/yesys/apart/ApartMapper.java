package com.yesys.apart;

import java.util.List;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ApartMapper {

	List<String> selectApartAutoIdList();

	int selectApartCount(ApartDTO parameter);

	List<ApartDTO> selectApartList(ApartDTO parameter);

	ApartDTO selectApartDetail(ApartDTO parameter);

	int insertApart(ApartDTO parameter);

	int updateApart(ApartDTO parameter);

	int deleteApart(ApartDTO parameter);
}
