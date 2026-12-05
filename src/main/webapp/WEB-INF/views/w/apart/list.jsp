<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>아파트</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/apart.js' />"></script>
    <script src="<c:url value='/js/list-excel.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>아파트 목록</h2>
        <span class="menu-attachment-summary">첨부파일 <fmt:formatNumber value="${menuAttachmentSummary.fileCount}"/>개 / <c:out value="${menuAttachmentSummary.totalMbDisplay}"/> MB</span>
		<div class="content-header-actions">
		    <button type="button" class="btn-excel" data-export-list aria-label="검색 결과 전체 엑셀 다운로드" title="검색 조건에 해당하는 전체 목록을 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button>
		    <button type="button" class="btn-write" onclick="goApartWrite();">등록</button>
		</div>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${apartSearch.searchDelYn}' />" data-search-use-yn="<c:out value='${apartSearch.searchUseYn}' />" action="<c:url value='/apart/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField"     value="<c:out value='${apartSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${apartSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchNm">아파트명</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="<c:out value='${apartSearch.searchNm}' />">
			</div>
		 	<div class="form-group">
				<label for="searchAddr1">주소</label>
				<input type="text" id="searchAddr1" name="searchAddr1" class="form-control" value="<c:out value='${apartSearch.searchAddr1}' />">
			</div>
			<div class="form-group">
				<label for="searchPhone">전화</label>
				<input type="text" id="searchPhone" name="searchPhone" class="form-control" value="<c:out value='${apartSearch.searchPhone}' />">
			</div>
			<div class="form-group">
				<label for="searchEmail">이메일</label>
				<input type="text" id="searchEmail" name="searchEmail" class="form-control" value="<c:out value='${apartSearch.searchEmail}' />">
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		</c:if>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${apartSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${apartSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${apartSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${apartSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goApartList();">검색</button>
				<a href="<c:url value='/apart/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div class="list-results" id="apartListResults" data-page="<c:out value='${apartSearch.page}' />">
    <p id="apartListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="아파트 목록" tabindex="0">
    	<table class="list-table apart-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-excel" data-export-list aria-label="검색 결과 전체 엑셀 다운로드" title="검색 조건에 해당하는 전체 목록을 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button>
            <button type="button" class="btn-write" onclick="goApartWrite();">등록</button>
        </div>
    </div>

</div>
</main>
</body>
</html>
