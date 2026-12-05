package com.yesys.user;

import java.util.List;

/**
 * 웹서비스 시작 및 사용자 저장 후 최신 사용자 목록을 공유하는 캐시 클래스
 */
public class UserCache {

    private static volatile List<UserDTO> userList = List.of();

    public static synchronized void setUserList(List<UserDTO> list) {
        if (list != null) {
            userList = List.copyOf(list);
        }
    }

    public static List<UserDTO> getUserList() {
        return userList;
    }

    /**
     * DB에서 사용자 정보를 읽어와 메모리를 갱신
     */
    public static synchronized void refresh() {
        try {
            UserDAO userDAO = new UserDAO();
            UserDTO userDTO = new UserDTO();
            userDTO.setPage(1);
            userDTO.setRecordPerPage(9999);
            userDTO.setSearchUseYn("Y");
            userDTO.setSearchDelYn("N");
            //userDTO.setOrderBy("USR_NM");
            userDTO.setSortField("nm");
            List<UserDTO> list = userDAO.getList(userDTO);
            setUserList(list);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
