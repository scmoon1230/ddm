package com.yesys.user;

import com.yesys.comm.PageDTO;

public class UserDTO extends PageDTO {
	public UserDTO() {
		super();
	}

	public UserDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String searchLoginId;
	private String searchNm;
	private String searchPhone;
	private String searchEmail;
	private String searchRankCd;
	private String searchRoleCd;
	private String searchUseYn;
	private String searchDelYn;

	private String id;
	private String loginId;
	private String loginPw;
	private String nm;
	private String phone;
	private String email;
	private String rankCd;
	private String rankNm;
	private String roleCd;
	private String roleNm;
	private String typeCd;
	private String typeNm;
	private String comment;

	private String contextSubPath;	// 로그인 후 사용자의 contextPath를 구분하기 위해 추가, 예: "m" 또는 "w"

	public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public String getLoginId() { return loginId; }
	public void setLoginId(String loginId) { this.loginId = loginId; }
	public String getLoginPw() { return loginPw; }
	public void setLoginPw(String loginPw) { this.loginPw = loginPw; }
	public String getNm() { return nm; }
	public void setNm(String nm) { this.nm = nm; }
	public String getPhone() { return phone; }
	public void setPhone(String phone) { this.phone = phone; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getRankCd() { return rankCd; }
	public void setRankCd(String rankCd) { this.rankCd = rankCd; }
	public String getRankNm() { return rankNm; }
	public void setRankNm(String rankNm) { this.rankNm = rankNm; }
	public String getRoleCd() { return roleCd; }
	public void setRoleCd(String roleCd) { this.roleCd = roleCd; }
	public String getRoleNm() { return roleNm; }
	public void setRoleNm(String roleNm) { this.roleNm = roleNm; }
	public String getTypeCd() { return typeCd; }
	public void setTypeCd(String typeCd) { this.typeCd = typeCd; }
	public String getTypeNm() { return typeNm; }
	public void setTypeNm(String typeNm) { this.typeNm = typeNm; }
	public String getComment() { return comment; }
	public void setComment(String comment) { this.comment = comment; }

	public String getContextSubPath() { return contextSubPath; }
	public void setContextSubPath(String contextSubPath) { this.contextSubPath = contextSubPath; }

	public String getSearchLoginId() {
		return searchLoginId;
	}

	public void setSearchLoginId(String searchLoginId) {
		this.searchLoginId = searchLoginId;
	}

	public String getSearchNm() {
		return searchNm;
	}

	public void setSearchNm(String searchNm) {
		this.searchNm = searchNm;
	}

	public String getSearchPhone() {
		return searchPhone;
	}

	public void setSearchPhone(String searchPhone) {
		this.searchPhone = searchPhone;
	}

	public String getSearchEmail() {
		return searchEmail;
	}

	public void setSearchEmail(String searchEmail) {
		this.searchEmail = searchEmail;
	}

	public String getSearchRankCd() {
		return searchRankCd;
	}

	public void setSearchRankCd(String searchRankCd) {
		this.searchRankCd = searchRankCd;
	}

	public String getSearchRoleCd() {
		return searchRoleCd;
	}

	public void setSearchRoleCd(String searchRoleCd) {
		this.searchRoleCd = searchRoleCd;
	}

	public String getSearchUseYn() {
		return searchUseYn;
	}

	public void setSearchUseYn(String searchUseYn) {
		this.searchUseYn = searchUseYn;
	}

	public String getSearchDelYn() {
		return searchDelYn;
	}

	public void setSearchDelYn(String searchDelYn) {
		this.searchDelYn = searchDelYn;
	}
}