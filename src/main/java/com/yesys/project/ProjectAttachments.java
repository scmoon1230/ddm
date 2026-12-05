package com.yesys.project;

import java.sql.*;
import java.util.Objects;
import org.apache.ibatis.session.SqlSession;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import com.yesys.attach.*;
import com.yesys.user.UserDTO;
import jakarta.servlet.http.HttpServletRequest;

@Component
public class ProjectAttachments implements AttachOwner {
    public String parentTable() { return "project"; }

    public String menu() { return "project"; }

    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        ProjectDTO lookup = new ProjectDTO();
        lookup.setId(key);

        ProjectDTO row = new ProjectDAO().getDetail(lookup);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getId();
    }

    public static AttachTarget target(ProjectDTO run, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) return;
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id FROM project WHERE id=? FOR UPDATE")) {
                    statement.setString(1, run.getId());

                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                    }
                }
            }

            public String parentTable() { return "project"; }
            public String parentId() { return run.getId(); }

            public void save(SqlSession session) {
                ProjectDTO existing = null;
                if (!create) {
                    ProjectDTO key = new ProjectDTO();
                    key.setId(run.getId());
                    existing = session.getMapper(ProjectMapper.class).selectProjectDetail(key);
                }
                if (create) session.getMapper(ProjectMapper.class).insertProject(run);
                else session.getMapper(ProjectMapper.class).updateProject(run);
                if (create && run.getRunnerId() != null && !run.getRunnerId().isBlank()) {
                    com.yesys.projectrun.ProjectRunDTO record = new com.yesys.projectrun.ProjectRunDTO();
                    record.setProjectId(run.getId());
                    record.setUserId(run.getRunnerId());
                    record.setRunDate(Objects.toString(run.getRunDate(), ""));
                    record.setRunCd("WAITING");
                    record.setComment("");
                    record.setDelYn("N");
                    record.setRegUserId(user.getId());
                    session.getMapper(com.yesys.projectrun.ProjectRunMapper.class).insertProjectRun(record);
                } else if (!create && existing != null) {
                    String oldRunner = Objects.toString(existing.getRunnerId(), "");
                    String oldDate = Objects.toString(existing.getRunDate(), "").replace("-", "");
                    String newRunner = run.getRunnerId();
                    String newDate = run.getRunDate();
                    boolean runnerChanged = newRunner != null && !Objects.equals(newRunner, oldRunner);
                    boolean dateChanged = newDate != null && !Objects.equals(newDate, oldDate);
                    String newStatus = run.getProcessCd();
                    boolean statusChanged = newStatus != null && !Objects.equals(newStatus, Objects.toString(existing.getProcessCd(), ""));
                    if (runnerChanged || dateChanged || statusChanged) {
                        session.getMapper(com.yesys.projectrun.ProjectRunMapper.class).updateProjectRunsFromProject(
                            run.getId(), runnerChanged ? newRunner : null, dateChanged ? newDate : null,
                            statusChanged ? newStatus : null, user.getId());
                    }
                }
            }
        };
    }
}
