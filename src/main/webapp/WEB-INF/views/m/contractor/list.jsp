<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>시공업체</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/contractor.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="시공업체 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-use-yn="<c:out value='${contractorSearch.searchUseYn}' />" data-search-del-yn="<c:out value='${contractorSearch.searchDelYn}' />" action="<c:url value='/contractor/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${contractorSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${contractorSearch.sortDirection}' />">
			<div class="form-group">
				<label for="searchNm">시공업체명</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="<c:out value='${contractorSearch.searchNm}' />">
			</div>
			<div class="form-group">
				<label for="searchPhone">전화</label>
				<input type="text" id="searchPhone" name="searchPhone" class="form-control" value="<c:out value='${contractorSearch.searchPhone}' />">
			</div>
		<!--
			<div class="form-group">
				<label for="searchEmail">이메일</label>
				<input type="text" id="searchEmail" name="searchEmail" class="form-control" value="<c:out value='${contractorSearch.searchEmail}' />">
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${contractorSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${contractorSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${contractorSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${contractorSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		 -->
            <div class="form-group">
                <label for="contractorListSort">정렬</label>
                <select id="contractorListSort" class="form-control">
                    <option value="regDate:desc" ${empty contractorSearch.sortField or (contractorSearch.sortField eq 'regDate' and contractorSearch.sortDirection eq 'desc') ? 'selected' : ''}>등록일자 ▼</option>
                    <option value="regDate:asc" ${contractorSearch.sortField eq 'regDate' and contractorSearch.sortDirection ne 'desc' ? 'selected' : ''}>등록일자 ▲</option>
                    <option value="nm:desc" ${contractorSearch.sortField eq 'nm' and contractorSearch.sortDirection eq 'desc' ? 'selected' : ''}>시공업체명 ▼</option>
                    <option value="nm:asc" ${contractorSearch.sortField eq 'nm' and contractorSearch.sortDirection ne 'desc' ? 'selected' : ''}>시공업체명 ▲</option>
                    <option value="phone:desc" ${contractorSearch.sortField eq 'phone' and contractorSearch.sortDirection eq 'desc' ? 'selected' : ''}>전화번호 ▼</option>
                    <option value="phone:asc" ${contractorSearch.sortField eq 'phone' and contractorSearch.sortDirection ne 'desc' ? 'selected' : ''}>전화번호 ▲</option>
                    <c:if test="${useAgency}">
                        <option value="agencyNm:desc" ${contractorSearch.sortField eq 'agencyNm' and contractorSearch.sortDirection eq 'desc' ? 'selected' : ''}>발주처명 ▼</option>
                        <option value="agencyNm:asc" ${contractorSearch.sortField eq 'agencyNm' and contractorSearch.sortDirection ne 'desc' ? 'selected' : ''}>발주처명 ▲</option>
                    </c:if>
                </select>
            </div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goContractorList();">검색</button>
				<a href="<c:url value='/contractor/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div id="contractorListResults" data-page="<c:out value='${contractorSearch.page}' />">
    <p id="contractorListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-write" onclick="goContractorWrite();">등록</button>
        </div>
    </div>
</div>
</body>
</html>
