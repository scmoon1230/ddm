package com.yesys.agency;

import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/** 시작 시 로드하고 발주처 변경 후 갱신하는 공통 기초 정보. */
public final class AgencyCache {
    private static final Logger logger = LogManager.getLogger(AgencyCache.class);
    private static volatile List<AgencyDTO> agencyList = List.of();

    private AgencyCache() {}

    public static List<AgencyDTO> getAgencyList() {
        return agencyList;
    }

    public static synchronized void setAgencyList(List<AgencyDTO> list) {
        if (list != null) agencyList = List.copyOf(list);
    }

    public static synchronized void refresh() {
        try {
            AgencyDTO search = new AgencyDTO();
            search.setPage(1);
            search.setRecordPerPage(Integer.MAX_VALUE);
            search.setSearchUseYn("Y");
            search.setSearchDelYn("N");
            search.setSortField("nm");
            setAgencyList(new AgencyDAO().getList(search));
        } catch (Exception e) {
            logger.error("발주처 기초 정보 로딩 실패", e);
        }
    }
}