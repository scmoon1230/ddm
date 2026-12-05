<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>환경설정</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/prprt.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>환경설정 등록</h2>
	</div>

	<div class="form-card">
		<form id="prprtWriteForm" data-async-submit="submitPrprtWrite">
			<div class="form-group">
				<label for="prprtKey">설정키</label>
				<input type="text" id="prprtKey" name="prprtKey" maxlength="50" class="form-control" placeholder="설정키를 입력하세요" required>
			</div>
			<div class="form-group">
				<label for="prprtValue">설정값</label>
				<input type="text" id="prprtValue" name="prprtValue" maxlength="50" class="form-control" placeholder="설정값을 입력하세요">
			</div>
			<div class="form-group">
				<label for="defaultValue">기본값</label>
				<input type="text" id="defaultValue" name="defaultValue" maxlength="50" class="form-control">
			</div>
			<div class="form-group">
				<label for="comment">설명</label>
				<textarea id="comment" name="comment" class="form-control" rows="5"><c:out value="${prprt.comment}" /></textarea>
			</div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control"><option value="Y">Y</option><option value="N">N</option></select>
			</div>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitPrprtWrite();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelPrprtWrite();">취소</button>
			</div>
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="<c:out value='${empty param.page ? 1 : param.page}' />">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchDefaultValue" value="<c:out value='${param.searchDefaultValue}' />">
		<input type="hidden" name="searchPrprtKey" value="<c:out value='${param.searchPrprtKey}' />">
		<input type="hidden" name="searchPrprtValue" value="<c:out value='${param.searchPrprtValue}' />">
		<input type="hidden" name="searchComment" value="<c:out value='${param.searchComment}' />">
		<input type="hidden" name="searchUseYn" value="<c:out value='${param.searchUseYn}' />">
		<input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
	</form>
</main>
</body>
</html>