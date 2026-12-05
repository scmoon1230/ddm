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
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>사용자 상세</h2>
	</div>

	<div class="detail-card">
		<!--
        <div class="detail-item">
            <div class="detail-label">사용자 아이디</div>
            <div class="detail-value"><c:out value="${user.id}"/></div>
        </div>
		 -->
		<div class="detail-item">
			<div class="detail-label">로그인 ID</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;">${user.loginId}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">이름</div>
			<div class="detail-value">${user.nm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">전화</div>
			<div class="detail-value">${user.phone}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">이메일</div>
			<div class="detail-value">${user.email}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">직급</div>
			<div class="detail-value">${user.rankNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">역할</div>
			<div class="detail-value">${user.roleNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">유형</div>
			<div class="detail-value"><c:out value="${empty user.typeNm ? user.typeCd : user.typeNm}"/></div>
		</div>
		<div class="detail-item detail-item-full">
			<div class="detail-label">특이사항</div>
			<div class="detail-value detail-comment">${user.comment}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="user"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${user.id}"/>
                </jsp:include>
            </div>
        </div>
		<div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value">${user.useYn}</div>
		</div>
	<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${user.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${user.regUserNm} / ${user.regDate}</div>
		</div>
	<c:if test="${not empty user.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${user.updUserNm} / ${user.updDate}</div>
		</div>
	</c:if>
	</c:if>
	<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
	</c:if>
		<div class="btn-group detail-btn-group">
		    <div class="btn-group-left"></div>
		    <div class="btn-group-right">
				<c:if test="${sessionScope.loginUser.loginId == user.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
					<button type="button" class="btn btn-danger" onclick="deleteUser();">삭제</button>
					<button type="button" class="btn btn-secondary" onclick="goUserUpdate();">수정</button>
				</c:if>
				<button type="button" class="btn btn-primary" onclick="goUserList();">목록</button>
		    </div>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="id" value="${user.id}">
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
