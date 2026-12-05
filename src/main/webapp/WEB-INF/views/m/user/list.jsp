<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>사용자</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/user.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="사용자 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${userSearch.searchDelYn}' />" data-search-use-yn="<c:out value='${userSearch.searchUseYn}' />" action="<c:url value='/user/list' />" method="post">
        <input type="hidden" name="searchDelYn" value="<c:out value='${userSearch.searchDelYn}' />">
        <input type="hidden" name="searchUseYn" value="<c:out value='${userSearch.searchUseYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${userSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${userSearch.sortDirection}' />">
			<div class="form-group">
				<label for="searchNm">사용자명</label>
				<input type="text" id="searchNm" name="searchNm" class="form-control" value="<c:out value='${userSearch.searchNm}' />">
			</div>
			<div class="form-group">
				<label for="searchLoginId">로그인 ID</label>
				<input type="text" id="searchLoginId" name="searchLoginId" class="form-control" value="<c:out value='${userSearch.searchLoginId}' />">
			</div>
			<!--
			<div class="form-group">
				<label for="searchPhone">전화</label>
				<input type="text" id="searchPhone" name="searchPhone" class="form-control" value="<c:out value='${userSearch.searchPhone}' />">
			</div>
			<div class="form-group">
				<label for="searchEmail">이메일</label>
				<input type="text" id="searchEmail" name="searchEmail" class="form-control" value="<c:out value='${userSearch.searchEmail}' />">
			</div>
			<div class="form-group">
				<label for="searchRankCd">직급</label>
				<select id="searchRankCd" name="searchRankCd" class="form-control">
					<option value="">-- 전체 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_RANK'}">
							<option value="${code.cd}" ${code.cd == userSearch.searchRankCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			 -->
			<div class="form-group">
				<label for="searchRoleCd">역할</label>
				<select id="searchRoleCd" name="searchRoleCd" class="form-control">
					<option value="">-- 전체 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_ROLE'}">
							<option value="${code.cd}" ${code.cd == userSearch.searchRoleCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
		<!--
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchUseYn">사용여부</label>
				<select id="searchUseYn" name="searchUseYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${userSearch.searchUseYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${userSearch.searchUseYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${userSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${userSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		 -->
            <div class="form-group">
                <label for="userListSort">정렬</label>
                <select id="userListSort" class="form-control">
                    <option value="regDate:desc" ${empty userSearch.sortField or (userSearch.sortField eq 'regDate' and userSearch.sortDirection eq 'desc') ? 'selected' : ''}>등록일자 ▼</option>
                    <option value="regDate:asc" ${userSearch.sortField eq 'regDate' and userSearch.sortDirection ne 'desc' ? 'selected' : ''}>등록일자 ▲</option>
                    <option value="nm:desc" ${userSearch.sortField eq 'nm' and userSearch.sortDirection eq 'desc' ? 'selected' : ''}>이름 ▼</option>
                    <option value="nm:asc" ${userSearch.sortField eq 'nm' and userSearch.sortDirection ne 'desc' ? 'selected' : ''}>이름 ▲</option>
                    <option value="loginId:desc" ${userSearch.sortField eq 'loginId' and userSearch.sortDirection eq 'desc' ? 'selected' : ''}>로그인ID ▼</option>
                    <option value="loginId:asc" ${userSearch.sortField eq 'loginId' and userSearch.sortDirection ne 'desc' ? 'selected' : ''}>로그인ID ▲</option>
                </select>
            </div>
            <div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goUserList();">검색</button>
				<a href="<c:url value='/user/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>


	<div id="userListResults" data-page="<c:out value='${userSearch.page}' />">
    <p id="userListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-write" onclick="goUserWrite();">등록</button>
        </div>
    </div>
</div>
</body>
</html>
