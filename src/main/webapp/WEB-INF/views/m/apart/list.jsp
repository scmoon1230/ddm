<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>아파트</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/apart.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="아파트 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${apartSearch.searchDelYn}' />" data-search-use-yn="<c:out value='${apartSearch.searchUseYn}' />" action="<c:url value='/apart/list' />" method="post">
        <input type="hidden" name="searchDelYn" value="<c:out value='${apartSearch.searchDelYn}' />">
        <input type="hidden" name="searchUseYn" value="<c:out value='${apartSearch.searchUseYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField"     value="<c:out value='${apartSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${apartSearch.sortDirection}' />">
			<div class="form-group">
				<label for="searchNm">아파트명</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="<c:out value='${apartSearch.searchNm}' />">
			</div>
		 	<div class="form-group">
				<label for="searchAddr1">주소</label>
				<input type="text" id="searchAddr1" name="searchAddr1" class="form-control" value="<c:out value='${apartSearch.searchAddr1}' />">
			</div>
		<!--
			<div class="form-group">
				<label for="searchPhone">전화</label>
				<input type="text" id="searchPhone" name="searchPhone" class="form-control" value="<c:out value='${apartSearch.searchPhone}' />">
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchEmail">이메일</label>
				<input type="text" id="searchEmail" name="searchEmail" class="form-control" value="<c:out value='${apartSearch.searchEmail}' />">
			</div>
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

		 -->
            <div class="form-group">
                <label for="apartListSort">정렬</label>
                <select id="apartListSort" class="form-control">
                    <option value="regDate:desc" ${empty apartSearch.sortField or (apartSearch.sortField eq 'regDate' and apartSearch.sortDirection eq 'desc') ? 'selected' : ''}>등록일자 ▼</option>
                    <option value="regDate:asc" ${apartSearch.sortField eq 'regDate' and apartSearch.sortDirection ne 'desc' ? 'selected' : ''}>등록일자 ▲</option>
                    <option value="nm:desc" ${apartSearch.sortField eq 'nm' and apartSearch.sortDirection eq 'desc' ? 'selected' : ''}>아파트명 ▼</option>
                    <option value="nm:asc" ${apartSearch.sortField eq 'nm' and apartSearch.sortDirection ne 'desc' ? 'selected' : ''}>아파트명 ▲</option>
                    <option value="phone:desc" ${apartSearch.sortField eq 'phone' and apartSearch.sortDirection eq 'desc' ? 'selected' : ''}>전화번호 ▼</option>
                    <option value="phone:asc" ${apartSearch.sortField eq 'phone' and apartSearch.sortDirection ne 'desc' ? 'selected' : ''}>전화번호 ▲</option>
                    <option value="addr1:desc" ${apartSearch.sortField eq 'addr1' and apartSearch.sortDirection eq 'desc' ? 'selected' : ''}>주소 ▼</option>
                    <option value="addr1:asc" ${apartSearch.sortField eq 'addr1' and apartSearch.sortDirection ne 'desc' ? 'selected' : ''}>주소 ▲</option>
                </select>
            </div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goApartList();">검색</button>
				<a href="<c:url value='/apart/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div id="apartListResults" data-page="<c:out value='${apartSearch.page}' />">
    <p id="apartListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-write" onclick="goApartWrite();">등록</button>
        </div>
    </div>
</div>
</body>
</html>
