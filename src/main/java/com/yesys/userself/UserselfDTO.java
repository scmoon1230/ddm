package com.yesys.userself;

/** 본인 정보 조회 및 수정에 필요한 항목만 전달한다. */
public class UserselfDTO {
    private String id;
    private String loginId;
    private String nm;
    private String loginPw;
    private String phone;
    private String email;

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getLoginId() { return loginId; }
    public void setLoginId(String loginId) { this.loginId = loginId; }
    public String getNm() { return nm; }
    public void setNm(String nm) { this.nm = nm; }
    public String getLoginPw() { return loginPw; }
    public void setLoginPw(String loginPw) { this.loginPw = loginPw; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}