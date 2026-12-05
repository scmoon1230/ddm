package com.yesys.projectrun;

import com.yesys.comm.PageDTO;

public class ProjectRunDTO extends PageDTO {
	public ProjectRunDTO() {
		super();
	}

	public ProjectRunDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String searchContractorNm;
	private String searchApartNm;
	private String searchContractorId;
	private String searchApartId;
	private String searchRunDate;
    private String searchRunDateEnd;
    public String getSearchRunDateEnd() { return searchRunDateEnd; }
    public void setSearchRunDateEnd(String value) { searchRunDateEnd = formatSearchDate(value); }
    private String searchConstDateFr;
    public String getSearchConstDateFr() { return searchConstDateFr; }
    public void setSearchConstDateFr(String value) { searchConstDateFr = formatSearchDate(value); }
    private String searchConstDateFrEnd;
    public String getSearchConstDateFrEnd() { return searchConstDateFrEnd; }
    public void setSearchConstDateFrEnd(String value) { searchConstDateFrEnd = formatSearchDate(value); }
    private String searchConstDateTo;
    public String getSearchConstDateTo() { return searchConstDateTo; }
    public void setSearchConstDateTo(String value) { searchConstDateTo = formatSearchDate(value); }
    private String searchConstDateToEnd;
    public String getSearchConstDateToEnd() { return searchConstDateToEnd; }
    public void setSearchConstDateToEnd(String value) { searchConstDateToEnd = formatSearchDate(value); }
    private static String formatSearchDate(String value) {
        if (value == null) return null;
        return value.trim().replaceFirst("^(\\d{4})(\\d{2})(\\d{2})$", "$1-$2-$3");
    }
	private String searchUserId;
	private String searchRunCd;
	private String searchComment;
	private String searchDelYn;

	private String projectId;
	private String runSeq;
	private String contractorId;
	private String contractorNm;
	private String apartId;
	private String apartNm;
	private String apartAddr;
	private String runDate;
	private String userId;
	private String userNm;
	private String runCd;
	private String runNm;
	private String comment;
	private String addrDetail;
    private String constDateFr;
    private String constDateTo;
    public String getConstDateTo() { return constDateTo; }
    public void setConstDateTo(String constDateTo) { this.constDateTo = constDateTo; }
	private String typeCd;
	private String typeNm;

	public String getApartId() {
		return apartId;
	}

	public void setApartId(String apartId) {
		this.apartId = apartId;
	}

	public String getApartNm() {
		return apartNm;
	}

	public void setApartNm(String apartNm) {
		this.apartNm = apartNm;
	}

	public String getApartAddr() {
		return apartAddr;
	}

	public void setApartAddr(String apartAddr) {
		this.apartAddr = apartAddr;
	}

	public String getContractorId() {
		return contractorId;
	}

	public void setContractorId(String contractorId) {
		this.contractorId = contractorId;
	}

	public String getContractorNm() {
		return contractorNm;
	}

	public void setContractorNm(String contractorNm) {
		this.contractorNm = contractorNm;
	}

	public String getProjectId() {
		return projectId;
	}

	public void setProjectId(String projectId) {
		this.projectId = projectId;
	}

	public String getRunSeq() {
		return runSeq;
	}

	public void setRunSeq(String runSeq) {
		this.runSeq = runSeq;
	}

	public String getRunDate() {
		return runDate;
	}

	public void setRunDate(String runDate) {
		this.runDate = runDate;
	}

	public String getUserId() {
		return userId;
	}

	public void setUserId(String userId) {
		this.userId = userId;
	}

	public String getUserNm() {
		return userNm;
	}

	public void setUserNm(String userNm) {
		this.userNm = userNm;
	}

	public String getRunCd() {
		return runCd;
	}

	public void setRunCd(String runCd) {
		this.runCd = runCd;
	}

	public String getRunNm() {
		return runNm;
	}

	public void setRunNm(String runNm) {
		this.runNm = runNm;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

	public String getAddrDetail() {
		return addrDetail;
	}

	public void setAddrDetail(String addrDetail) {
		this.addrDetail = addrDetail;
	}

	public String getTypeCd() {
		return typeCd;
	}

	public void setTypeCd(String typeCd) {
		this.typeCd = typeCd;
	}

	public String getTypeNm() {
		return typeNm;
	}

	public void setTypeNm(String typeNm) {
		this.typeNm = typeNm;
	}

	public String getSearchContractorNm() {
		return searchContractorNm;
	}

	public void setSearchContractorNm(String searchContractorNm) {
		this.searchContractorNm = searchContractorNm;
	}

	public String getSearchApartNm() {
		return searchApartNm;
	}

	public void setSearchApartNm(String searchApartNm) {
		this.searchApartNm = searchApartNm;
	}

	public String getSearchContractorId() {
		return searchContractorId;
	}

	public void setSearchContractorId(String searchContractorId) {
		this.searchContractorId = searchContractorId;
	}

	public String getSearchApartId() {
		return searchApartId;
	}

	public void setSearchApartId(String searchApartId) {
		this.searchApartId = searchApartId;
	}

	public String getSearchRunDate() {
		return searchRunDate;
	}

	public void setSearchRunDate(String searchRunDate) {
		this.searchRunDate = formatSearchDate(searchRunDate);
	}

	public String getSearchUserId() {
		return searchUserId;
	}

	public void setSearchUserId(String searchUserId) {
		this.searchUserId = searchUserId;
	}

	public String getSearchRunCd() {
		return searchRunCd;
	}

	public void setSearchRunCd(String searchRunCd) {
		this.searchRunCd = searchRunCd;
	}

	public String getSearchComment() {
		return searchComment;
	}

	public void setSearchComment(String searchComment) {
		this.searchComment = searchComment;
	}

	public String getSearchDelYn() {
		return searchDelYn;
	}

	public void setSearchDelYn(String searchDelYn) {
		this.searchDelYn = searchDelYn;
	}
    public String getConstDateFr() { return constDateFr; }
    public void setConstDateFr(String constDateFr) { this.constDateFr = constDateFr; }
}
