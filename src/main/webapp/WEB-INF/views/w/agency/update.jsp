<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>발주처</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/agency.js' />"></script>
	<c:if test="${param.error == 'requiredNm'}"><script>alert('발주처명을 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header">
		<h2>발주처 수정</h2>
	</div>
	<div class="form-card">
		<form method="post" enctype="multipart/form-data" id="agencyUpdateForm" data-async-submit="submitAgencyUpdate">
			<div class="form-group">
				<label for="id">발주처 ID</label>
				<input type="text" class="form-control" value="${agency.id}" disabled>
			</div>
			<div class="form-group">
				<label for="nm">발주처명</label>
				<input type="text" id="nm" name="nm" class="form-control" value="${agency.nm}" required maxlength="50">
			</div>
			<div class="form-group">
				<label for="phone">발주처전화</label>
				<input type="text" id="phone" name="phone" class="form-control" value="${agency.phone}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="fax">발주처팩스</label>
				<input type="text" id="fax" name="fax" class="form-control" maxlength="50" value="<c:out value='${agency.fax}' />">
			</div>
			<div class="form-group">
				<label for="email">발주처이메일</label>
				<input type="text" id="email" name="email" class="form-control" value="${agency.email}" maxlength="50">
			</div>
            <div class="form-group">
                <label for="presidentNm">대표자이름</label>
                <input type="text" id="presidentNm" name="presidentNm" class="form-control" maxlength="50" value="<c:out value='${agency.presidentNm}' />">
            </div>
            <div class="form-group">
                <label for="presidentPhone">대표자전화</label>
                <input type="text" id="presidentPhone" name="presidentPhone" class="form-control" maxlength="50" value="<c:out value='${agency.presidentPhone}' />">
            </div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control">${agency.comment}</textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="agency"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${agency.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${agency.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${agency.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<!--
			<div class="form-group">
				<label for="addr1">주소1</label>
				<input type="text" id="addr1" name="addr1" class="form-control" value="${agency.addr1}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="addr2">주소2</label>
				<input type="text" id="addr2" name="addr2" class="form-control" value="${agency.addr2}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="addr3">주소3</label>
				<input type="text" id="addr3" name="addr3" class="form-control" value="${agency.addr3}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="pointX">경도</label>
				<input type="number" id="pointX" name="pointX" class="form-control" step="any" value="${agency.pointX}">
			</div>
			<div class="form-group">
				<label for="pointY">위도</label>
				<input type="number" id="pointY" name="pointY" class="form-control" step="any" value="${agency.pointY}">
			</div>
			 -->
			        <c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
            <div class="form-group">
                <label for="delYn">삭제여부</label>
                <select id="delYn" name="delYn" class="form-control">
                    <option value="N" ${agency.delYn != 'Y' ? 'selected' : ''}>N</option>
                    <option value="Y" ${agency.delYn == 'Y' ? 'selected' : ''}>Y</option>
                </select>
            </div>
        </c:if>
            <div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitAgencyUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelAgencyUpdate();">취소</button>
			</div>

			<input type="hidden" name="id" value="${agency.id}">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
        <input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
        <input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchId" value="<c:out value='${param.searchId}' />">
		<input type="hidden" name="searchNm" value="<c:out value='${param.searchNm}' />">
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