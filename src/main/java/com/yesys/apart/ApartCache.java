package com.yesys.apart;

import java.util.ArrayList;
import java.util.List;

/**
 * 웹서비스 시작 시 아파트 정보를 메모리에 한번만 저장해 두고 공유하는 캐시 클래스
 */
public class ApartCache {

    private static List<ApartDTO> apartList = new ArrayList<>();

    public static synchronized void setApartList(List<ApartDTO> list) {
        if (list != null) {
            apartList = list;
        }
    }

    public static List<ApartDTO> getApartList() {
        return apartList;
    }

    /**
     * DB에서 아파트 정보를 읽어와 메모리를 갱신
     */
    public static void refresh() {
        try {
            ApartDAO apartDAO = new ApartDAO();
            ApartDTO apartDTO = new ApartDTO();
            apartDTO.setPage(1);
            apartDTO.setRecordPerPage(9999);
            apartDTO.setSearchUseYn("Y");
            apartDTO.setSearchDelYn("N");
            //apartDTO.setOrderBy("APT_NM");
            apartDTO.setSortField("nm");
            List<ApartDTO> list = apartDAO.getList(apartDTO);
            setApartList(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
