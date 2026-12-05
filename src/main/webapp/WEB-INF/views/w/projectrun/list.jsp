<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>프로젝트수행</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/projectrun.js' />"></script>
    <script src="<c:url value='/js/list-excel.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>프로젝트수행 목록</h2>
        <span class="menu-attachment-summary">첨부파일 <fmt:formatNumber value="${menuAttachmentSummary.fileCount}"/>개 / <c:out value="${menuAttachmentSummary.totalMbDisplay}"/> MB</span>
		<c:if test="${sessionScope.loginUser.roleCd ne 'RUNNER'}">
			<div class="content-header-actions">
			    <button type="button" class="btn-excel" data-export-list aria-label="검색 결과 전체 엑셀 다운로드" title="검색 조건에 해당하는 전체 목록을 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button>
			    <button type="button" class="btn-write" onclick="goProjectRunWrite();">등록</button>
			</div>
		</c:if>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${projectRunSearch.searchDelYn}' />" action="<c:url value='/projectRun/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${projectRunSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${projectRunSearch.sortDirection}' />">
			<div class="search-fields">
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
			<!--
			<div class="form-group">
				<label for="searchContractorNm">시공업체</label>
				<input type="text" id="searchContractorNm" name="searchContractorNm" class="form-control" value="<c:out value='${projectRunSearch.searchContractorNm}' />">
			</div>
			 -->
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
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goProjectRunList();">검색</button>
				<a href="<c:url value='/projectRun/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div class="list-results" id="projectRunListResults" data-page="<c:out value='${projectRunSearch.page}' />">
    <p id="projectRunListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="프로젝트수행 목록" tabindex="0">
    	<table class="list-table projectrun-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <c:if test="${sessionScope.loginUser.roleCd ne 'RUNNER'}">
            	<button type="button" class="btn-excel" data-export-list aria-label="검색 결과 전체 엑셀 다운로드" title="검색 조건에 해당하는 전체 목록을 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button>
            	<button type="button" class="btn-write" onclick="goProjectRunWrite();">등록</button>
            </c:if>
        </div>
    </div>

</div>
</main>
</body>
</html>
