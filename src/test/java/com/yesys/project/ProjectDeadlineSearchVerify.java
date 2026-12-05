package com.yesys.project;
import com.yesys.comm.MyBatisUtil;
public class ProjectDeadlineSearchVerify {
    public static void main(String[] args) throws Exception {
        ProjectDTO dto = new ProjectDTO(); dto.setSearchTypeCd("PERMIT,INSPECTION"); dto.setSearchProcessCd("WAITING,GOING");
        dto.setSearchPermitDeadline("20261101"); dto.setSearchPermitDeadlineEnd("2026-11-30");
        dto.setSearchInspectionDeadline("2026-12-01"); dto.setSearchInspectionDeadlineEnd("2026-12-31");
        var config = MyBatisUtil.getSqlSessionFactory().getConfiguration();
        for (String operation : new String[]{"selectProjectList","selectProjectCount"}) {
            var bound = config.getMappedStatement("com.yesys.project.ProjectMapper."+operation).getBoundSql(dto);
            String sql = bound.getSql();
            for (String column : new String[]{"permit_deadline","inspection_deadline"}) {
                if (!sql.contains("LEFT(pjt."+column+", 8) >=") || !sql.contains("LEFT(pjt."+column+", 8) <=")) throw new AssertionError("Deadline range missing");
            }
            if(sql.contains("pjt.const_date_fr >=") || sql.contains("pjt.const_date_to >=")) throw new AssertionError("Construction filters applied");
        }
        var validate = ProjectController.class.getDeclaredMethod("validateSearchPeriods",ProjectDTO.class); validate.setAccessible(true);
        var controller = new ProjectController();
        if(validate.invoke(controller,dto)!=null) throw new AssertionError("Valid ranges rejected");
        dto.setSearchPermitDeadlineEnd("2026-10-31");
        if(validate.invoke(controller,dto)==null) throw new AssertionError("Reversed permit range accepted");
        dto.setSearchPermitDeadlineEnd("2026-11-30"); dto.setSearchInspectionDeadline("2026-02-30");
        if(validate.invoke(controller,dto)==null) throw new AssertionError("Invalid date accepted");
        System.out.println("PASS: permit/inspection deadline range SQL, date normalization and invalid/reversed range validation");
    }
}