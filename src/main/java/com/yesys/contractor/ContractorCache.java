package com.yesys.contractor;

import java.util.ArrayList;
import java.util.List;

/**
 * 웹서비스 시작 시 시공업체 정보를 메모리에 한번만 저장해 두고 공유하는 캐시 클래스
 */
public class ContractorCache {

    private static List<ContractorDTO> contractorList = new ArrayList<>();

    public static synchronized void setContractorList(List<ContractorDTO> list) {
        if (list != null) {
        	contractorList = list;
        }
    }

    public static List<ContractorDTO> getContractorList() {
        return contractorList;
    }

    /**
     * DB에서 시공업체 정보를 읽어와 메모리를 갱신
     */
    public static void refresh() {
        try {
            ContractorDAO contractorDAO = new ContractorDAO();
            ContractorDTO contractorDTO = new ContractorDTO();
            contractorDTO.setPage(1);
            contractorDTO.setRecordPerPage(9999);
            contractorDTO.setSearchUseYn("Y");
            contractorDTO.setSearchDelYn("N");
            //contractorDTO.setOrderBy("CMPN_NM");
            contractorDTO.setSortField("nm");
            List<ContractorDTO> list = contractorDAO.getList(contractorDTO);
            setContractorList(list);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
