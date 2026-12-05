package com.yesys.agency;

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
public class AgencyAttachments implements AttachOwner {
    public String parentTable() { return "agency"; }

    public String menu() { return "agency"; }

    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        
        

        AgencyDTO row = new AgencyDAO().getDetail(key);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getId();
    }

    public static AttachTarget target(AgencyDTO agency, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) return;
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id FROM agency WHERE id=? FOR UPDATE")) {
                    statement.setString(1, agency.getId());

                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                    }
                }
            }

            public String parentTable() { return "agency"; }
            public String parentId() { return agency.getId(); }

            public void save(SqlSession session) {
                if (create) session.getMapper(AgencyMapper.class).insertAgency(agency);
                else session.getMapper(AgencyMapper.class).updateAgency(agency);
            }
        };
    }
}