package com.yesys.user;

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
public class UserAttachments implements AttachOwner {
    public String parentTable() { return "user"; }

    public String menu() { return "user"; }

    public String parentId(String key, String subKey, HttpServletRequest request) {
        if (key == null || key.isBlank())
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        
        

        UserDTO row = new UserDAO().getDetail(key);
        if (row == null) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return row.getId();
    }

    public static AttachTarget target(UserDTO item, UserDTO user, boolean create) {
        return new AttachTarget() {
            public void lockForUpdate(SqlSession session) throws SQLException {
                if (create) return;
                try (PreparedStatement statement = session.getConnection().prepareStatement(
                    "SELECT reg_user_id FROM user WHERE id=? FOR UPDATE")) {
                    statement.setString(1, item.getId());

                    try (ResultSet row = statement.executeQuery()) {
                        if (!row.next()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
                        if (!Objects.equals(user.getLoginId(), row.getString(1)) &&
                            !"ADMIN".equals(user.getRoleCd()) && !"MANAGER".equals(user.getRoleCd()))
                            throw new ResponseStatusException(HttpStatus.FORBIDDEN);
                    }
                }
            }

            public String parentTable() { return "user"; }
            public String parentId() { return item.getId(); }

            public void save(SqlSession session) {
                if (create) session.getMapper(UserMapper.class).insertUser(item);
                else session.getMapper(UserMapper.class).updateUser(item);
            }
        };
    }
}
