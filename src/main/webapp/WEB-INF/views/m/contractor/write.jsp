<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no">
	<title>시공업체</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/contractor.js' />"></script>
	<c:if test="${param.error == 'duplicateId'}"><script>alert('이미 사용 중인 아이디입니다.');</script></c:if>
	<c:if test="${param.error == 'requiredId'}"><script>alert('아이디를 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredNm'}"><script>alert('시공업체명을 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp">
		<jsp:param name="pageTitle" value="시공업체 등록" />
	</jsp:include>



	<div class="form-card">
		<form method="post" enctype="multipart/form-data" id="contractorWriteForm" data-async-submit="submitContractorWrite">
			<div class="form-group">
				<label for="id">시공업체 ID</label>
				<div class="id-check-row">
					<input type="text" id="id" name="id" pattern="[a-z0-9]+" title="ID는 영문 소문자와 숫자만 입력하세요." autocapitalize="none" spellcheck="false" value="${nextContractorId}" class="form-control" required oninput="resetIdCheck();" onblur="checkIdUnique();" maxlength="50">
					<button type="button" class="btn btn-secondary" onclick="checkIdUnique();">중복 확인</button>
				</div>
				<small id="idCheckMessage" aria-live="polite"></small>
			</div>
			<div class="form-group">
				<label for="nm">시공업체명</label>
				<input type="text" id="nm" name="nm" class="form-control" required maxlength="50">
			</div>
            <div class="form-group">
                <label for="presidentNm">대표자이름</label>
                <input type="text" id="presidentNm" name="presidentNm" class="form-control" maxlength="50">
            </div>
            <div class="form-group">
                <label for="presidentPhone">대표자전화</label>
                <input type="text" id="presidentPhone" name="presidentPhone" class="form-control" maxlength="50">
            </div>
			<c:if test="${useAgency}"><div class="form-group">
				<label>발주처</label>
				<input type="hidden" name="agencyId" value="">
				<div id="agencyOptions" class="checkbox-group"></div>
				<small id="agencyStatus" role="status"></small>
			</div></c:if>
			<div class="form-group">
				<label for="phone">시공업체전화</label>
				<input type="text" id="phone" name="phone" class="form-control" maxlength="50">
			</div>
			<div class="form-group">
				<label for="fax">시공업체팩스</label>
				<input type="text" id="fax" name="fax" class="form-control" maxlength="50">
			</div>
			<div class="form-group">
				<label for="email">시공업체이메일</label>
				<input type="text" id="email" name="email" class="form-control" maxlength="50">
			</div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control"></textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/m/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="contractor"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${contractor.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<div class="form-group" style="display: none;">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y">Y</option>
					<option value="N">N</option>
				</select>
			</div>
			<!--
			<div class="form-group">
				<label for="addr1">주소1</label>
				<input type="text" id="addr1" name="addr1" class="form-control" maxlength="50">
			</div>
			<div class="form-group">
				<label for="addr2">주소2</label>
				<input type="text" id="addr2" name="addr2" class="form-control" maxlength="50">
			</div>
			<div class="form-group">
				<label for="addr3">주소3</label>
				<input type="text" id="addr3" name="addr3" class="form-control" maxlength="50">
			</div>
			<div class="form-group">
				<label for="pointX">경도</label>
				<input type="number" id="pointX" name="pointX" class="form-control" step="any">
			</div>
			<div class="form-group">
				<label for="pointY">위도</label>
				<input type="number" id="pointY" name="pointY" class="form-control" step="any">
			</div>
			 -->
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitContractorWrite();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelContractorWrite();">취소</button>
			</div>
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 5 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
        <input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
        <input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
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
</body>
</html>
