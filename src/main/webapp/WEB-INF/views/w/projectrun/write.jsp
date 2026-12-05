<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>프로젝트수행</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/projectrun.js' />"></script>
	<c:if test="${param.error == 'requiredApartId'}"><script>alert('아파트를 선택하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredContractorId'}"><script>alert('시공업체를 선택하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredProjectId'}"><script>alert('프로젝트 ID을 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredRunSeq'}"><script>alert('수행순번을 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredRunDate'}"><script>alert('수행일자를 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredUserId'}"><script>alert('수행자를 선택하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>프로젝트수행 등록</h2>
	</div>

	<div class="form-card">
		<form id="projectRunWriteForm" data-cancel-project-id="<c:out value='${selectedProject.id}' />" data-async-submit="submitProjectRunWrite" method="post" enctype="multipart/form-data">
			<div class="form-group">
				<label for="contractorId">시공업체</label>
				<select id="contractorId" name="contractorId" class="form-control" required onchange="loadApartList();">
					<option value="">-- 선택 --</option>
					<c:forEach var="contractor" items="${projectRunContractorList}">
						<option value="${contractor.id}" ${contractor.id == selectedProject.contractorId ? 'selected' : ''}>${contractor.nm}</option>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="apartId">아파트</label>
				<select id="apartId" name="apartId" class="form-control" required onchange="loadProjectList();">
                    <c:if test="${not empty selectedProject}">
                        <option value="<c:out value='${selectedProject.apartId}' />" selected><c:out value="${selectedProject.apartNm}" /></option>
                    </c:if>
				</select>
			</div>
			<div class="form-group">
				<label for="projectId">주소(동-호)</label>
				<select id="projectId" name="projectId" class="form-control" required>
                    <c:if test="${not empty selectedProject}">
                        <option value="<c:out value='${selectedProject.id}' />" selected><c:out value="${selectedProject.addrDetail}" /></option>
                    </c:if>
				</select>
			</div>
			<div class="form-group">
				<label for="runCd">수행상태</label>
				<select id="runCd" name="runCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'RUN_STATE'}">
							<option value="${code.cd}" ${code.cd eq 'WAITING' ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="userId">수행자</label>
				<select id="userId" name="userId" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="user" items="${globalUserList}">
						<c:if test="${user.typeCd eq 'USER'}">
							<option value="${user.id}">${user.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>

			<div class="form-group">
				<label for="runDate">수행일자</label>
				<input type="date" id="runDate" name="runDate" class="form-control">
			</div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control"></textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="hidden" name="attachmentPurpose" value="DEFAULT"/>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">여러 파일을 선택할 수 있습니다. 파일당 20MB, 전체 95MB 이하, 파일명 50자 이내.</p>
            </div>
			<!--
			<div class="form-group">
				<label for="runSeq">수행순번</label>
				<input type="text" id="runSeq" name="runSeq" class="form-control" required>
			</div>
			 -->
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitProjectRunWrite();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelProjectRunWrite();">취소</button>
			</div>
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchContractorNm" value="<c:out value='${param.searchContractorNm}' />">
		<input type="hidden" name="searchApartNm" value="<c:out value='${param.searchApartNm}' />">
		<input type="hidden" name="searchRunDate" value="<c:out value='${param.searchRunDate}' />">
        <input type="hidden" name="searchRunDateEnd" value="<c:out value='${param.searchRunDateEnd}' />">
        <input type="hidden" name="searchConstDateFr" value="<c:out value='${param.searchConstDateFr}' />">
        <input type="hidden" name="searchConstDateFrEnd" value="<c:out value='${param.searchConstDateFrEnd}' />">
        <input type="hidden" name="searchConstDateTo" value="<c:out value='${param.searchConstDateTo}' />">
        <input type="hidden" name="searchConstDateToEnd" value="<c:out value='${param.searchConstDateToEnd}' />">
		<input type="hidden" name="searchUserId" value="<c:out value='${param.searchUserId}' />">
		<input type="hidden" name="searchRunCd" value="<c:out value='${param.searchRunCd}' />">
		<input type="hidden" name="searchComment" value="<c:out value='${param.searchComment}' />">
	</form>
</main>
</body>
</html>
