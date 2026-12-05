package com.yesys.project;

import com.yesys.comm.PageDTO;

public class ProjectDTO extends PageDTO {
	public ProjectDTO() {
		super();
	}

	public ProjectDTO(int page, int totalRecordCount, String contextSubPath) {
		super(page, totalRecordCount, contextSubPath);
	}

	private String searchAgencyNm;
	private String searchContractorNm;
	private String searchApartNm;
    private String searchRunnerId;
    public String getSearchRunnerId() { return searchRunnerId; }
    public void setSearchRunnerId(String value) { searchRunnerId = value; }
	private String searchAgencyId;
	private String searchContractorId;
	private String searchApartId;
	private String searchAddrDetail;
	private String searchTypeCd;
	private String searchProcessCd;
	private String searchConstDateFr;
	private String searchConstDateTo;
    private String searchConstDateFrEnd;
    private String searchConstDateToEnd;
    public String getSearchConstDateFrEnd() { return searchConstDateFrEnd; }
    public void setSearchConstDateFrEnd(String value) { searchConstDateFrEnd = formatSearchDate(value); }
    public String getSearchConstDateToEnd() { return searchConstDateToEnd; }
    public void setSearchConstDateToEnd(String value) { searchConstDateToEnd = formatSearchDate(value); }
    private String searchPermitDeadline;
    public String getSearchPermitDeadline() { return searchPermitDeadline; }
    public void setSearchPermitDeadline(String value) { searchPermitDeadline = formatSearchDate(value); }
    private String searchPermitDeadlineEnd;
    public String getSearchPermitDeadlineEnd() { return searchPermitDeadlineEnd; }
    public void setSearchPermitDeadlineEnd(String value) { searchPermitDeadlineEnd = formatSearchDate(value); }
    private String searchInspectionDeadline;
    public String getSearchInspectionDeadline() { return searchInspectionDeadline; }
    public void setSearchInspectionDeadline(String value) { searchInspectionDeadline = formatSearchDate(value); }
    private String searchInspectionDeadlineEnd;
    public String getSearchInspectionDeadlineEnd() { return searchInspectionDeadlineEnd; }
    public void setSearchInspectionDeadlineEnd(String value) { searchInspectionDeadlineEnd = formatSearchDate(value); }
    private static String formatSearchDate(String value) {
        if (value == null) return null;
        return value.trim().replaceFirst("^(\\d{4})(\\d{2})(\\d{2})$", "$1-$2-$3");
    }
	private String searchNoisyDate;
	private String searchDelYn;

	private String id;
	private String agencyId;
	private String agencyNm;
	private String contractorId;
	private String contractorNm;
	private String apartId;
	private String apartNm;
	private String addrDetail;
    private String proprietorNm;
    private String proprietorPhone;
    private String chargerNm;
    private String chargerPhone;
	private String constDateFr;
	private String constDateTo;
    private String completionDateRequest;
    private String completionDateResult;
	private Integer constDays;
    private Integer workDays;
    private boolean constDaysSpecified;
    private boolean workDaysSpecified;
	private String noisyDate;
	private String typeCd;
	private String typeNm;
	private String processCd;
	private String processNm;
	private String actionCd;
	private String actionNm;
	private String comment;
    private String runnerId;
    private String runnerNm;
    private String runDate;
    public String getRunnerId() { return runnerId; }
    public void setRunnerId(String value) { runnerId = value; }
    public String getRunnerNm() { return runnerNm; }
    public void setRunnerNm(String value) { runnerNm = value; }
    public String getRunDate() { return runDate; }
    public void setRunDate(String value) { runDate = value; }

    private String permitDate;
    private String inspectionTargetCd;
    private String inspectionTargetNm;
    public String getInspectionTargetCd() { return inspectionTargetCd; }
    public void setInspectionTargetCd(String value) { inspectionTargetCd = value; }
    public String getInspectionTargetNm() { return inspectionTargetNm; }
    public void setInspectionTargetNm(String value) { inspectionTargetNm = value; }
    private String firesafetyDate;
    private String inspectionDate;
    private String permitDeadline;
    private String inspectionDeadline;

	public String getAgencyId() {
		return agencyId;
	}

	public void setAgencyId(String agencyId) {
		this.agencyId = agencyId;
	}

	public String getAgencyNm() {
		return agencyNm;
	}

	public void setAgencyNm(String agencyNm) {
		this.agencyNm = agencyNm;
	}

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

	public String getId() {
		return id;
	}

	public void setId(String id) {
		this.id = id;
	}

	public String getChargerNm() { return chargerNm; }
    public void setChargerNm(String chargerNm) { this.chargerNm = chargerNm; }
    public String getChargerPhone() { return chargerPhone; }
    public void setChargerPhone(String chargerPhone) { this.chargerPhone = chargerPhone; }

    public String getProprietorNm() { return proprietorNm; }
    public void setProprietorNm(String proprietorNm) { this.proprietorNm = proprietorNm; }
    public String getProprietorPhone() { return proprietorPhone; }
    public void setProprietorPhone(String proprietorPhone) { this.proprietorPhone = proprietorPhone; }

    public String getAddrDetail() {
		return addrDetail;
	}

	public void setAddrDetail(String addrDetail) {
		this.addrDetail = addrDetail;
	}

	public String getConstDateFr() {
		return constDateFr;
	}

	public void setConstDateFr(String constDateFr) {
		this.constDateFr = constDateFr;
	}

	public String getCompletionDateRequest() { return completionDateRequest; }
    public void setCompletionDateRequest(String value) { this.completionDateRequest = value; }
    public String getCompletionDateResult() { return completionDateResult; }
    public void setCompletionDateResult(String value) { this.completionDateResult = value; }

    public String getConstDateTo() {
		return constDateTo;
	}

	public void setConstDateTo(String constDateTo) {
		this.constDateTo = constDateTo;
	}

	public Integer getConstDays() { return constDays; }
    public void setConstDays(Integer value) { constDays = value; constDaysSpecified = true; }
    public Integer getWorkDays() { return workDays; }
    public void setWorkDays(Integer value) { workDays = value; workDaysSpecified = true; }
    public boolean isConstDaysSpecified() { return constDaysSpecified; }
    public boolean isWorkDaysSpecified() { return workDaysSpecified; }

	public String getNoisyDate() {
		return noisyDate;
	}

	public void setNoisyDate(String noisyDate) {
		this.noisyDate = noisyDate;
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

	public String getProcessCd() {
		return processCd;
	}

	public void setProcessCd(String processCd) {
		this.processCd = processCd;
	}

	public String getProcessNm() {
		return processNm;
	}

	public void setProcessNm(String processNm) {
		this.processNm = processNm;
	}

	public String getActionCd() {
		return actionCd;
	}

	public void setActionCd(String actionCd) {
		this.actionCd = actionCd;
	}

	public String getActionNm() {
		return actionNm;
	}

	public void setActionNm(String actionNm) {
		this.actionNm = actionNm;
	}

	public String getComment() {
		return comment;
	}

	public void setComment(String comment) {
		this.comment = comment;
	}

    public String getPermitDate() { return permitDate; }
    public void setPermitDate(String value) { permitDate = value; }
    public String getFiresafetyDate() { return firesafetyDate; }
    public void setFiresafetyDate(String value) { firesafetyDate = value; }
    public String getInspectionDate() { return inspectionDate; }
    public void setInspectionDate(String value) { inspectionDate = value; }
    public String getPermitDeadline() { return permitDeadline; }
    public void setPermitDeadline(String value) { permitDeadline = value; }
    public String getInspectionDeadline() { return inspectionDeadline; }
    public void setInspectionDeadline(String value) { inspectionDeadline = value; }

	public String getSearchAgencyId() {
		return searchAgencyId;
	}

	public void setSearchAgencyId(String searchAgencyId) {
		this.searchAgencyId = searchAgencyId;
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

	public String getSearchAgencyNm() {
		return searchAgencyNm;
	}

	public void setSearchAgencyNm(String searchAgencyNm) {
		this.searchAgencyNm = searchAgencyNm;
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

	public String getSearchAddrDetail() {
		return searchAddrDetail;
	}

	public void setSearchAddrDetail(String searchAddrDetail) {
		this.searchAddrDetail = searchAddrDetail;
	}

	public String getSearchTypeCd() {
		return searchTypeCd;
	}

	public void setSearchTypeCd(String searchTypeCd) {
		this.searchTypeCd = searchTypeCd;
	}

	public String getSearchProcessCd() {
		return searchProcessCd;
	}

	public void setSearchProcessCd(String searchProcessCd) {
		this.searchProcessCd = searchProcessCd;
	}

	public String getSearchConstDateFr() {
		return searchConstDateFr;
	}

	public void setSearchConstDateFr(String searchConstDateFr) {
		this.searchConstDateFr = formatSearchDate(searchConstDateFr);
	}

	public String getSearchConstDateTo() {
		return searchConstDateTo;
	}

	public void setSearchConstDateTo(String searchConstDateTo) {
		this.searchConstDateTo = formatSearchDate(searchConstDateTo);
	}

	public String getSearchNoisyDate() {
		return searchNoisyDate;
	}

	public void setSearchNoisyDate(String searchNoisyDate) {
		this.searchNoisyDate = searchNoisyDate;
	}

	public String getSearchDelYn() {
		return searchDelYn;
	}

	public void setSearchDelYn(String searchDelYn) {
		this.searchDelYn = searchDelYn;
	}
}