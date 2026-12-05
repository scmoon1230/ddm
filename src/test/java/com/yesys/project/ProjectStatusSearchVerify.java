package com.yesys.project;

import java.lang.reflect.*;
import java.util.*;
import org.apache.ibatis.mapping.BoundSql;
import org.apache.ibatis.session.Configuration;
import org.springframework.ui.ExtendedModelMap;
import com.yesys.comm.MyBatisUtil;
import com.yesys.projectrun.*;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.*;

/** Standalone status-search regression checks; no database connection required. */
public final class ProjectStatusSearchVerify {
    static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
    }
    @SuppressWarnings("unchecked")
    static <T> T proxy(Class<T> type, InvocationHandler handler) {
        return (T)Proxy.newProxyInstance(type.getClassLoader(), new Class<?>[] {type}, handler);
    }
    static void verifySql(Configuration config, String statement, Object dto, String status, String property, String column) {
        BoundSql bound = config.getMappedStatement(statement).getBoundSql(dto);
        String sql = bound.getSql().replaceAll("\\s+", " ");
        if (status == null || status.isBlank()) {
            check(sql.contains("AND 1 = 0"), "Empty status must return no rows: " + statement);
        } else {
            check(!sql.contains("AND 1 = 0"), "Selected status suppressed: " + statement);
            check(sql.contains("FIND_IN_SET(" + column + ", ?) > 0"), "Selected status filter missing: " + statement);
            check(bound.getParameterMappings().stream().anyMatch(p -> p.getProperty().equals(property)), "Status parameter missing");
            check(Objects.equals(config.newMetaObject(dto).getValue(property), status), "Selected statuses changed");
        }
    }
    public static void main(String[] args) throws Exception {
        Configuration config = MyBatisUtil.getSqlSessionFactory().getConfiguration();
        for (String types : new String[] {null, "", "   ", "PERMIT", "AGREE,INSPECTION", "PERMIT,AGREE,INSPECTION"}) {
            ProjectDTO search = new ProjectDTO();
            search.setSearchTypeCd(types);
            search.setSearchProcessCd("WAITING,GOING");
            for (String operation : new String[] {"selectProjectList", "selectProjectCount"}) {
                BoundSql bound = config.getMappedStatement("com.yesys.project.ProjectMapper." + operation).getBoundSql(search);
                String sql = bound.getSql().replaceAll("\\s+", " ");
                int expected = types == null || types.isBlank() ? 0 : types.split(",").length;
                check(sql.split("FIND_IN_SET\\(\\?, pjt.type_cd\\)", -1).length - 1 == expected, "Type filter count mismatch");
                check(sql.contains("AND 1 = 0") == (expected == 0), "Missing type selection must return no rows");
                if (expected > 1) check(sql.contains(" OR "), "Types must match any selected code");
                java.util.List<String> boundTypes = new java.util.ArrayList<>();
                for (org.apache.ibatis.mapping.ParameterMapping parameter : bound.getParameterMappings()) {
                    if (parameter.getProperty().startsWith("__frch_typeCode_")) {
                        boundTypes.add((String) bound.getAdditionalParameter(parameter.getProperty()));
                    }
                }
                check(boundTypes.equals(expected == 0 ? java.util.List.of() : java.util.Arrays.asList(types.split(","))), "Type values not bound separately");
            }
        }
        System.out.println("PASS: empty, single and multiple project type filters for list and count");
        java.util.List<com.yesys.code.CodeDTO> originalCodes = com.yesys.code.CodeCache.getCodeList();
        java.util.List<com.yesys.code.CodeDTO> typeCodes = new java.util.ArrayList<>();
        for (String code : new String[] {"AGREE", "COVER", "PERMIT", "INSPECTION"}) {
            com.yesys.code.CodeDTO item = new com.yesys.code.CodeDTO();
            item.setGrp("PROJECT_TYPE"); item.setCd(code); typeCodes.add(item);
        }
        com.yesys.code.CodeDTO otherGroup = new com.yesys.code.CodeDTO();
        otherGroup.setGrp("PROJECT_PROCESS"); otherGroup.setCd("WAITING"); typeCodes.add(otherGroup);
        com.yesys.code.CodeCache.setCodeList(typeCodes);
        ProjectController projects = new ProjectController();
        ProjectRunController runs = new ProjectRunController();
        UserDTO user = new UserDTO(); user.setId("u00001"); user.setRoleCd("RUNNER"); user.setContextSubPath("w");
        HttpSession session = proxy(HttpSession.class, (p,m,a) -> user);
        HttpServletRequest request = proxy(HttpServletRequest.class, (p,m,a) -> session);
        Method prepareProject = ProjectController.class.getDeclaredMethod("prepareListSearch", ProjectDTO.class);
        Method prepareRun = ProjectRunController.class.getDeclaredMethod("prepareListSearch", ProjectRunDTO.class, UserDTO.class);
        prepareProject.setAccessible(true); prepareRun.setAccessible(true);
        for (String status : new String[] {null, "", "   ", "WAITING", "GOING", "WAITING,GOING", "DONE", "UNKNOWN"}) {
            for (boolean permit : new boolean[] {false, true}) {
                ProjectDTO dto = new ProjectDTO(); dto.setSearchProcessCd(status);
                dto.setSearchTypeCd(permit ? "PERMIT" : "AGREE");
                prepareProject.invoke(projects, dto);
                check(Objects.equals(dto.getSearchProcessCd(), status), "Content/export preparation added statuses");
                for (String operation : new String[] {"selectProjectList", "selectProjectCount"}) {
                    verifySql(config, "com.yesys.project.ProjectMapper." + operation, dto, status, "searchProcessCd", "pjt.process_cd");
                }
            }
            ProjectRunDTO dto = new ProjectRunDTO(); dto.setSearchRunCd(status);
            prepareRun.invoke(runs, dto, user);
            check(Objects.equals(dto.getSearchRunCd(), status), "Run content/export preparation added statuses");
            check(user.getId().equals(dto.getSearchUserId()), "Runner scope lost");
            for (String operation : new String[] {"selectProjectRunList", "selectProjectRunCount"}) {
                verifySql(config, "com.yesys.projectrun.ProjectRunMapper." + operation, dto, status, "searchRunCd", "run.run_cd");
            }
        }
        for (String status : new String[] {null, "", "WAITING", "WAITING,GOING"}) {
            ProjectDTO project = new ProjectDTO(); project.setSearchProcessCd(status);
            projects.list(project, request, new ExtendedModelMap());
            check(Objects.equals(project.getSearchProcessCd(), status == null ? "WAITING,GOING" : status), "Project initial selection mismatch");
            ProjectDTO permit = new ProjectDTO(); permit.setSearchProcessCd(status);
            projects.permitList(permit, request, new ExtendedModelMap());
            check(Objects.equals(permit.getSearchProcessCd(), status == null ? "WAITING,GOING" : status), "Permit initial selection mismatch");
            check("PERMIT,INSPECTION".equals(permit.getSearchTypeCd()), "Permit type default lost");
            ProjectRunDTO run = new ProjectRunDTO(); run.setSearchRunCd(status);
            runs.list(run, request, new ExtendedModelMap());
            check(Objects.equals(run.getSearchRunCd(), status == null ? "WAITING,GOING" : status), "Run initial selection mismatch");
        }
        try {
            for (String types : new String[] {null, "", "AGREE", "AGREE,INSPECTION"}) {
                ProjectDTO project = new ProjectDTO(); project.setSearchTypeCd(types);
                projects.list(project, request, new ExtendedModelMap());
                check(Objects.equals(project.getSearchTypeCd(), types == null ? "AGREE,COVER,PERMIT,INSPECTION" : types), "Project type defaults or selection changed");
                ProjectDTO permit = new ProjectDTO(); permit.setSearchTypeCd(types);
                projects.permitList(permit, request, new ExtendedModelMap());
                check(Objects.equals(permit.getSearchTypeCd(), types == null ? "PERMIT,INSPECTION" : types), "Permit type defaults or selection changed");
            }
        } finally {
            com.yesys.code.CodeCache.setCodeList(originalCodes);
        }
        System.out.println("PASS: all configured project types, permit/inspection defaults, and explicit selections preserved");
        System.out.println("PASS: project/permit/run list and count SQL reject missing/empty statuses and bind selected states");
        System.out.println("PASS: first-visit defaults, explicit empty selections, export preparation and runner scope");
    }
}