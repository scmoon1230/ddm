<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ko">
<head>
	<meta charset="UTF-8">
	<meta name="viewport" content="width=device-width, initial-scale=1.0">
	<title>프로젝트</title>
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/common.css' />">
	<link type="text/css" rel="stylesheet" href="<c:url value='/css/${sessionScope.loginUser.contextSubPath}/menu.css' />">
	<jsp:include page="/WEB-INF/views/common.jsp" />
    <script type="text/javascript" src="<c:url value='/js/project-list-common.js' />"></script>
    <script type="text/javascript" src="<c:url value='/js/project.js' />"></script>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">
	<div class="content-header"><h2>프로젝트 상세</h2></div>
	<div class="detail-card">
		<div class="detail-item">
			<div class="detail-label">시공업체</div>
			<div class="detail-value">${project.contractorNm}</div>
		</div>
		<c:if test="${useAgency}"><div class="detail-item">
			<div class="detail-label">발주처</div>
			<div class="detail-value"><c:out value="${project.agencyNm}" /></div>
		</div></c:if>
		<div class="detail-item">
			<div class="detail-label">아파트</div>
			<div class="detail-value">${project.apartNm}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">주소(동-호)</div>
			<div class="detail-value">${project.addrDetail}</div>
		</div>

		<div class="detail-item detail-item-full">
			<div class="detail-label">유형</div>
			<div class="detail-value">${project.typeNm}</div>
		</div>

        <div class="detail-item">
            <div class="detail-label">집주인이름</div>
            <div class="detail-value"><c:out value="${project.proprietorNm}" /></div>
        </div>
        <div class="detail-item">
            <div class="detail-label">집주인전화</div>
            <div class="detail-value"><c:out value="${project.proprietorPhone}" /></div>
        </div>
        <div class="detail-item">
            <div class="detail-label">책임자이름</div>
            <div class="detail-value"><c:out value="${project.chargerNm}" /></div>
        </div>
        <div class="detail-item">
            <div class="detail-label">책임자전화</div>
            <div class="detail-value"><c:out value="${project.chargerPhone}" /></div>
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
			<div class="detail-label">공사일수</div>
			<div class="detail-value"><c:out value="${project.constDays}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">작업일수</div>
			<div class="detail-value"><c:out value="${project.workDays}" /></div>
		</div>


            <jsp:include page="/WEB-INF/views/comm/projectTabs.jsp" />
            <div class="project-agree-section" id="projectAgreePanel" role="tabpanel" aria-labelledby="projectAgreeTab" data-project-panel="agree">
				<div class="detail-item detail-item-full">
					<div class="detail-label">작업내역</div>
					<div class="detail-value">${project.actionNm}</div>
				</div>
				<div class="detail-item detail-item-full">
					<div class="detail-label">소음일</div>
					<div class="detail-value">${project.noisyDate}</div>
				</div>
            </div>



            <div class="project-permit-section" id="projectPermitPanel" role="tabpanel" aria-labelledby="projectPermitTab" data-project-panel="permit" hidden>
                <div class="detail-item">
                    <div class="detail-label">허가처리기한</div>
                    <div class="detail-value"><c:out value="${project.permitDeadline}" /></div>
                </div>
                <div class="detail-item">
                    <div class="detail-label">허가처리일</div>
                    <div class="detail-value"><c:out value="${project.permitDate}" /></div>
                </div>
                <div class="detail-item project-drawing-attachments">
                    <div class="detail-label">도면파일</div>
                    <div class="detail-value">
                        <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                            <jsp:param name="attachmentMenu" value="project"/>
                            <jsp:param name="attachmentKey" value="${project.id}"/>
                            <jsp:param name="attachmentPurpose" value="DRAWING"/>
                            <jsp:param name="attachmentListAttribute" value="drawingAttachments"/>
                        </jsp:include>
                    </div>
                </div>
            </div>



            <div class="project-inspection-section" id="projectInspectionPanel" role="tabpanel" aria-labelledby="projectInspectionTab" data-project-panel="inspection" hidden>
                <div class="detail-item detail-item-full">
                    <div class="detail-label">사용검사대상</div>
                    <div class="detail-value"><c:out value="${project.inspectionTargetNm}" /></div>
                </div>
                <div class="detail-item">
                    <div class="detail-label">검사처리기한</div>
                    <div class="detail-value"><c:out value="${project.inspectionDeadline}" /></div>
                </div>
                <div class="detail-item">
                    <div class="detail-label">검사처리일</div>
                    <div class="detail-value"><c:out value="${project.inspectionDate}" /></div>
                </div>
                <div class="detail-item">
                    <div class="detail-label">방화시설설치일</div>
                    <div class="detail-value"><c:out value="${project.firesafetyDate}" /></div>
                </div>
            </div>


		<div class="detail-item detail-item-full">
			<div class="detail-label">특이사항</div>
			<div class="detail-value detail-comment">${project.comment}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">진행상태</div>
			<div id="projectDetailStatus" class="detail-value" data-process-cd="<c:out value='${project.processCd}' />" data-const-date-fr="<c:out value='${project.constDateFr}' />"><c:out value="${project.processNm}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">수행자</div>
			<div class="detail-value"><c:out value="${project.runnerNm}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">수행일자</div>
			<div class="detail-value"><c:out value="${project.runDate}" /></div>
		</div>
		<div class="detail-item">
			<div class="detail-label">완료요청일</div>
			<div class="detail-value">${project.completionDateRequest}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">완료결과일</div>
			<div class="detail-value">${project.completionDateResult}</div>
		</div>
        <div class="detail-item">
            <div class="detail-label">첨부파일</div>
            <div class="detail-value">
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="project"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${project.id}"/>
                </jsp:include>
            </div>
        </div>
		<!--
		<div class="detail-item">
			<div class="detail-label">프로젝트 ID</div>
			<div class="detail-value">${project.id}</div>
		</div>
		 -->
	<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
		<div class="detail-item">
			<div class="detail-label">삭제여부</div>
			<div class="detail-value">${project.delYn}</div>
		</div>
		<div class="detail-item">
			<div class="detail-label">등록</div>
			<div class="detail-value">${project.regUserNm} / ${project.regDate}</div>
		</div>
	<c:if test="${not empty project.updUserId}">
		<div class="detail-item">
			<div class="detail-label">수정</div>
			<div class="detail-value">${project.updUserNm} / ${project.updDate}</div>
		</div>
	</c:if>
	</c:if>
	<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
	</c:if>
		<div class="btn-group detail-btn-group">
		    <div class="btn-group-left">
                <c:forEach begin="1" end="2" var="consentType">
                    <c:url var="consentUrl" value="/project/nonFaceConsent${consentType}">
                        <c:param name="id" value="${project.id}" />
                    </c:url>
                    <button type="button" class="btn btn-primary" data-notice-url="<c:out value='${consentUrl}' />" onclick="openProjectConstructionNotice(this);">비대면동의서${consentType}</button>
                </c:forEach>
                <c:forEach begin="0" end="3" var="noticeType">
                    <c:url var="noticeVariantUrl" value="/project/constructionNotice${noticeType}">
                        <c:param name="id" value="${project.id}" />
                    </c:url>
                    <button type="button" class="btn btn-primary" data-notice-url="<c:out value='${noticeVariantUrl}' />" onclick="openProjectConstructionNotice(this);">공사안내문${noticeType}</button>
                </c:forEach>
            </div>
		    <div class="btn-group-right">
				<c:if test="${sessionScope.loginUser.loginId == project.regUserId || sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
					<button type="button" class="btn btn-danger" onclick="deleteProject();">삭제</button>
					<button type="button" class="btn btn-secondary" onclick="goProjectUpdate();">수정</button>
				</c:if>
				<button type="button" class="btn btn-primary" onclick="goProjectList();">목록</button>
	            <c:url var="projectRunWriteUrl" value="/projectRun/write">
	                <c:param name="projectId" value="${project.id}" />
	            </c:url>
	            <!--
	            <a class="btn btn-project-run" href="<c:out value='${projectRunWriteUrl}' />">수행등록</a>
	             -->
		    </div>
		</div>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="searchPermitList" value="<c:out value='${param.searchPermitList}' />">
        <input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
		<input type="hidden" name="id" value="${project.id}">
		<input type="hidden" name="page" value="${empty param.page ? 1 : param.page}">
		<input type="hidden" name="sortField" value="<c:out value='${param.sortField}' />">
		<input type="hidden" name="sortDirection" value="<c:out value='${param.sortDirection}' />">
		<c:if test="${useAgency}"><input type="hidden" name="searchAgencyNm" value="<c:out value='${param.searchAgencyNm}' />"></c:if>
		<input type="hidden" name="searchContractorNm" value="<c:out value='${param.searchContractorNm}' />">
		<input type="hidden" name="searchApartNm" value="<c:out value='${param.searchApartNm}' />">
		<input type="hidden" name="searchRunnerId" value="<c:out value='${param.searchRunnerId}' />">
		<input type="hidden" name="searchAddrDetail" value="<c:out value='${param.searchAddrDetail}' />">
		<input type="hidden" name="searchTypeCd" value="<c:out value='${param.searchTypeCd}' />">

        <input type="hidden" name="searchPermitDeadline" value="<c:out value='${param.searchPermitDeadline}' />">
        <input type="hidden" name="searchPermitDeadlineEnd" value="<c:out value='${param.searchPermitDeadlineEnd}' />">
        <input type="hidden" name="searchInspectionDeadline" value="<c:out value='${param.searchInspectionDeadline}' />">
        <input type="hidden" name="searchInspectionDeadlineEnd" value="<c:out value='${param.searchInspectionDeadlineEnd}' />">
		<input type="hidden" name="searchConstDateFr" value="<c:out value='${param.searchConstDateFr}' />">
        <input type="hidden" name="searchConstDateFrEnd" value="<c:out value='${param.searchConstDateFrEnd}' />">
		<input type="hidden" name="searchConstDateTo" value="<c:out value='${param.searchConstDateTo}' />">
        <input type="hidden" name="searchConstDateToEnd" value="<c:out value='${param.searchConstDateToEnd}' />">
		<input type="hidden" name="searchProcessCd" value="<c:out value='${param.searchProcessCd}' />">
	</form>
</main>
</body>
</html>
