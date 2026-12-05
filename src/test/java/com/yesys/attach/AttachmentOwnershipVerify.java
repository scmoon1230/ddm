package com.yesys.attach;

import java.io.*;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import org.apache.ibatis.exceptions.PersistenceException;
import org.apache.ibatis.mapping.*;
import org.apache.ibatis.session.*;
import org.springframework.web.multipart.MultipartFile;
import com.yesys.comm.MyBatisUtil;
import com.yesys.prprt.*;

/** Standalone regression checks; uses no database and no external test dependencies. */
public final class AttachmentOwnershipVerify {
    static void check(boolean ok, String message) {
        if (!ok) throw new AssertionError(message);
    }
    static String sql(Configuration c, String statement, Object parameter) {
        return c.getMappedStatement(statement).getBoundSql(parameter).getSql().replaceAll("\\s+", " ").trim();
    }
    static int tupleSize(String sql, int start) {
        int depth = 0, count = 1;
        boolean quoted = false;
        for (int i = start; i < sql.length(); i++) {
            char ch = sql.charAt(i);
            if (ch == '\'') quoted = !quoted;
            if (quoted) continue;
            if (ch == '(') depth++;
            if (ch == ')') { if (--depth == 0) return count; }
            if (ch == ',' && depth == 1) count++;
        }
        throw new AssertionError("Unclosed SQL tuple");
    }
    static void verifySql(Configuration c) throws Exception {
        String[] folders = {"apart", "agency", "contractor", "board", "project", "projectrun", "user"};
        String[] classes = {"Apart", "Agency", "Contractor", "Board", "Project", "ProjectRun", "User"};
        for (int i = 0; i < folders.length; i++) {
            String prefix = "com.yesys." + folders[i] + "." + classes[i];
            Object dto = Class.forName(prefix + "DTO").getConstructor().newInstance();
            String table = folders[i].equals("projectrun") ? "project_run" : folders[i];
            for (boolean populate : new boolean[] {false, true}) {
                if (populate) for (Method method : dto.getClass().getMethods()) {
                    if (method.getName().startsWith("set") && Arrays.equals(method.getParameterTypes(), new Class<?>[] {String.class})) {
                        method.invoke(dto, "x");
                    }
                }
                for (String operation : new String[] {"select" + classes[i] + "List", "select" + classes[i] + "Detail", "insert" + classes[i], "update" + classes[i]}) {
                    String statement = sql(c, prefix + "Mapper." + operation, dto);
                    check(!statement.contains("attach" + "_id"), "Legacy column in " + operation);
                    if (operation.endsWith("List")) {
                        check(statement.contains("att.parent_table = '" + table + "'"), "Table missing in counts: " + table);
                        check(statement.contains("att.parent_id = "), "Owner missing in counts: " + table);
                        if (table.equals("project_run")) check(statement.contains("CONCAT(run.project_id, ':', run.run_seq)"), "Composite key missing");
                    }
                    if (operation.startsWith("insert")) {
                        int columns = statement.indexOf('(');
                        int values = statement.indexOf('(', statement.indexOf("VALUES"));
                        check(tupleSize(statement, columns) == tupleSize(statement, values), "INSERT arity: " + operation);
                    }
                }
            }
            String summary = sql(c, "com.yesys.attach.AttachMapper.selectMenuSummary", Map.of("menu", folders[i]));
            check(summary.contains("att.parent_table = ") && summary.contains("att.parent_id = "), "Summary owner missing");
            if (table.equals("project_run")) check(summary.contains("CONCAT(item.project_id, ':', item.run_seq)"), "Summary composite key missing");
        }
        Map<String,Object> params = new HashMap<>(Map.of("parentTable", "user", "parentId", "u00001", "id", "at0000000001", "userId", "u00001"));
        params.put("filePurpose", "DRAWING");
        params.put("file", new AttachDTO("at0000000001", "attach/test", "a.txt", "saved.txt", 1L));
        for (String operation : new String[] {"selectAttachList", "selectAttachForUpdate", "deleteAttach", "insertAttach"}) {
            String statement = sql(c, "com.yesys.attach.AttachMapper." + operation, params);
            check(statement.contains("parent_table") && statement.contains("parent_id"), "Owner scope missing: " + operation);
            if (!operation.equals("insertAttach")) check(statement.contains("COALESCE(NULLIF(file_purpose, ''), 'DEFAULT') = ?"), "Purpose filter missing: " + operation);
            if (operation.equals("insertAttach")) {
                check(c.getMappedStatement("com.yesys.attach.AttachMapper.insertAttach").getBoundSql(params)
                    .getParameterMappings().stream().anyMatch(p -> p.getProperty().equals("filePurpose")),
                    "Purpose must be bound from the caller");
            }
        }
        System.out.println("PASS: all seven menu SQL mappings, insert arity, summaries and owner-scoped attachment statements");
    }
    @SuppressWarnings("unchecked")
    static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T) Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }
    record Owned(AttachDTO file, String table, String parent, String purpose) {}
    static final class FakeDb {
        Map<String, Owned> rows = new LinkedHashMap<>();
        boolean failCommit, committed, rolledBack;
        int saves;
        final AttachMapper mapper = proxy(AttachMapper.class, (p,m,a) -> {
            switch (m.getName()) {
                case "acquireIdLock": case "releaseIdLock": return 1;
                case "selectMaxAttachNumber": return rows.keySet().stream().mapToLong(id -> Long.parseLong(id.substring(2))).max().orElse(0);
                case "selectAttachList": return rows.values().stream().filter(r -> r.table.equals(a[0]) && r.parent.equals(a[1]) && (a[2] == null || Objects.equals(r.purpose, a[2]))).map(Owned::file).toList();
                case "selectAttachForUpdate": {
                    Owned row = rows.get(a[0]);
                    return row != null && row.table.equals(a[1]) && row.parent.equals(a[2]) && Objects.equals(row.purpose, a[3]) ? row.file : null;
                }
                case "insertAttach": {
                    AttachDTO file = (AttachDTO)a[0];
                    rows.put(file.getId(), new Owned(file, (String)a[2], (String)a[3], (String)a[4]));
                    return 1;
                }
                case "deleteAttach": {
                    Owned row = rows.get(a[0]);
                    check(row != null && row.table.equals(a[1]) && row.parent.equals(a[2]) && Objects.equals(row.purpose, a[3]), "Deletion escaped owner/purpose scope");
                    rows.remove(a[0]); return 1;
                }
                default: throw new AssertionError(m.getName());
            }
        });
        SqlSessionFactory factory() {
            return proxy(SqlSessionFactory.class, (p,m,a) -> {
                check(m.getName().equals("openSession"), "Unexpected factory method");
                Map<String,Owned> snapshot = new LinkedHashMap<>(rows);
                if (a != null && a.length == 1 && Boolean.FALSE.equals(a[0])) committed = rolledBack = false;
                return proxy(SqlSession.class, (s,method,args) -> {
                    switch (method.getName()) {
                        case "getMapper":
                            if (args[0] == AttachMapper.class) return mapper;
                            if (args[0] == com.yesys.project.ProjectMapper.class) {
                                return proxy(com.yesys.project.ProjectMapper.class, (mp, mm, ma) -> {
                                    check(mm.getName().equals("insertProject"), "Unexpected project save");
                                    ((com.yesys.project.ProjectDTO)ma[0]).setId("p90001");
                                    saves++;
                                    return 1;
                                });
                            }
                            throw new AssertionError("Unexpected mapper: " + args[0]);
                        case "commit": if (failCommit) throw new PersistenceException("Injected commit failure"); committed = true; return null;
                        case "rollback": rows = new LinkedHashMap<>(snapshot); rolledBack = true; return null;
                        case "close": return null;
                        default: throw new AssertionError(method.getName());
                    }
                });
            });
        }
        AttachTarget target(String table, String initial, String generated) {
            return new AttachTarget() {
                String parent = initial;
                public void lockForUpdate(SqlSession session) {}
                public void save(SqlSession session) { saves++; parent = generated; }
                public String parentTable() { return table; }
                public String parentId() { return parent; }
            };
        }
    }
    static MultipartFile upload(String content) {
        byte[] bytes = content.getBytes(java.nio.charset.StandardCharsets.UTF_8);
        return new MultipartFile() {
            public String getName() { return "files"; }
            public String getOriginalFilename() { return "sample.txt"; }
            public String getContentType() { return "text/plain"; }
            public boolean isEmpty() { return bytes.length == 0; }
            public long getSize() { return bytes.length; }
            public byte[] getBytes() { return bytes; }
            public InputStream getInputStream() { return new ByteArrayInputStream(bytes); }
            public void transferTo(File target) throws IOException { Files.write(target.toPath(), bytes); }
        };
    }
    static void verifyService() throws Exception {
        Path root = Files.createTempDirectory(Path.of("target"), "ownership-verify-").toAbsolutePath();
        Field factory = MyBatisUtil.class.getDeclaredField("sqlSessionFactory"); factory.setAccessible(true);
        Object previousFactory = factory.get(null);
        List<PrprtDTO> previousProperties = PrprtCache.getPrprtList();
        PrprtDTO setting = new PrprtDTO(); setting.setPrprtKey("UPLOAD_ROOT"); setting.setPrprtValue(root.toString());
        PrprtCache.setPrprtList(List.of(setting));
        try {
            FakeDb db = new FakeDb(); factory.set(null, db.factory());
            AttachService service = new AttachService();
            service.save(db.target("user", null, "u00001"), List.of(upload("first")), List.of(), "admin");
            AttachDTO first = service.list("user", "u00001").get(0);
            check(db.committed && Files.exists(service.resolve(first)), "Generated owner not saved");
            check(db.rows.get(first.getId()).purpose().equals("DEFAULT"), "Missing purpose must default to DEFAULT");
            check(service.list("board", "u00001").isEmpty(), "Table isolation failed");
            check(service.list("user", "u00002").isEmpty(), "ID isolation failed");
            int saves = db.saves;
            try {
                service.save(db.target("board", "u00001", "u00001"), List.of(), List.of(first.getId()), "admin");
                throw new AssertionError("Foreign deletion accepted");
            } catch (IllegalArgumentException expected) {}
            check(db.rolledBack && db.saves == saves && Files.exists(service.resolve(first)), "Foreign deletion changed owner/file");
            service.save(db.target("project_run", null, "p00001:r00001"), List.of(upload("run")), List.of(), "admin", "DRAWING");
            check(service.list("project_run", "p00001:r00001").size() == 1, "Composite key save failed");
            check(service.list("project_run", "p00001:r00002").isEmpty(), "Run isolation failed");
            AttachDTO drawing = service.list("project_run", "p00001:r00001").get(0);
            check(db.rows.get(drawing.getId()).purpose().equals("DRAWING"), "Custom purpose was lost");
            service.save(db.target("board", null, "b00001"), List.of(upload("blank purpose")), List.of(), "admin", "  ");
            AttachDTO blank = service.list("board", "b00001").get(0);
            check(db.rows.get(blank.getId()).purpose().equals("DEFAULT"), "Blank purpose must default to DEFAULT");
            service.save(db.target("board", "b00001", "b00001"), List.of(), List.of(blank.getId()), "admin");
            int beforeInvalid = db.saves;
            try {
                service.save(db.target("board", null, "b00002"), List.of(upload("invalid")), List.of(), "admin", "X".repeat(51));
                throw new AssertionError("Oversized purpose accepted");
            } catch (IllegalArgumentException expected) {}
            check(db.saves == beforeInvalid, "Invalid purpose changed owner");
            db.failCommit = true;
            try {
                service.save(db.target("user", "u00001", "u00001"), List.of(upload("replacement")), List.of(first.getId()), "admin");
                throw new AssertionError("Commit failure ignored");
            } catch (IOException expected) {}
            check(db.rolledBack && Files.readString(service.resolve(first)).equals("first"), "Deleted file not restored");
            try (var paths = Files.walk(root)) {
                check(paths.filter(Files::isRegularFile).count() == 2, "Failed upload/backup not cleaned");
            }
            db.failCommit = false;
            service.save(db.target("user", "u00001", "u00001"), List.of(), List.of(first.getId()), "admin");
            check(service.list("user", "u00001").isEmpty(), "Delete-only save failed");
            check(service.list("project_run", "p00001:r00001").size() == 1, "Delete affected another owner");
            System.out.println("PASS: generated parent IDs, composite keys, owner isolation, delete-only save, default/custom purposes and rollback/file restoration");
            int beforeGroups = db.saves;
            service.saveGroups(db.target("project", null, "p00002"), List.of(
                new AttachService.UploadGroup("DEFAULT", List.of(upload("general")), List.of()),
                new AttachService.UploadGroup("DRAWING", List.of(upload("drawing")), List.of())
            ), "admin");
            check(db.saves == beforeGroups + 1, "Project saved more than once for two upload groups");
            AttachDTO general = service.list("project", "p00002", "DEFAULT").get(0);
            AttachDTO drawing2 = service.list("project", "p00002", "DRAWING").get(0);
            check(!general.getId().equals(drawing2.getId()), "Attachment groups shared an ID");
            check(service.list("project", "p00002", "DEFAULT").size() == 1
                && service.list("project", "p00002", "DRAWING").size() == 1, "Purpose lists mixed");
            try {
                service.save(db.target("project", "p00002", "p00002"), List.of(), List.of(drawing2.getId()), "admin", "DEFAULT");
                throw new AssertionError("Cross-purpose deletion accepted");
            } catch (IllegalArgumentException expected) {}
            check(Files.exists(service.resolve(drawing2)), "Cross-purpose deletion touched file");
            db.failCommit = true;
            try {
                service.saveGroups(db.target("project", "p00002", "p00002"), List.of(
                    new AttachService.UploadGroup("DEFAULT", List.of(upload("new general")), List.of(general.getId())),
                    new AttachService.UploadGroup("DRAWING", List.of(upload("new drawing")), List.of(drawing2.getId()))
                ), "admin");
                throw new AssertionError("Grouped failure ignored");
            } catch (IOException expected) {}
            check(Files.readString(service.resolve(general)).equals("general")
                && Files.readString(service.resolve(drawing2)).equals("drawing"), "Grouped files were not restored");
            check(service.list("project", "p00002").size() == 2, "Grouped SQL rollback failed");
            try (var paths = Files.walk(root)) {
                check(paths.filter(Files::isRegularFile).count() == 3, "Grouped failure leaked uploads/backups");
            }
            db.failCommit = false;
            service.saveGroups(db.target("project", "p00002", "p00002"), List.of(
                new AttachService.UploadGroup("DEFAULT", List.of(), List.of()),
                new AttachService.UploadGroup("DRAWING", List.of(), List.of(drawing2.getId()))
            ), "admin");
            check(service.list("project", "p00002", "DRAWING").isEmpty()
                && service.list("project", "p00002", "DEFAULT").size() == 1, "Drawing-only delete affected general files");
            System.out.println("PASS: atomic DEFAULT/DRAWING upload, purpose lists, cross-purpose deletion rejection and grouped rollback");
            Method projectSave = com.yesys.project.ProjectController.class.getDeclaredMethod("saveAttachments",
                jakarta.servlet.http.HttpServletRequest.class, com.yesys.project.ProjectDTO.class,
                com.yesys.user.UserDTO.class, boolean.class);
            projectSave.setAccessible(true);
            var projectController = new com.yesys.project.ProjectController();
            var projectForm = new com.yesys.project.ProjectDTO();
            var user = new com.yesys.user.UserDTO(); user.setId("admin");
            var request = proxy(org.springframework.web.multipart.MultipartHttpServletRequest.class, (rp, rm, ra) -> {
                switch (rm.getName()) {
                    case "getFiles": return List.of(upload(ra[0].equals("drawingFiles") ? "controller drawing" : "controller general"));
                    case "getParameter": return ra[0].equals("drawingAttachmentPurpose") ? "DRAWING" : "DEFAULT";
                    case "getParameterValues": return null;
                    default: throw new AssertionError(rm.getName());
                }
            });
            int beforeRejected = db.saves;
            try {
                projectSave.invoke(projectController, request, projectForm, user, true);
                throw new AssertionError("Non-permit drawing upload accepted");
            } catch (InvocationTargetException expected) {
                check(expected.getCause() instanceof IllegalArgumentException, "Wrong non-permit rejection");
            }
            check(db.saves == beforeRejected, "Rejected drawing upload saved project");
            projectForm.setTypeCd("OTHER,PERMIT");
            projectSave.invoke(projectController, request, projectForm, user, true);
            check(db.saves == beforeRejected + 1, "Controller saved project more than once");
            check(service.list("project", "p90001", "DEFAULT").size() == 1
                && service.list("project", "p90001", "DRAWING").size() == 1,
                "Controller did not separate the two multipart fields/purposes");
            System.out.println("PASS: project controller rejects non-permit drawings and saves both permit upload fields against the generated project ID");
        } finally {
            factory.set(null, previousFactory); PrprtCache.setPrprtList(previousProperties);
            try (var paths = Files.walk(root)) {
                for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.deleteIfExists(path);
            }
        }
    }
    public static void main(String[] args) throws Exception {
        verifySql(MyBatisUtil.getSqlSessionFactory().getConfiguration());
        verifyService();
    }
}