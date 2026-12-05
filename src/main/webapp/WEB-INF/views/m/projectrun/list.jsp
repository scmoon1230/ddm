<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>프로젝트수행</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/projectrun.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="프로젝트수행 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${projectRunSearch.searchDelYn}' />" action="<c:url value='/projectRun/list' />" method="post">
        <input type="hidden" name="searchDelYn" value="<c:out value='${projectRunSearch.searchDelYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${projectRunSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${projectRunSearch.sortDirection}' />">
			<div class="form-group">
				<label for="searchApartNm">아파트</label>
				<input type="text" id="searchApartNm" name="searchApartNm" class="form-control" value="<c:out value='${projectRunSearch.searchApartNm}' />">
			</div>
			<div class="form-group">
				<label for="searchUserId">수행자</label>
				<c:if test="${sessionScope.loginUser.roleCd eq 'RUNNER'}">
					<input type="hidden" id="searchUserId" name="searchUserId" value="${sessionScope.loginUser.id}">
					<input type="text" class="form-control" aria-label="수행자" value="${sessionScope.loginUser.nm}" readonly>
				</c:if>
				<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
					<select id="searchUserId" name="searchUserId" class="form-control">
						<option value="">-- 전체 --</option>
						<c:forEach var="user" items="${globalUserList}">
							<c:if test="${user.typeCd eq 'USER'}">
								<option value="${user.id}" ${user.id == projectRunSearch.searchUserId ? 'selected' : ''}>${user.nm}</option>
							</c:if>
						</c:forEach>
					</select>
				</c:if>
			</div>
			
			<div class="form-group">
				<label id="searchRunLabel" title="상태를 선택하지 않으면 전체 조회합니다.">수행상태</label>
                <input type="hidden" id="searchRunCd" name="searchRunCd" value="<c:out value='${projectRunSearch.searchRunCd}' />">
                <c:set var="selectedRunCodes" value=",${projectRunSearch.searchRunCd}," />
                <div class="checkbox-group project-process-options project-run-options" role="group" aria-labelledby="searchRunLabel">
                    <c:forEach var="code" items="${globalCodeList}">
                        <c:if test="${code.grp eq 'RUN_STATE'}">
                            <c:set var="runCodeToken" value=",${code.cd}," />
                            <label>
                                <input type="checkbox" class="project-run-option" value="<c:out value='${code.cd}' />" ${fn:contains(selectedRunCodes, runCodeToken) ? 'checked' : ''}>
                                <c:out value="${code.nm}" />
                            </label>
                        </c:if>
                    </c:forEach>
                </div>
			</div>
			
		<!--
			<div class="form-group">
				<label for="searchRunDate">수행일자</label>
                <div class="project-date-range">
                    <input type="date" id="searchRunDate" name="searchRunDate" class="form-control" aria-label="수행일자 검색 시작일" value="<c:out value='${projectRunSearch.searchRunDate}' />">
                    <span aria-hidden="true">~</span>
                    <input type="date" id="searchRunDateEnd" name="searchRunDateEnd" class="form-control" aria-label="수행일자 검색 종료일" value="<c:out value='${projectRunSearch.searchRunDateEnd}' />">
                </div>
            </div>
            <div class="form-group">
                <label for="searchConstDateFr">공사시작일</label>
                <div class="project-date-range">
                    <input type="date" id="searchConstDateFr" name="searchConstDateFr" class="form-control" aria-label="공사시작일 검색 시작일" value="<c:out value='${projectRunSearch.searchConstDateFr}' />">
                    <span aria-hidden="true">~</span>
                    <input type="date" id="searchConstDateFrEnd" name="searchConstDateFrEnd" class="form-control" aria-label="공사시작일 검색 종료일" value="<c:out value='${projectRunSearch.searchConstDateFrEnd}' />">
                </div>
            </div>
            <div class="form-group">
                <label for="searchConstDateTo">공사종료일</label>
                <div class="project-date-range">
                    <input type="date" id="searchConstDateTo" name="searchConstDateTo" class="form-control" aria-label="공사종료일 검색 시작일" value="<c:out value='${projectRunSearch.searchConstDateTo}' />">
                    <span aria-hidden="true">~</span>
                    <input type="date" id="searchConstDateToEnd" name="searchConstDateToEnd" class="form-control" aria-label="공사종료일 검색 종료일" value="<c:out value='${projectRunSearch.searchConstDateToEnd}' />">
                </div>
			</div>
			<div class="form-group">
				<label for="searchContractorNm">시공업체</label>
				<input type="text" id="searchContractorNm" name="searchContractorNm" class="form-control" value="<c:out value='${projectRunSearch.searchContractorNm}' />">
			</div>
			<div class="form-group">
				<label for="searchComment">특이사항</label>
				<input type="text" id="searchComment" name="searchComment" class="form-control" value="<c:out value='${projectRunSearch.searchComment}' />">
			</div>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${projectRunSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${projectRunSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
		 -->
            <div class="form-group">
                <label for="projectRunListSort">정렬</label>
                <select id="projectRunListSort" class="form-control">
                    <option value="regDate:desc" ${empty projectRunSearch.sortField or (projectRunSearch.sortField eq 'regDate' and projectRunSearch.sortDirection eq 'desc') ? 'selected' : ''}>등록일자 ▼</option>
                    <option value="regDate:asc" ${projectRunSearch.sortField eq 'regDate' and projectRunSearch.sortDirection ne 'desc' ? 'selected' : ''}>등록일자 ▲</option>
                    <option value="constDateFr:desc" ${projectRunSearch.sortField eq 'constDateFr' and projectRunSearch.sortDirection eq 'desc' ? 'selected' : ''}>공사시작일 ▼</option>
                    <option value="constDateFr:asc" ${projectRunSearch.sortField eq 'constDateFr' and projectRunSearch.sortDirection ne 'desc' ? 'selected' : ''}>공사시작일 ▲</option>
                    <option value="apartNm:desc" ${projectRunSearch.sortField eq 'apartNm' and projectRunSearch.sortDirection eq 'desc' ? 'selected' : ''}>아파트명 ▼</option>
                    <option value="apartNm:asc" ${projectRunSearch.sortField eq 'apartNm' and projectRunSearch.sortDirection ne 'desc' ? 'selected' : ''}>아파트명 ▲</option>
                    <option value="contractorNm:desc" ${projectRunSearch.sortField eq 'contractorNm' and projectRunSearch.sortDirection eq 'desc' ? 'selected' : ''}>시공업체명 ▼</option>
                    <option value="contractorNm:asc" ${projectRunSearch.sortField eq 'contractorNm' and projectRunSearch.sortDirection ne 'desc' ? 'selected' : ''}>시공업체명 ▲</option>
                </select>
            </div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goProjectRunList();">검색</button>
				<a href="<c:url value='/projectRun/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div id="projectRunListResults" data-page="<c:out value='${projectRunSearch.page}' />">
    <p id="projectRunListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <c:if test="${sessionScope.loginUser.roleCd ne 'RUNNER'}">
            	<button type="button" class="btn-write" onclick="goProjectRunWrite();">등록</button>
            </c:if>
        </div>
    </div>
</div>
</body>
</html>
