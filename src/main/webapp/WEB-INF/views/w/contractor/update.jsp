<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>시공업체</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/contractor.js' />"></script>
	<c:if test="${param.error == 'requiredNm'}"><script>alert('시공업체명을 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header">
		<h2>시공업체 수정</h2>
	</div>
	<div class="form-card">
		<form method="post" enctype="multipart/form-data" id="contractorUpdateForm" data-async-submit="submitContractorUpdate">
			<div class="form-group">
				<label for="id">시공업체 ID</label>
				<input type="text" class="form-control" value="${contractor.id}" disabled>
			</div>
			<div class="form-group">
				<label for="nm">시공업체명</label>
				<input type="text" id="nm" name="nm" class="form-control" value="${contractor.nm}" required maxlength="50">
			</div>
            <div class="form-group">
                <label for="presidentNm">대표자이름</label>
                <input type="text" id="presidentNm" name="presidentNm" class="form-control" maxlength="50" value="<c:out value='${contractor.presidentNm}' />">
            </div>
            <div class="form-group">
                <label for="presidentPhone">대표자전화</label>
                <input type="text" id="presidentPhone" name="presidentPhone" class="form-control" maxlength="50" value="<c:out value='${contractor.presidentPhone}' />">
            </div>
			<c:if test="${useAgency}"><div class="form-group">
				<label>발주처</label>
				<input type="hidden" name="agencyId" value="<c:out value='${contractor.agencyId}' />">
				<div id="agencyOptions" class="checkbox-group"></div>
				<small id="agencyStatus" role="status"></small>
			</div></c:if>
			<div class="form-group">
				<label for="phone">시공업체전화</label>
				<input type="text" id="phone" name="phone" class="form-control" value="${contractor.phone}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="fax">시공업체팩스</label>
				<input type="text" id="fax" name="fax" class="form-control" maxlength="50" value="<c:out value='${contractor.fax}' />">
			</div>
			<div class="form-group">
				<label for="email">시공업체이메일</label>
				<input type="text" id="email" name="email" class="form-control" value="${contractor.email}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control">${contractor.comment}</textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="contractor"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${contractor.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${contractor.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${contractor.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
			<!--
			<div class="form-group">
				<label for="addr1">주소1</label>
				<input type="text" id="addr1" name="addr1" class="form-control" value="${contractor.addr1}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="addr2">주소2</label>
				<input type="text" id="addr2" name="addr2" class="form-control" value="${contractor.addr2}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="addr3">주소3</label>
				<input type="text" id="addr3" name="addr3" class="form-control" value="${contractor.addr3}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="pointX">경도</label>
				<input type="number" id="pointX" name="pointX" class="form-control" step="any" value="${contractor.pointX}">
			</div>
			<div class="form-group">
				<label for="pointY">위도</label>
				<input type="number" id="pointY" name="pointY" class="form-control" step="any" value="${contractor.pointY}">
			</div>
			 -->
			        <c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
            <div class="form-group">
                <label for="delYn">삭제여부</label>
                <select id="delYn" name="delYn" class="form-control">
                    <option value="N" ${contractor.delYn != 'Y' ? 'selected' : ''}>N</option>
                    <option value="Y" ${contractor.delYn == 'Y' ? 'selected' : ''}>Y</option>
                </select>
            </div>
        </c:if>
            <div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitContractorUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelContractorUpdate();">취소</button>
			</div>

			<input type="hidden" name="id" value="${contractor.id}">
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
		<c:if test="${useAgency}"><input type="hidden" name="searchAgencyId" value="<c:out value='${param.searchAgencyId}' />"></c:if>
		<input type="hidden" name="searchUseYn" value="<c:out value='${param.searchUseYn}' />">
		<input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
	</form>
</main>
</body>
</html>
