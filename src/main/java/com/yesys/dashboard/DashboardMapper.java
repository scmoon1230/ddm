package com.yesys.dashboard;

import java.util.List;
import java.util.Map;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

@Mapper
public interface DashboardMapper {
    Map<String, Object> selectCatalogTotals();
    List<Map<String, Object>> selectStatusDefinitions();
    List<Map<String, Object>> selectStatusCounts(@Param("entity") String entity);
    Map<String, Object> selectAttachmentSummary(@Param("entity") String entity);
    List<Map<String, Object>> selectDailyRegistrations(@Param("entity") String entity,
        @Param("fromTimestamp") String fromTimestamp, @Param("untilTimestamp") String untilTimestamp);
}