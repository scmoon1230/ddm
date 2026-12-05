package com.yesys.apart;

import com.yesys.comm.PageDTO;

public class ApartDTO extends PageDTO {
	public ApartDTO() {
		super();
	}

	public ApartDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String id;
	private String nm;
	private String phone;
	private String fax;
	private String email;
	private String officeLoc;
	private String addr1;
	private String addr2;
	private String addr3;
	private Float pointX;
	private Float pointY;
	private String comment;

	private String contractorId;
	private String processCd;

	private String searchId;
	private String searchNm;
	private String searchAddr1;
	private String searchAddr2;
	private String searchAddr3;
	private String searchPhone;
	private String searchEmail;
	private String searchUseYn;
	private String searchDelYn;
	private String searchContractorId;
	private String searchProcessCd;

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getNm() {
		return nm;
	}

	public void setNm(String nm) {
		this.nm = nm;
	}

	public String getAddr1() {
		return addr1;
	}

	public void setAddr1(String addr1) {
		this.addr1 = addr1;
	}

	public String getAddr2() {
		return addr2;
	}

	public void setAddr2(String addr2) {
		this.addr2 = addr2;
	}

	public String getAddr3() {
		return addr3;
	}

	public void setAddr3(String addr3) {
		this.addr3 = addr3;
	}

	public String getPhone() {
		return phone;
	}

	public void setPhone(String phone) {
		this.phone = phone;
	}

	public String getFax() {
		return fax;
	}

	public void setFax(String fax) {
		this.fax = fax;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getOfficeLoc() { return officeLoc; }
	public void setOfficeLoc(String officeLoc) { this.officeLoc = officeLoc; }

	public Float getPointX() { return pointX; }
	public void setPointX(Float pointX) { this.pointX = pointX; }
	public Float getPointY() { return pointY; }
	public void setPointY(Float pointY) { this.pointY = pointY; }

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getContractorId() {
		return contractorId;
	}

	public void setContractorId(String contractorId) {
		this.contractorId = contractorId;
	}

	public String getProcessCd() {
		return processCd;
	}

	public void setProcessCd(String processCd) {
		this.processCd = processCd;
	}

	public String getSearchId() {
		return searchId;
	}

	public void setSearchId(String searchId) {
		this.searchId = searchId;
	}

	public String getSearchNm() {
		return searchNm;
	}

	public void setSearchNm(String searchNm) {
		this.searchNm = searchNm;
	}

	public String getSearchAddr1() {
		return searchAddr1;
	}

	public void setSearchAddr1(String searchAddr1) {
		this.searchAddr1 = searchAddr1;
	}

	public String getSearchAddr2() {
		return searchAddr2;
	}

	public void setSearchAddr2(String searchAddr2) {
		this.searchAddr2 = searchAddr2;
	}

	public String getSearchAddr3() {
		return searchAddr3;
	}

	public void setSearchAddr3(String searchAddr3) {
		this.searchAddr3 = searchAddr3;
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

	public String getSearchContractorId() {
		return searchContractorId;
	}

	public void setSearchContractorId(String searchContractorId) {
		this.searchContractorId = searchContractorId;
	}

	public String getSearchProcessCd() {
		return searchProcessCd;
	}

	public void setSearchProcessCd(String searchProcessCd) {
		this.searchProcessCd = searchProcessCd;
	}
}
