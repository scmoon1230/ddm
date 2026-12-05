<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>사용자</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
	<script type="text/javascript" src="<c:url value='/js/user.js' />"></script>
	<c:if test="${param.error == 'requiredLoginId'}"><script>alert('아이디를 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredNm'}"><script>alert('이름을 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>사용자 수정</h2>
	</div>

	<div class="form-card">
		<form method="post" enctype="multipart/form-data" id="userUpdateForm" data-async-submit="submitUserUpdate">
			<div class="form-group">
				<label>로그인 ID</label>
				<input type="text" class="form-control" value="${user.loginId}" disabled>
			</div>
			<div class="form-group">
				<label for="loginPw">로그인 PW</label>
				<input type="password" id="loginPw" name="loginPw" class="form-control" placeholder="변경 시에만 입력하세요" maxlength="50">
			</div>
			<div class="form-group">
				<label for="nm">이름</label>
				<input type="text" id="nm" name="nm" class="form-control" value="${user.nm}" required maxlength="50">
			</div>
			<div class="form-group">
				<label for="phone">전화</label>
				<input type="text" id="phone" name="phone" class="form-control" value="${user.phone}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="email">이메일</label>
				<input type="text" id="email" name="email" class="form-control" value="${user.email}" maxlength="50">
			</div>
			<div class="form-group">
				<label for="rankCd">직급</label>
				<select id="rankCd" name="rankCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_RANK'}">
							<option value="${code.cd}" ${code.cd == user.rankCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="roleCd">역할</label>
				<select id="roleCd" name="roleCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_ROLE'}">
							<option value="${code.cd}" ${code.cd == user.roleCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="typeCd">유형</label>
				<select id="typeCd" name="typeCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'USER_TYPE'}">
							<option value="${code.cd}" ${code.cd == user.typeCd ? 'selected' : ''}><c:out value="${code.nm}"/></option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control">${user.comment}</textarea>
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="user"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${user.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<div class="form-group">
				<label for="useYn">사용여부</label>
				<select id="useYn" name="useYn" class="form-control">
					<option value="Y" ${user.useYn == 'Y' ? 'selected' : ''}>Y</option>
					<option value="N" ${user.useYn == 'N' ? 'selected' : ''}>N</option>
				</select>
			</div>
		        <c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
            <div class="form-group">
                <label for="delYn">삭제여부</label>
                <select id="delYn" name="delYn" class="form-control">
                    <option value="N" ${user.delYn != 'Y' ? 'selected' : ''}>N</option>
                    <option value="Y" ${user.delYn == 'Y' ? 'selected' : ''}>Y</option>
                </select>
            </div>
        </c:if>
			<div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitUserUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelUserUpdate();">취소</button>
			</div>

			<input type="hidden" name="id" value="${user.id}">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<input type="hidden" name="searchLoginId" value="<c:out value='${param.searchLoginId}' />">
		<input type="hidden" name="searchNm" value="<c:out value='${param.searchNm}' />">
		<input type="hidden" name="searchPhone" value="<c:out value='${param.searchPhone}' />">
		<input type="hidden" name="searchEmail" value="<c:out value='${param.searchEmail}' />">
		<input type="hidden" name="searchRankCd" value="<c:out value='${param.searchRankCd}' />">
		<input type="hidden" name="searchRoleCd" value="<c:out value='${param.searchRoleCd}' />">
		<input type="hidden" name="searchUseYn" value="<c:out value='${param.searchUseYn}' />">
		<input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
	</form>
</main>
</body>
</html>