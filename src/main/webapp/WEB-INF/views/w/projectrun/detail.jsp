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
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header"><h2>프로젝트수행 상세</h2></div>
	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">시공업체</div>
			<div class="detail-value">${projectRun.contractorNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">아파트</div>
			<div class="detail-value">${projectRun.apartNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소(동-호)</div>
			<div class="detail-value">${projectRun.addrDetail}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">아파트주소</div>
			<div class="detail-value">${projectRun.apartAddr}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">공사시작</div>
			<div class="detail-value">${project.constDateFr}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">공사종료</div>
			<div class="detail-value">${project.constDateTo}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">소음일</div>
			<div class="detail-value">${project.noisyDate}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">프로젝트유형</div>
			<div class="detail-value">${projectRun.typeNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">작업내역</div>
			<div class="detail-value">${project.actionNm}</div>
		</div>
		<div class="detail-item detail-item-full">
			<div class="detail-label">프로젝트<br/>특이사항</div>
			<div class="detail-value detail-comment">${project.comment}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">프로젝트<br/>첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/w/comm/attachListPrjt.jsp">
                    <jsp:param name="attachmentMenu" value="project"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${project.id}"/>
                </jsp:include>
            </div>
        </div>
		<div class="detail-item">
			<div class="detail-label">수행상태</div>
			<div class="detail-value">${projectRun.runNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">수행자</div>
			<div class="detail-value">${projectRun.userNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">수행일자</div>
			<div class="detail-value">${projectRun.runDate}</div>
		</div>
		<div class="detail-item detail-item-full">
			<div class="detail-label">수행특이사항</div>
			<div class="detail-value detail-comment">${projectRun.comment}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">수행첨부파일</div>
            <div class="detail-value">
				<jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
				    <jsp:param name="attachmentMenu" value="projectRun"/>
				    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
				    <jsp:param name="attachmentKey" value="${projectRun.projectId}"/>
				    <jsp:param name="attachmentSubKey" value="${projectRun.runSeq}"/>
				</jsp:include>
			</div>
        </div>
	<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${projectRun.delYn}</div>
		</div>
	</c:if>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${projectRun.regUserNm} / ${projectRun.regDate}</div>
		</div>
	<c:if test="${not empty projectRun.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${projectRun.updUserNm} / ${projectRun.updDate}</div>
		</div>
	</c:if>
	<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
	</c:if>
		<div class="btn-group detail-btn-group">
		    <div class="btn-group-left">
                <c:forEach begin="1" end="2" var="consentType">
                    <c:url var="consentUrl" value="/project/nonFaceConsent${consentType}">
                        <c:param name="id" value="${projectRun.projectId}" />
                    </c:url>
                    <button type="button" class="btn btn-primary" data-notice-url="<c:out value='${consentUrl}' />" onclick="openProjectRunDocument(this);">비대면동의서${consentType}</button>
                </c:forEach>
                <c:forEach begin="0" end="3" var="noticeType">
                    <c:url var="noticeVariantUrl" value="/project/constructionNotice${noticeType}">
                        <c:param name="id" value="${projectRun.projectId}" />
                    </c:url>
                    <button type="button" class="btn btn-primary" data-notice-url="<c:out value='${noticeVariantUrl}' />" onclick="openProjectRunDocument(this);">공사안내문${noticeType}</button>
                </c:forEach>
            </div>
		    <div class="btn-group-right">

				<c:if test="${sessionScope.loginUser.id == projectRun.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
					<button type="button" class="btn btn-danger" onclick="deleteProjectRun();">삭제</button>
				</c:if>
				<c:if test="${sessionScope.loginUser.id == projectRun.userId || sessionScope.loginUser.id == projectRun.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
					<button type="button" class="btn btn-secondary" onclick="goProjectRunUpdate();">수정</button>
				</c:if>
				<button type="button" class="btn btn-primary" onclick="goProjectRunList();">목록</button>
		    </div>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="projectId" value="${projectRun.projectId}">
		<input type="hidden" name="runSeq" value="${projectRun.runSeq}">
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
