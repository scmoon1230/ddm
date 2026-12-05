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
</head>
<body>
	<jsp:include page="/WEB-INF/views/${loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header">
		<h2>아파트 상세</h2>
	</div>
	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">아파트명</div>
			<div class="detail-value">${apart.nm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">전화</div>
			<div class="detail-value">${apart.phone}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">팩스</div>
			<div class="detail-value"><c:out value="${apart.fax}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">이메일</div>
			<div class="detail-value">${apart.email}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소</div>
			<div class="detail-value">${apart.addr1}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">관리소위치</div>
			<div class="detail-value"><c:out value="${apart.officeLoc}" /></div>
		</div>
		<div class="detail-item detail-item-full">
			<div class="detail-label">특이사항</div>
			<div class="detail-content detail-comment">${apart.comment}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="apart"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${apart.id}"/>
                </jsp:include>
            </div>
        </div>
		<!--
		<div class="detail-item">
			<div class="detail-label">아이디</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;">${apart.id}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">아파트 ID</div>
			<div class="detail-value">${apart.id}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소2</div>
			<div class="detail-value">${apart.addr2}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소3</div>
			<div class="detail-value">${apart.addr3}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">경도</div>
			<div class="detail-value">${apart.pointX}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">위도</div>
			<div class="detail-value">${apart.pointY}</div>
		</div>
		 -->
	<c:if test="${loginUser.roleCd eq 'MANAGER' || loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value">${apart.useYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${apart.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${apart.regUserNm} / ${apart.regDate}</div>
		</div>
	<c:if test="${not empty apart.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${apart.updUserNm} / ${apart.updDate}</div>
		</div>
	</c:if>
	</c:if>
	<c:if test="${loginUser.roleCd eq 'ADMIN'}">
	</c:if>
		<div class="btn-group detail-btn-group">
		    <div class="btn-group-left"></div>
		    <div class="btn-group-right">
				<c:if test="${loginUser.loginId == apart.regUserId || loginUser.roleCd eq 'MANAGER' || loginUser.roleCd eq 'ADMIN'}">
					<button type="button" class="btn btn-danger" onclick="deleteApart();">삭제</button>
					<button type="button" class="btn btn-secondary" onclick="goApartUpdate();">수정</button>
				</c:if>
				<button type="button" class="btn btn-primary" onclick="goApartList();">목록</button>
	            <c:url var="projectWriteUrl" value="/project/write">
	                <c:param name="apartId" value="${apart.id}" />
	            </c:url>
	            <a class="btn btn-project-run" href="<c:out value='${projectWriteUrl}' />">프로젝트등록</a>
		    </div>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="id" value="${apart.id}">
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
