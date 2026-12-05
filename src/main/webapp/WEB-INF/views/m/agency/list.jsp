<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>발주처</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/agency.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="발주처 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${agencySearch.searchDelYn}' />" data-search-use-yn="<c:out value='${agencySearch.searchUseYn}' />" action="<c:url value='/agency/list' />" method="post">
        <input type="hidden" name="searchDelYn" value="<c:out value='${agencySearch.searchDelYn}' />">
        <input type="hidden" name="searchUseYn" value="<c:out value='${agencySearch.searchUseYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${agencySearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${agencySearch.sortDirection}' />">
			<div class="form-group">
				<label for="searchNm">발주처명</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="<c:out value='${agencySearch.searchNm}' />">
			</div>
			<div class="form-group">
				<label for="searchPhone">전화</label>
				<input type="text" id="searchPhone" name="searchPhone" class="form-control" value="<c:out value='${agencySearch.searchPhone}' />">
			</div>
		<!--
			<div class="form-group">
				<label for="searchEmail">이메일</label>
				<input type="text" id="searchEmail" name="searchEmail" class="form-control" value="<c:out value='${agencySearch.searchEmail}' />">
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${agencySearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${agencySearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${agencySearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${agencySearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		 -->
            <div class="form-group">
                <label for="agencyListSort">정렬</label>
                <select id="agencyListSort" class="form-control">
                    <option value="regDate:desc" ${empty agencySearch.sortField or (agencySearch.sortField eq 'regDate' and agencySearch.sortDirection eq 'desc') ? 'selected' : ''}>등록일자 ▼</option>
                    <option value="regDate:asc" ${agencySearch.sortField eq 'regDate' and agencySearch.sortDirection ne 'desc' ? 'selected' : ''}>등록일자 ▲</option>
                    <option value="nm:desc" ${agencySearch.sortField eq 'nm' and agencySearch.sortDirection eq 'desc' ? 'selected' : ''}>발주처명 ▼</option>
                    <option value="nm:asc" ${agencySearch.sortField eq 'nm' and agencySearch.sortDirection ne 'desc' ? 'selected' : ''}>발주처명 ▲</option>
                    <option value="phone:desc" ${agencySearch.sortField eq 'phone' and agencySearch.sortDirection eq 'desc' ? 'selected' : ''}>전화번호 ▼</option>
                    <option value="phone:asc" ${agencySearch.sortField eq 'phone' and agencySearch.sortDirection ne 'desc' ? 'selected' : ''}>전화번호 ▲</option>
                </select>
            </div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goAgencyList();">검색</button>
				<a href="<c:url value='/agency/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div id="agencyListResults" data-page="<c:out value='${agencySearch.page}' />">
    <p id="agencyListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-write" onclick="goAgencyWrite();">등록</button>
        </div>
    </div>
</div>
</body>
</html>