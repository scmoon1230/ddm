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
		<h2>프로젝트수행 수정</h2>
	</div>

	<div class="form-card">
		<form id="projectRunUpdateForm" data-async-submit="submitProjectRunUpdate" method="post" enctype="multipart/form-data">
			<div class="form-group">
				<label>시공업체</label>
				<input type="text" class="form-control" value="${projectRun.contractorNm}" disabled>
			</div>
			<div class="form-group">
				<label>아파트</label>
				<input type="text" class="form-control" value="${projectRun.apartNm}" disabled>
			</div>
			<div class="form-group">
				<label>주소(동-호)</label>
				<input type="text" class="form-control" value="${projectRun.addrDetail}" disabled>
			</div>
			<div class="form-group">
				<label for="runCd">수행상태</label>
				<select id="runCd" name="runCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'RUN_STATE'}">
							<option value="${code.cd}" ${code.cd == projectRun.runCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="${sessionScope.loginUser.roleCd eq 'RUNNER' ? 'userIdDisplay' : 'userId'}">수행자</label>
				<c:if test="${sessionScope.loginUser.roleCd eq 'RUNNER'}"><input type="hidden" name="userId" value="<c:out value='${projectRun.userId}' />"></c:if>
                <select id="${sessionScope.loginUser.roleCd eq 'RUNNER' ? 'userIdDisplay' : 'userId'}" name="${sessionScope.loginUser.roleCd eq 'RUNNER' ? 'userIdDisplay' : 'userId'}" class="form-control" required ${sessionScope.loginUser.roleCd eq 'RUNNER' ? 'disabled' : ''}>
                    <c:forEach var="user" items="${globalUserList}">
                    	<c:if test="${user.typeCd eq 'USER'}">
                    	    <option value="<c:out value='${user.id}' />" <c:if test="${user.id eq projectRun.userId}">selected</c:if> ><c:out value="${user.nm}" /></option>
						</c:if>
                    </c:forEach>
                </select>
			</div>

			<div class="form-group">
				<label>수행일자</label>
				<input type="date" id="runDate" name="runDate" class="form-control" value="${projectRun.runDate}">
			</div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control">${projectRun.comment}</textarea>
			</div>
            <div class="form-group">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 파일을 다시 선택해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">여러 파일을 선택할 수 있습니다. 파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 기존 파일의 삭제 체크박스를 선택한 뒤 저장하면 해당 첨부가 삭제됩니다.</p>
				<jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
				    <jsp:param name="attachmentMenu" value="projectRun"/>
				    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
				    <jsp:param name="attachmentKey" value="${projectRun.projectId}"/>
				    <jsp:param name="attachmentSubKey" value="${projectRun.runSeq}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<!--
			<div class="form-group">
				<label>수행순번</label>
				<input type="text" class="form-control" value="${projectRun.runSeq}" disabled>
			</div>
			 -->
			        <c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
            <div class="form-group">
                <label for="delYn">삭제여부</label>
                <select id="delYn" name="delYn" class="form-control">
                    <option value="N" ${projectRun.delYn != 'Y' ? 'selected' : ''}>N</option>
                    <option value="Y" ${projectRun.delYn == 'Y' ? 'selected' : ''}>Y</option>
                </select>
            </div>
        </c:if>
            <div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitProjectRunUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelProjectRunUpdate();">취소</button>
			</div>

			<input type="hidden" name="projectId" value="${projectRun.projectId}">
			<input type="hidden" name="runSeq" value="${projectRun.runSeq}">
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
