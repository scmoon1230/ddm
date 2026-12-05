<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>프로젝트</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
    <script type="text/javascript" src="<c:url value='/js/project-list-common.js' />"></script>
    <script type="text/javascript" src="<c:url value='/js/project.js' />"></script>
    <script src="<c:url value='/js/list-excel.js' />"></script>
</head>
<body class="pc-list-page">
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace list-workspace" tabindex="-1">
	<div class="content-header">
		<h2>프로젝트 목록</h2>
        <span class="menu-attachment-summary">첨부파일 <fmt:formatNumber value="${menuAttachmentSummary.fileCount}"/>개 / <c:out value="${menuAttachmentSummary.totalMbDisplay}"/> MB</span>
		<div class="content-header-actions">
		    <button type="button" class="btn-excel" data-export-list aria-label="검색 결과 전체 엑셀 다운로드" title="검색 조건에 해당하는 전체 목록을 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button>
		    <button type="button" class="btn-write" onclick="goProjectWrite();">등록</button>
		</div>
	</div>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${projectSearch.searchDelYn}' />" action="<c:url value='/project/list' />" method="post">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${projectSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${projectSearch.sortDirection}' />">
			<div class="search-fields">
			<div class="form-group">
				<label for="searchApartNm">아파트</label>
				<input type="text" id="searchApartNm" name="searchApartNm" class="form-control" value="<c:out value='${projectSearch.searchApartNm}' />">
			</div>
			<div class="form-group">
				<label for="searchRunnerId">수행자</label>
				<select id="searchRunnerId" name="searchRunnerId" class="form-control">
                    <option value="">-- 전체 --</option>
                    <c:forEach var="user" items="${globalUserList}">
                        <c:if test="${user.typeCd eq 'USER'}">
                            <option value="<c:out value='${user.id}' />" ${user.id eq projectSearch.searchRunnerId ? 'selected' : ''}><c:out value="${user.nm}" /></option>
                        </c:if>
                    </c:forEach>
                </select>
			</div>
			
			<div class="form-group">
				<label for="searchContractorNm">시공업체</label>
				<input type="text" id="searchContractorNm" name="searchContractorNm" class="form-control" value="<c:out value='${projectSearch.searchContractorNm}' />">
			</div>
			<c:if test="${useAgency}">
				<div class="form-group">
					<label for="searchAgencyNm">발주처</label>
					<input type="text" id="searchAgencyNm" name="searchAgencyNm" class="form-control" value="<c:out value='${projectSearch.searchAgencyNm}' />">
				</div>
			</c:if>
			<div class="form-group">
				<label id="searchTypeLabel" title="유형을 선택하지 않으면 전체 조회합니다.">유형</label>
                <input type="hidden" id="searchTypeCd" name="searchTypeCd" value="<c:out value='${projectSearch.searchTypeCd}' />">
                <c:set var="selectedTypeCodes" value=",${projectSearch.searchTypeCd}," />
                <div class="checkbox-group project-process-options project-type-options" role="group" aria-labelledby="searchTypeLabel">
                    <c:forEach var="code" items="${globalCodeList}">
                        <c:if test="${code.grp eq 'PROJECT_TYPE'}">
                            <c:set var="typeCodeToken" value=",${code.cd}," />
                            <label>
                                <input type="checkbox" class="project-type-option" value="<c:out value='${code.cd}' />" ${fn:contains(selectedTypeCodes, typeCodeToken) ? 'checked' : ''}>
                                <c:out value="${code.nm}" />
                            </label>
                        </c:if>
                    </c:forEach>
                </div>
			</div>
			<div class="form-group">
				<label id="searchProcessLabel" title="상태를 선택하지 않으면 전체 조회합니다.">진행상태</label>
                <input type="hidden" id="searchProcessCd" name="searchProcessCd" value="<c:out value='${projectSearch.searchProcessCd}' />">
                <c:set var="selectedProcessCodes" value=",${projectSearch.searchProcessCd}," />
                <div class="checkbox-group project-process-options" role="group" aria-labelledby="searchProcessLabel">
                    <c:forEach var="code" items="${globalCodeList}">
                        <c:if test="${code.grp eq 'PROJECT_PROCESS'}">
                            <c:set var="processCodeToken" value=",${code.cd}," />
                            <label>
                                <input type="checkbox" class="project-process-option" value="<c:out value='${code.cd}' />" ${fn:contains(selectedProcessCodes, processCodeToken) ? 'checked' : ''}>
                                <c:out value="${code.nm}" />
                            </label>
                        </c:if>
                    </c:forEach>
                </div>
			</div>
			
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchConstDateFr">공사시작일</label>
                <div class="project-date-range">
                    <input type="date" id="searchConstDateFr" name="searchConstDateFr" class="form-control" aria-label="공사시작일 검색 시작일" value="<c:out value='${projectSearch.searchConstDateFr}' />">
                    <span aria-hidden="true">~</span>
                    <input type="date" id="searchConstDateFrEnd" name="searchConstDateFrEnd" class="form-control" aria-label="공사시작일 검색 종료일" value="<c:out value='${projectSearch.searchConstDateFrEnd}' />">
                </div>
			</div>
			<div class="form-group">
				<label for="searchConstDateTo">공사종료일</label>
                <div class="project-date-range">
                    <input type="date" id="searchConstDateTo" name="searchConstDateTo" class="form-control" aria-label="공사종료일 검색 시작일" value="<c:out value='${projectSearch.searchConstDateTo}' />">
                    <span aria-hidden="true">~</span>
                    <input type="date" id="searchConstDateToEnd" name="searchConstDateToEnd" class="form-control" aria-label="공사종료일 검색 종료일" value="<c:out value='${projectSearch.searchConstDateToEnd}' />">
                </div>
			</div>
		</c:if>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<div class="form-group">
				<label for="searchDelYn">삭제여부</label>
				<select id="searchDelYn" name="searchDelYn" class="form-control">
					<option value="">-- 전체 --</option>
					<option value="Y" ${projectSearch.searchDelYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${projectSearch.searchDelYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		</c:if>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goProjectList();">검색</button>
				<a href="<c:url value='/project/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div class="list-results" id="projectListResults" data-page="<c:out value='${projectSearch.page}' />">
    <p id="projectListStatus" role="status" aria-live="polite"></p>
    <div class="content-list list-table-wrap" role="region" aria-label="프로젝트 목록" tabindex="0">
    	<table class="list-table project-list-table">
    		<thead></thead>
    		<tbody></tbody>
    	</table>
    </div>

    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-excel" data-export-list aria-label="검색 결과 전체 엑셀 다운로드" title="검색 조건에 해당하는 전체 목록을 XLS 파일로 다운로드"><svg class="excel-icon" viewBox="0 0 24 24" aria-hidden="true" focusable="false"><path d="M9 3h11v18H9z" fill="currentColor" opacity=".18"/><path d="M14 7h4m-4 4h4m-4 4h4m-4 4h4" fill="none" stroke="currentColor" stroke-width="1.4"/><path d="M2 5 13 3v18L2 19z" fill="currentColor"/><path d="m5 8 5 8m0-8-5 8" fill="none" stroke="#fff" stroke-width="1.8" stroke-linecap="round"/></svg></button>
            <button type="button" class="btn-write" onclick="goProjectWrite();">등록</button>
        </div>
    </div>

</div>
</main>
</body>
</html>
