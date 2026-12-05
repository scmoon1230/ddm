<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>환경설정</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/prprt.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="환경설정 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${prprtSearch.searchDelYn}' />" data-search-use-yn="<c:out value='${prprtSearch.searchUseYn}' />" action="<c:url value='/prprt/list' />
        <input type="hidden" name="searchDelYn" value="<c:out value='${prprtSearch.searchDelYn}' />">
        <input type="hidden" name="searchUseYn" value="<c:out value='${prprtSearch.searchUseYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${prprtSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${prprtSearch.sortDirection}' />">
			<div class="form-group">
				<label for="searchPrprtKey">설정키</label>
				<input type="text" id="searchPrprtKey" name="searchPrprtKey" class="form-control" value="<c:out value='${prprtSearch.searchPrprtKey}' />">
			</div>
			<div class="form-group">
				<label for="searchPrprtValue">설정값</label>
				<input type="text" id="searchPrprtValue" name="searchPrprtValue" class="form-control" value="<c:out value='${prprtSearch.searchPrprtValue}' />">
			</div>
			<div class="form-group">
				<label for="searchDefaultValue">기본값</label>
				<input type="text" id="searchDefaultValue" name="searchDefaultValue" class="form-control" value="<c:out value='${prprtSearch.searchDefaultValue}' />">
			</div>
			<div class="form-group">
				<label for="searchComment">설명</label>
				<input type="text" id="searchComment" name="searchComment" class="form-control" value="<c:out value='${prprtSearch.searchComment}' />">
			</div>
		<!--
			<div class="form-group"><label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${prprtSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${prprtSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${prprtSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${prprtSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		 -->
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goPrprtList();">검색</button>
				<a href="<c:url value='/prprt/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div id="prprtListResults" data-page="<c:out value='${prprtSearch.page}' />">
    <p id="prprtListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-write" onclick="goPrprtWrite();">등록</button>
        </div>
    </div>
</div>
</body>
</html>
