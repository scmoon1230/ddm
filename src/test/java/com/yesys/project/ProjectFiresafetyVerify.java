package com.yesys.project;
import com.yesys.comm.MyBatisUtil;
import org.apache.ibatis.mapping.BoundSql;
public class ProjectFiresafetyVerify {
    public static void main(String[] args) throws Exception {
        ProjectController controller = new ProjectController();
        java.lang.reflect.Method normalize = ProjectController.class.getDeclaredMethod("normalizeDeadlineDate", String.class, String.class);
        normalize.setAccessible(true);
        if (!"20261116".equals(normalize.invoke(controller,"2026-11-16","방화시설설치일"))) throw new AssertionError("Date normalization");
        if (!"".equals(normalize.invoke(controller,"","방화시설설치일"))) throw new AssertionError("Empty date");
        try { normalize.invoke(controller,"2026-02-30","방화시설설치일"); throw new AssertionError("Invalid date accepted"); }
        catch (java.lang.reflect.InvocationTargetException e) { if (!(e.getCause() instanceof org.springframework.web.server.ResponseStatusException)) throw e; }
        org.springframework.web.bind.WebDataBinder binder = new org.springframework.web.bind.WebDataBinder(new ProjectDTO());
        controller.initWriteBinder(binder);
        if (!java.util.Arrays.asList(binder.getAllowedFields()).contains("firesafetyDate")) throw new AssertionError("Binding missing");
        var config = MyBatisUtil.getSqlSessionFactory().getConfiguration();
        for (String value : new String[]{null,"","20261116"}) {
            ProjectDTO dto = new ProjectDTO(); dto.setFiresafetyDate(value);
            BoundSql update = config.getMappedStatement("com.yesys.project.ProjectMapper.updateProject").getBoundSql(dto);
            if (update.getSql().contains("firesafety_date =") != (value != null)) throw new AssertionError("Update/clear date mapping");
            BoundSql insert = config.getMappedStatement("com.yesys.project.ProjectMapper.insertProject").getBoundSql(dto);
            if (!insert.getSql().contains("firesafety_date") || insert.getParameterMappings().stream().noneMatch(p -> p.getProperty().equals("firesafetyDate"))) throw new AssertionError("Insert mapping");
        }
        System.out.println("PASS: firesafety date binding, valid/empty/invalid dates, insert and partial update/clear mappings");
    }
}