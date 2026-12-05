<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="loginUser" value="${sessionScope.loginUser}" scope="page" />

<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>아파트</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/apart.js' />"></script>
	<c:if test="${param.error == 'requiredNm'}"><script>alert('아파트명을 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'fieldTooLong'}"><script>alert('아이디, 이름, 연락처, 관리소위치와 주소는 각 50자 이내로 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header">
		<h2>아파트 수정</h2>
	</div>
	<div class="form-card">
		<form method="post" enctype="multipart/form-data" id="apartUpdateForm" data-async-submit="submitApartUpdate">
			<div class="form-group">
				<label for="nm">아파트명</label>
				<input type="text" maxlength="50" id="nm" name="nm" class="form-control" value="${apart.nm}" required>
			</div>
			<div class="form-group">
				<label for="phone">전화</label>
				<input type="text" maxlength="50" id="phone" name="phone" class="form-control" value="${apart.phone}">
			</div>
			<div class="form-group">
				<label for="fax">팩스</label>
				<input type="text" maxlength="50" id="fax" name="fax" class="form-control" value="${apart.fax}">
			</div>
			<div class="form-group">
				<label for="email">이메일</label>
				<input type="text" maxlength="50" id="email" name="email" class="form-control" value="${apart.email}">
			</div>
			<div class="form-group">
				<label for="addr1">주소</label>
				<input type="text" maxlength="50" id="addr1" name="addr1" class="form-control" value="${apart.addr1}">
			</div>
			<div class="form-group">
				<label for="officeLoc">관리소위치</label>
				<input type="text" maxlength="50" id="officeLoc" name="officeLoc" class="form-control" value="<c:out value='${apart.officeLoc}' />">
			</div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control">${apart.comment}</textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="apart"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${apart.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${apart.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${apart.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<!--
			<div class="form-group">
				<label for="id">아이디</label>
				<input type="text" class="form-control" value="${apart.id}" disabled>
			</div>
			<div class="form-group">
				<label for="addr2">주소2</label>
				<input type="text" maxlength="50" id="addr2" name="addr2" class="form-control" value="${apart.addr2}">
			</div>
			<div class="form-group">
				<label for="addr3">주소3</label>
				<input type="text" maxlength="50" id="addr3" name="addr3" class="form-control" value="${apart.addr3}">
			</div>
			<div class="form-group">
				<label for="pointX">경도</label>
				<input type="number" id="pointX" name="pointX" class="form-control" step="any" value="${apart.pointX}">
			</div>
			<div class="form-group">
				<label for="pointY">위도</label>
				<input type="number" id="pointY" name="pointY" class="form-control" step="any" value="${apart.pointY}">
			</div>
			 -->
			        <c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
            <div class="form-group">
                <label for="delYn">삭제여부</label>
                <select id="delYn" name="delYn" class="form-control">
                    <option value="N" ${apart.delYn != 'Y' ? 'selected' : ''}>N</option>
                    <option value="Y" ${apart.delYn == 'Y' ? 'selected' : ''}>Y</option>
                </select>
            </div>
        </c:if>
            <div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitApartUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelApartUpdate();">취소</button>
			</div>

			<input type="hidden" name="id" value="${apart.id}">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField"     value="${param.sortField}">
		<input type="hidden" name="sortDirection" value="${param.sortDirection}">
		<input type="hidden" name="searchId"    value="<c:out value='${param.searchId}' />">
		<input type="hidden" name="searchNm"    value="<c:out value='${param.searchNm}' />">
		<input type="hidden" name="searchAddr1" value="<c:out value='${param.searchAddr1}' />">
		<input type="hidden" name="searchAddr2" value="<c:out value='${param.searchAddr2}' />">
		<input type="hidden" name="searchAddr3" value="<c:out value='${param.searchAddr3}' />">
		<input type="hidden" name="searchPhone" value="<c:out value='${param.searchPhone}' />">
		<input type="hidden" name="searchEmail" value="<c:out value='${param.searchEmail}' />">
		<input type="hidden" name="searchUseYn" value="<c:out value='${param.searchUseYn}' />">
		<input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
	</form>
</main>
</body>
</html>
