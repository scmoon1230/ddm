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
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header">
		<h2>시공업체 상세</h2>
	</div>

	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">시공업체 ID</div>
			<div class="detail-value">${contractor.id}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">시공업체명</div>
			<div class="detail-value">${contractor.nm}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">대표자이름</div>
            <div class="detail-value"><c:out value="${contractor.presidentNm}" /></div>
        </div>
        <div class="detail-item">
            <div class="detail-label">대표자전화</div>
            <div class="detail-value"><c:out value="${contractor.presidentPhone}" /></div>
        </div>
		<c:if test="${useAgency}"><div class="detail-item">
			<div class="detail-label">발주처</div>
			<div class="detail-value"><c:out value="${contractor.agencyNm}" />
				<!-- (<c:out value="${contractor.agencyId}" />) -->
			</div>
		</div></c:if>
		<div class="detail-item">
			<div class="detail-label">시공업체전화</div>
			<div class="detail-value">${contractor.phone}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">시공업체팩스</div>
			<div class="detail-value"><c:out value="${contractor.fax}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">시공업체이메일</div>
			<div class="detail-value">${contractor.email}</div>
		</div>
		<!--
		<div class="detail-item">
			<div class="detail-label">아이디</div>
			<div class="detail-value" style="font-weight: bold; color: #007bff;">${contractor.id}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소1</div>
			<div class="detail-value">${contractor.addr1}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소2</div>
			<div class="detail-value">${contractor.addr2}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소3</div>
			<div class="detail-value">${contractor.addr3}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">경도</div>
			<div class="detail-value">${contractor.pointX}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">위도</div>
			<div class="detail-value">${contractor.pointY}</div>
		</div>
		 -->
		<div class="detail-item detail-item-full">
			<div class="detail-label">특이사항</div>
			<div class="detail-content detail-comment">${contractor.comment}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="contractor"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${contractor.id}"/>
                </jsp:include>
            </div>
        </div>
	<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">사용여부</div>
			<div class="detail-value">${contractor.useYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${contractor.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${contractor.regUserNm} / ${contractor.regDate}</div>
		</div>
	<c:if test="${not empty contractor.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${contractor.updUserNm} / ${contractor.updDate}</div>
		</div>
	</c:if>
	</c:if>
		<div class="btn-group detail-btn-group">
		    <div class="btn-group-left"></div>
		    <div class="btn-group-right">
				<c:if test="${sessionScope.loginUser.loginId == contractor.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
					<button type="button" class="btn btn-danger" onclick="deleteContractor();">삭제</button>
					<button type="button" class="btn btn-secondary" onclick="goContractorUpdate();">수정</button>
				</c:if>
				<button type="button" class="btn btn-primary" onclick="goContractorList();">목록</button>
		    </div>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="id" value="${contractor.id}">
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
