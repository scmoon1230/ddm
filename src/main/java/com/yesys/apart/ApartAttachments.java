package com.yesys.apart;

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
public class ApartAttachments implements AttachOwner {
    public String parentTable() { return "apart"; }

    public String menu() { return "apart"; }

    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        
        

        ApartDTO row = new ApartDAO().getDetail(key);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getId();
    }

    public static AttachTarget target(ApartDTO apart, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) return;
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id FROM apart WHERE id=? FOR UPDATE")) {
                    statement.setString(1, apart.getId());

                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                    }
                }
            }

            public String parentTable() { return "apart"; }
            public String parentId() { return apart.getId(); }

            public void save(SqlSession session) {
                if (create) session.getMapper(ApartMapper.class).insertApart(apart);
                else session.getMapper(ApartMapper.class).updateApart(apart);
            }
        };
    }
}
