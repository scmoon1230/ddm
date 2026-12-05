package com.yesys.userself;

import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserselfMapper {
    UserselfDTO selectSelf(String id);
    int updateSelf(UserselfDTO user);
}