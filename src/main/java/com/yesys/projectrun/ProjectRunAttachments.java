package com.yesys.projectrun;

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
public class ProjectRunAttachments implements AttachOwner {
    public String parentTable() { return "project_run"; }

    public String menu() { return "projectRun"; }

    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank() || subKey == null || subKey.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        ProjectRunDTO lookup = new ProjectRunDTO();
        lookup.setProjectId(key);
        lookup.setRunSeq(subKey);
        ProjectRunDTO row = new ProjectRunDAO().getDetail(lookup);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getProjectId() + ":" + row.getRunSeq();
    }

    public static AttachTarget target(ProjectRunDTO run, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) return;
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id,user_id FROM project_run WHERE project_id=? AND run_seq=? FOR UPDATE")) {
                    statement.setString(1, run.getProjectId());
                    statement.setString(2, run.getRunSeq());
                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()) && !"RUNNER".equals(user.getRoleCd())
                            )
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                        if ("RUNNER".equalsIgnoreCase(user.getRoleCd())) {
                            if (!Objects.equals(user.getId(), row.getString(2)))
                                throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                            run.setUserId(row.getString(2));
                        }
                    }
                }
            }

            public String parentTable() { return "project_run"; }
            public String parentId() { return run.getProjectId() + ":" + run.getRunSeq(); }

            public void save(SqlSession session) {
                if (create) session.getMapper(ProjectRunMapper.class).insertProjectRun(run);
                else session.getMapper(ProjectRunMapper.class).updateProjectRun(run);
            }
        };
    }
}
