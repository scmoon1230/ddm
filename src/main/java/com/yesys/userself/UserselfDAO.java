package com.yesys.userself;

import org.apache.ibatis.session.SqlSession;
import com.yesys.comm.MyBatisUtil;

public class UserselfDAO {
    public UserselfDTO getDetail(String id) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession()) {
            return session.getMapper(UserselfMapper.class).selectSelf(id);
        }
    }

    public int update(UserselfDTO user) {
        try (SqlSession session = MyBatisUtil.getSqlSessionFactory().openSession(true)) {
            return session.getMapper(UserselfMapper.class).updateSelf(user);
        }
    }
}