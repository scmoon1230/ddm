package com.yesys.dashboard;

import java.math.BigDecimal;
import com.yesys.prprt.PrprtCache;
import com.yesys.prprt.PrprtDTO;
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.TransactionIsolationLevel;
import com.yesys.comm.MyBatisUtil;
import com.yesys.dashboard.DashboardData.*;

public class DashboardService {
    private final Clock clock;
    public DashboardService() { this(Clock.system(ZoneId.of("Asia/Seoul"))); }
    DashboardService(Clock clock) { this.clock = clock; }

    public DashboardData load() {
        // All aggregates share one read snapshot, even if records change during the request.
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(TransactionIsolationLevel.REPEATABLE_READ)) {
            return aggregate(session.getMapper(DashboardMapper.class), ZonedDateTime.now(clock));
        }
    }

    static DashboardData aggregate(DashboardMapper mapper, ZonedDateTime now) {
        LocalDate end = now.toLocalDate();
        LocalDate start = end.minusMonths(3).plusDays(1);
        List<Map<String, Object>> definitions = mapper.selectStatusDefinitions();
        Section runs = section(mapper, "project_run", "RUN_STATE", definitions, start, end);
        Section projects = section(mapper, "project", "PROJECT_PROCESS", definitions, start, end);
        Map<String, Object> catalogs = mapper.selectCatalogTotals();
        AttachmentSummary apart = attachmentSummary(mapper, "apart");
        AttachmentSummary contractor = attachmentSummary(mapper, "contractor");
        BigDecimal totalKb = BigDecimal.valueOf(runs.attachmentTotalKb()).add(BigDecimal.valueOf(projects.attachmentTotalKb()))
            .add(BigDecimal.valueOf(apart.attachmentTotalKb())).add(BigDecimal.valueOf(contractor.attachmentTotalKb()));
        return new DashboardData(start.toString(), end.toString(),
            now.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")), runs, projects,
            number(catalogs, "apartCount"), number(catalogs, "contractorCount"),
            apart, contractor, storageWarning(totalKb, PrprtCache.getPrprtList()));
    }

    static boolean storageWarning(BigDecimal totalKb, List<PrprtDTO> settings) {
        BigDecimal capacityMb = settingNumber(settings, "STORAGE_CAPACITY");
        BigDecimal threshold = settingNumber(settings, "STORAGE_WARNING_THRESHOLD");
        if (capacityMb == null || capacityMb.signum() <= 0 || threshold == null
                || threshold.signum() < 0 || threshold.compareTo(BigDecimal.valueOf(100)) > 0) return false;
        // Compare usage percentages without rounding at the threshold boundary.
        return totalKb.multiply(BigDecimal.valueOf(100))
            .compareTo(capacityMb.multiply(BigDecimal.valueOf(1024)).multiply(threshold)) > 0;
    }

    private static BigDecimal settingNumber(List<PrprtDTO> settings, String key) {
        for (PrprtDTO setting : settings) {
            if (!key.equals(setting.getPrprtKey())) continue;
            String value = setting.getPrprtValue();
            if (value == null || value.isBlank()) value = setting.getDefaultValue();
            if (value == null || value.isBlank()) return null;
            try {
                return new BigDecimal(value.trim());
            } catch (NumberFormatException invalid) {
                return null;
            }
        }
        return null;
    }

    private static AttachmentSummary attachmentSummary(DashboardMapper mapper, String entity) {
        Map<String, Object> attachments = mapper.selectAttachmentSummary(entity);
        return new AttachmentSummary(number(attachments, "fileCount"), number(attachments, "totalKb"));
    }

    private static Section section(DashboardMapper mapper, String entity, String group,
                                   List<Map<String, Object>> definitions, LocalDate start, LocalDate end) {
        Map<String, Long> counts = new LinkedHashMap<>();
        for (Map<String, Object> row : mapper.selectStatusCounts(entity)) {
            counts.merge(Objects.toString(row.get("statusCode"), ""), number(row, "itemCount"), Math::addExact);
        }
        long total = counts.values().stream().mapToLong(Long::longValue).sum();
        List<StatusCount> statuses = new ArrayList<>();
        Set<String> included = new HashSet<>();
        for (Map<String, Object> definition : definitions) {
            if (!group.equals(definition.get("statusGroup"))) continue;
            String code = Objects.toString(definition.get("statusCode"), "");
            if (!included.add(code)) continue;
            statuses.add(new StatusCount(code, Objects.toString(definition.get("statusName"), code), counts.getOrDefault(code, 0L)));
        }
        for (var entry : counts.entrySet()) {
            if (included.add(entry.getKey())) {
                statuses.add(new StatusCount(entry.getKey(), entry.getKey().isBlank() ? "미지정" : entry.getKey(), entry.getValue()));
            }
        }
        Map<String, Object> attachments = mapper.selectAttachmentSummary(entity);
        String from = start.format(DateTimeFormatter.BASIC_ISO_DATE) + "000000";
        String until = end.plusDays(1).format(DateTimeFormatter.BASIC_ISO_DATE) + "000000";
        List<DailyCount> daily = fillDays(start, end, mapper.selectDailyRegistrations(entity, from, until));
        return new Section(total, List.copyOf(statuses), number(attachments, "fileCount"),
            number(attachments, "totalKb"), daily);
    }

    static List<DailyCount> fillDays(LocalDate start, LocalDate end, List<Map<String, Object>> rows) {
        Map<String, Long> counts = new HashMap<>();
        for (Map<String, Object> row : rows) {
            counts.merge(Objects.toString(row.get("registrationDate"), ""), number(row, "itemCount"), Math::addExact);
        }
        List<DailyCount> result = new ArrayList<>();
        for (LocalDate date = start; !date.isAfter(end); date = date.plusDays(1)) {
            result.add(new DailyCount(date.toString(), counts.getOrDefault(date.format(DateTimeFormatter.BASIC_ISO_DATE), 0L)));
        }
        return List.copyOf(result);
    }

    private static long number(Map<String, Object> row, String field) {
        Object value = row == null ? null : row.get(field);
        return value == null ? 0L : ((Number)value).longValue();
    }
}