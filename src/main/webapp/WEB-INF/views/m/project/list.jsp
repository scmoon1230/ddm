<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>프로젝트</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/pagination.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
    <script type="text/javascript" src="<c:url value='/js/project-list-common.js' />"></script>
    <script type="text/javascript" src="<c:url value='/js/project.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="프로젝트 목록" />
	</jsp:include>

	<details class="search-panel">
		<summary class="search-toggle">검색 조건</summary>
		<div class="form-card search-panel-body">
		<form id="searchParaForm" data-search-del-yn="<c:out value='${projectSearch.searchDelYn}' />" action="<c:url value='/project/list' />" method="post">
        <input type="hidden" name="searchDelYn" value="<c:out value='${projectSearch.searchDelYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${listRecordPerPage}' />">
            <input type="hidden" name="sortField" value="<c:out value='${projectSearch.sortField}' />">
            <input type="hidden" name="sortDirection" value="<c:out value='${projectSearch.sortDirection}' />">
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
			
		<!--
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
		 -->
            <div class="form-group">
                <label for="projectListSort">정렬</label>
                <select id="projectListSort" class="form-control">
                    <option value="regDate:desc" ${empty projectSearch.sortField or (projectSearch.sortField eq 'regDate' and projectSearch.sortDirection eq 'desc') ? 'selected' : ''}>등록일자 ▼</option>
                    <option value="regDate:asc" ${projectSearch.sortField eq 'regDate' and projectSearch.sortDirection ne 'desc' ? 'selected' : ''}>등록일자 ▲</option>
                    <option value="constDateFr:desc" ${projectSearch.sortField eq 'constDateFr' and projectSearch.sortDirection eq 'desc' ? 'selected' : ''}>공사시작일 ▼</option>
                    <option value="constDateFr:asc" ${projectSearch.sortField eq 'constDateFr' and projectSearch.sortDirection ne 'desc' ? 'selected' : ''}>공사시작일 ▲</option>
                    <option value="apartNm:desc" ${projectSearch.sortField eq 'apartNm' and projectSearch.sortDirection eq 'desc' ? 'selected' : ''}>아파트명 ▼</option>
                    <option value="apartNm:asc" ${projectSearch.sortField eq 'apartNm' and projectSearch.sortDirection ne 'desc' ? 'selected' : ''}>아파트명 ▲</option>
                    <option value="contractorNm:desc" ${projectSearch.sortField eq 'contractorNm' and projectSearch.sortDirection eq 'desc' ? 'selected' : ''}>시공업체명 ▼</option>
                    <option value="contractorNm:asc" ${projectSearch.sortField eq 'contractorNm' and projectSearch.sortDirection ne 'desc' ? 'selected' : ''}>시공업체명 ▲</option>
                    <c:if test="${useAgency}">
                        <option value="agencyNm:desc" ${projectSearch.sortField eq 'agencyNm' and projectSearch.sortDirection eq 'desc' ? 'selected' : ''}>발주처명 ▼</option>
                        <option value="agencyNm:asc" ${projectSearch.sortField eq 'agencyNm' and projectSearch.sortDirection ne 'desc' ? 'selected' : ''}>발주처명 ▲</option>
                    </c:if>
                </select>
            </div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="goProjectList();">검색</button>
				<a href="<c:url value='/project/list' />" class="btn btn-secondary">초기화</a>
			</div>
		</form>
		</div>
	</details>

	<div id="projectListResults" data-page="<c:out value='${projectSearch.page}' />">
    <p id="projectListStatus" role="status" aria-live="polite"></p>
    <div class="content-list"></div>
    <div class="pagination-footer">
        <span class="pagination-total"></span>
        <div class="pagination"></div>
        <div class="pagination-actions">
            <button type="button" class="btn-write" onclick="goProjectWrite();">등록</button>
        </div>
    </div>
</div>
</body>
</html>
