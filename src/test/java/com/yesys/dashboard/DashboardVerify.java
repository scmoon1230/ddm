package com.yesys.dashboard;

import java.lang.reflect.*;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yesys.comm.MyBatisUtil;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.*;
import org.apache.ibatis.session.*;
import org.springframework.web.server.ResponseStatusException;

/** Standalone aggregation, SQL, serialization and authorization regression checks. */
public final class DashboardVerify {
    static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    static Map<String,Object> row(Object... pairs) {
        Map<String,Object> row = new HashMap<>();
        for (int i = 0; i < pairs.length; i += 2) row.put((String)pairs[i], pairs[i + 1]);
        return row;
    }
    @SuppressWarnings("unchecked")
    static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T)Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }
    static final class FakeMapper implements DashboardMapper {
        boolean empty;
        Map<String,String> starts = new HashMap<>(), ends = new HashMap<>();
        public Map<String,Object> selectCatalogTotals() { return empty ? Map.of() : row("apartCount", 123L, "contractorCount", 45L); }
        public List<Map<String,Object>> selectStatusDefinitions() {
            return List.of(row("statusGroup", "RUN_STATE", "statusCode", "WAITING", "statusName", "대기"),
                row("statusGroup", "RUN_STATE", "statusCode", "GOING", "statusName", "진행"),
                row("statusGroup", "PROJECT_PROCESS", "statusCode", "WAITING", "statusName", "대기"),
                row("statusGroup", "PROJECT_PROCESS", "statusCode", "DONE", "statusName", "완료"));
        }
        public List<Map<String,Object>> selectStatusCounts(String entity) {
            if (empty) return List.of();
            return entity.equals("project_run")
                ? List.of(row("statusCode", "WAITING", "itemCount", 2L), row("statusCode", "GOING", "itemCount", 3L))
                : List.of(row("statusCode", "DONE", "itemCount", 7L), row("statusCode", "UNKNOWN", "itemCount", 2L), row("statusCode", null, "itemCount", 1L));
        }
        public Map<String,Object> selectAttachmentSummary(String entity) {
            if (empty) return Map.of();
            return row("fileCount", switch (entity) { case "project_run" -> 10L; case "apart" -> 30L; case "contractor" -> 40L; default -> 20L; }, "totalKb", new BigDecimal("3221225472"));
        }
        public List<Map<String,Object>> selectDailyRegistrations(String entity, String from, String until) {
            starts.put(entity, from); ends.put(entity, until);
            return empty ? List.of() : List.of(row("registrationDate", from.substring(0,8), "itemCount", 2L),
                row("registrationDate", "20261115", "itemCount", 3L), row("registrationDate", "20200101", "itemCount", 1000L));
        }
    }
    static DashboardData verifyAggregation() throws Exception {
        FakeMapper mapper = new FakeMapper();
        ZonedDateTime now = ZonedDateTime.of(2026,11,15,13,0,0,0,ZoneId.of("Asia/Seoul"));
        DashboardData data = DashboardService.aggregate(mapper, now);
        check(data.fromDate().equals("2026-08-16") && data.toDate().equals("2026-11-15"), "Rolling three-month window mismatch");
        check(mapper.starts.get("project").equals("20260816000000") && mapper.ends.get("project").equals("20261116000000"), "Timestamp bounds mismatch");
        check(data.projectRun().totalCount() == 5 && data.project().totalCount() == 10, "All-time status totals mismatch");
        check(data.project().statuses().stream().mapToLong(DashboardData.StatusCount::count).sum() == data.project().totalCount(), "Unknown or unset status omitted");
        check(data.project().statuses().stream().anyMatch(s -> s.name().equals("미지정") && s.count() == 1), "Unset status missing");
        check(data.project().statuses().stream().anyMatch(s -> s.code().equals("WAITING") && s.count() == 0), "Zero-count configured state omitted");
        check(data.project().attachmentCount() == 20 && data.projectRun().attachmentCount() == 10, "Attachment scope mixed");
        check(data.project().attachmentTotalKb() == 3221225472L, "Attachment capacity truncated to int");
        check(data.apartCount() == 123 && data.contractorCount() == 45, "Catalog totals mismatch");
        check(data.apartAttachments().attachmentCount() == 30 && data.contractorAttachments().attachmentCount() == 40, "Catalog attachment scopes mixed");
        check(data.apartAttachments().attachmentTotalKb() == 3221225472L && data.contractorAttachments().attachmentTotalKb() == 3221225472L, "Catalog capacity truncated");
        var days = data.project().dailyRegistrations();
        check(days.size() == 92 && days.get(0).count() == 2 && days.get(1).count() == 0 && days.get(91).count() == 3, "Daily gaps or inclusive bounds incorrect");
        check(days.stream().mapToLong(DashboardData.DailyCount::count).sum() == 5, "Out-of-window row leaked");
        var leap = DashboardService.fillDays(LocalDate.of(2024,2,28), LocalDate.of(2024,3,1), List.of(row("registrationDate", "20240229", "itemCount", 4L)));
        check(leap.size() == 3 && leap.get(1).date().equals("2024-02-29") && leap.get(1).count() == 4, "Leap day missing");
        mapper.empty = true;
        DashboardData empty = DashboardService.aggregate(mapper, now);
        check(empty.apartCount() == 0 && empty.project().totalCount() == 0 && empty.project().attachmentTotalKb() == 0
            && empty.project().dailyRegistrations().size() == 92 && empty.project().dailyRegistrations().stream().allMatch(d -> d.count() == 0), "Empty database handling failed");
        check(empty.apartAttachments().attachmentCount() == 0 && empty.apartAttachments().attachmentTotalKb() == 0 && empty.contractorAttachments().attachmentCount() == 0 && empty.contractorAttachments().attachmentTotalKb() == 0, "Empty catalog attachments mismatch");
        ObjectMapper json = new ObjectMapper();
        var tree = json.readTree(json.writeValueAsString(data));
        check(tree.at("/project/dailyRegistrations/0/date").asText().equals("2026-08-16"), "Chart JSON structure mismatch");
        check(tree.at("/apartAttachments/attachmentCount").asLong() == 30 && tree.at("/contractorAttachments/attachmentTotalKb").asLong() == 3221225472L, "Catalog attachment JSON mismatch");
        check(tree.at("/projectRun/totalCount").asLong() == 5, "Record JSON serialization failed");
        return data;
    }
    static void verifySql() {
        Configuration config = MyBatisUtil.getSqlSessionFactory().getConfiguration();
        for (String entity : List.of("apart", "contractor")) {
            String sql = config.getMappedStatement("com.yesys.dashboard.DashboardMapper.selectAttachmentSummary")
                .getBoundSql(row("entity", entity)).getSql().replaceAll("\\s+", " ");
            check(sql.contains("FROM " + entity + " item") && sql.contains("att.parent_table = ?")
                && sql.contains("att.parent_id = item.id") && sql.contains("COALESCE(att.del_yn, 'N') = 'N'")
                && sql.contains("COALESCE(item.del_yn, 'N') = 'N'"), "Catalog attachment owner/deletion scope missing: " + entity);
        }
        for (String entity : List.of("project", "project_run")) {
            Map<String,Object> params = row("entity",entity,"fromTimestamp","20260816000000","untilTimestamp","20261116000000");
            for (String name : List.of("selectStatusCounts","selectAttachmentSummary","selectDailyRegistrations")) {
                String sql = config.getMappedStatement("com.yesys.dashboard.DashboardMapper." + name).getBoundSql(params).getSql().replaceAll("\\s+"," ");
                check(sql.contains("'N'") && sql.contains("del_yn"), "Deleted records counted: " + name);
                check(sql.contains("FROM " + entity), "Wrong entity table: " + name);
                if (name.equals("selectStatusCounts")) check(sql.contains(entity.equals("project_run") ? "run_cd" : "process_cd"), "Wrong state column");
                if (name.equals("selectAttachmentSummary")) {
                    check(sql.contains("att.parent_table = ?") && sql.contains("att.parent_id = ") && sql.contains("EXISTS"), "Attachment owner scope missing");
                    check(!sql.contains("file_purpose"), "Drawings excluded from totals");
                    if (entity.equals("project_run")) check(sql.contains("CONCAT(item.project_id, ':', item.run_seq)"), "Composite attachment key missing");
                }
                if (name.equals("selectDailyRegistrations")) check(sql.contains("reg_date >= ?") && sql.contains("reg_date < ?"), "Date bounds missing");
            }
        }
    }
    static void verifyController(DashboardData fixture) {
        int[] loads = {0};
        DashboardController controller = new DashboardController(new DashboardService() {
            public DashboardData load() { loads[0]++; return fixture; }
        });
        HttpServletRequest missing = proxy(HttpServletRequest.class, (p,m,a) -> null);
        check(controller.general(missing).equals("redirect:/login"), "Missing login page not redirected");
        try { controller.data(missing); throw new AssertionError("Anonymous API allowed"); }
        catch (ResponseStatusException expected) { check(expected.getStatusCode().value() == 401, "Wrong anonymous status"); }
        for (String role : List.of("ADMIN", "MANAGER", "RUNNER")) {
            for (String mode : List.of("m", "w")) {
                UserDTO user = new UserDTO(); user.setRoleCd(role); user.setContextSubPath(mode);
                HttpSession session = proxy(HttpSession.class, (p,m,a) -> user);
                HttpServletRequest request = proxy(HttpServletRequest.class, (p,m,a) -> session);
                if (role.equals("RUNNER")) {
                    int before = loads[0];
                    try { controller.general(request); throw new AssertionError("Runner page allowed"); }
                    catch (ResponseStatusException expected) { check(expected.getStatusCode().value() == 403, "Wrong forbidden page status"); }
                    try { controller.data(request); throw new AssertionError("Runner API allowed"); }
                    catch (ResponseStatusException expected) { check(expected.getStatusCode().value() == 403, "Wrong forbidden API status"); }
                    check(loads[0] == before, "Unauthorized request loaded aggregates");
                } else {
                    check(controller.general(request).equals(mode + "/dashboard/general"), "Screen mode not honored");
                    var response = controller.data(request);
                    check(response.getBody() == fixture && "no-store".equals(response.getHeaders().getCacheControl()), "Dashboard API body/cache mismatch");
                }
            }
        }
    }
    static com.yesys.prprt.PrprtDTO storageSetting(String key, String value) {
        var setting = new com.yesys.prprt.PrprtDTO();
        setting.setPrprtKey(key); setting.setPrprtValue(value);
        return setting;
    }
    static void verifyStorageWarning() {
        var capacity = storageSetting("STORAGE_CAPACITY", "100");
        var threshold = storageSetting("STORAGE_WARNING_THRESHOLD", "80");
        var settings = List.of(capacity, threshold);
        check(!DashboardService.storageWarning(new BigDecimal("81920"), settings), "Exact threshold warned");
        check(DashboardService.storageWarning(new BigDecimal("81921"), settings), "Above threshold not warned");
        check(!DashboardService.storageWarning(new BigDecimal("81919"), settings), "Below threshold warned");
        check(!DashboardService.storageWarning(BigDecimal.ZERO, settings), "Empty storage warned");
        check(!DashboardService.storageWarning(BigDecimal.ONE, List.of()), "Missing settings warned");
        capacity.setPrprtValue("0");
        check(!DashboardService.storageWarning(BigDecimal.ONE, settings), "Zero capacity warned");
        capacity.setPrprtValue("invalid");
        check(!DashboardService.storageWarning(BigDecimal.ONE, settings), "Invalid capacity warned");
        capacity.setPrprtValue(" "); capacity.setDefaultValue("100");
        check(DashboardService.storageWarning(new BigDecimal("81921"), settings), "Capacity default ignored");
        threshold.setPrprtValue("80.5");
        check(!DashboardService.storageWarning(new BigDecimal("82432"), settings), "Decimal exact threshold warned");
        check(DashboardService.storageWarning(new BigDecimal("82433"), settings), "Decimal threshold ignored");
        var previous = com.yesys.prprt.PrprtCache.getPrprtList();
        try {
            capacity.setPrprtValue("10000000"); threshold.setPrprtValue("80");
            com.yesys.prprt.PrprtCache.setPrprtList(settings);
            var data = DashboardService.aggregate(new FakeMapper(), ZonedDateTime.now(ZoneId.of("Asia/Seoul")));
            check(data.storageWarning(), "Four-card attachment capacity sum missing");
        } finally {
            com.yesys.prprt.PrprtCache.setPrprtList(previous);
        }
        System.out.println("PASS: storage MB/% threshold, strict boundary, defaults, invalid settings and four-card sum");
    }

    public static void main(String[] args) throws Exception {
        verifyStorageWarning();
        DashboardData data = verifyAggregation(); verifySql(); verifyController(data);
        System.out.println("PASS: dashboard status totals, unknown/zero states, 64-bit attachment sizes, date gaps, leap day and empty results");
        System.out.println("PASS: dashboard SQL owner/deletion/date scopes, typed JSON, manager/admin access and both screen modes");
    }
}