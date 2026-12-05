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
	<c:if test="${useAgency and param.error == 'requiredAgencyId'}"><script>alert('발주처를 선택하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredContractorId'}"><script>alert('시공업체를 선택하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredApartId'}"><script>alert('아파트를 선택하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredId'}"><script>alert('프로젝트 ID를 입력하세요.');</script></c:if>
	<c:if test="${param.error == 'requiredAddrDetail'}"><script>alert('주소를 입력하세요.');</script></c:if>
</head>
<body>
	<jsp:include page="/WEB-INF/views/${sessionScope.loginUser.contextSubPath}/comm/menu.jsp" />
<main id="mainContent" class="workspace" tabindex="-1">

	<div class="content-header">
		<h2>프로젝트 수정</h2>
	</div>

	<div class="form-card">
		<form id="projectUpdateForm" data-async-submit="submitProjectUpdate" method="post" enctype="multipart/form-data">
			<div class="form-group">
				<label>시공업체</label>
				<input type="text" class="form-control" value="${project.contractorNm}" disabled>
			</div>
			<c:if test="${useAgency}"><div class="form-group">
				<label>발주처</label>
				<input type="text" class="form-control" value="${project.agencyNm}" disabled>
			</div></c:if>
			<div class="form-group">
				<label>아파트</label>
				<input type="text" class="form-control" value="${project.apartNm}" disabled>
			</div>
			<div class="form-group">
				<label for="addrDetail">주소(동-호)</label>
				<input type="text" id="addrDetail" name="addrDetail" required maxlength="50" class="form-control" value="${project.addrDetail}">
			</div>

			<div class="form-group">
				<label>유형</label>
                <c:set var="selectedTypeCds" value=",${project.typeCd},"/>
                <div class="checkbox-group">
                    <c:forEach var="code" items="${globalCodeList}">
                        <c:if test="${code.grp == 'PROJECT_TYPE'}">
                            <c:set var="typeCdToken" value=",${code.cd},"/>
                            <label><input type="checkbox" name="typeCdOption" value="${code.cd}" <c:if test="${fn:contains(selectedTypeCds, typeCdToken)}">checked</c:if>> <c:out value="${code.nm}"/></label>
                        </c:if>
                    </c:forEach>
                </div>
			</div>

            <div class="form-group">
                <label for="proprietorNm">집주인이름</label>
                <input type="text" id="proprietorNm" name="proprietorNm" class="form-control" maxlength="50" value="<c:out value='${project.proprietorNm}' />">
            </div>
            <div class="form-group">
                <label for="proprietorPhone">집주인전화</label>
                <input type="text" id="proprietorPhone" name="proprietorPhone" class="form-control" maxlength="50" value="<c:out value='${project.proprietorPhone}' />">
            </div>
            <div class="form-group">
                <label for="chargerNm">책임자이름</label>
                <input type="text" id="chargerNm" name="chargerNm" class="form-control" maxlength="50" value="<c:out value='${project.chargerNm}' />">
            </div>
            <div class="form-group">
                <label for="chargerPhone">책임자전화</label>
                <input type="text" id="chargerPhone" name="chargerPhone" class="form-control" maxlength="50" value="<c:out value='${project.chargerPhone}' />">
            </div>
			<div class="form-group">
				<label for="constDateFr">공사시작일</label>
				<input type="date" id="constDateFr" name="constDateFr" class="form-control" value="${project.constDateFr}">
			</div>
			<div class="form-group">
				<label for="constDateTo">공사종료일</label>
				<input type="date" id="constDateTo" name="constDateTo" class="form-control" value="${project.constDateTo}">
			</div>
			<div class="form-group">
				<label for="constDays">공사일수</label>
				<input type="number" id="constDays" name="constDays" step="1" min="-2147483648" max="2147483647" class="form-control" value="${project.constDays}">
			</div>
			<div class="form-group">
				<label for="workDays">작업일수</label>
				<input type="number" id="workDays" name="workDays" step="1" min="-2147483648" max="2147483647" class="form-control" value="${project.workDays}">
			</div>

            <jsp:include page="/WEB-INF/views/comm/projectTabs.jsp" />
            <div class="project-agree-section" id="projectAgreePanel" role="tabpanel" aria-labelledby="projectAgreeTab" data-project-panel="agree">
				<div class="form-group">
					<label>작업내역</label>
					<div class="checkbox-group">
						<c:forEach var="code" items="${globalCodeList}">
							<c:if test="${code.grp == 'PROJECT_ACTION'}">
								<label><input type="checkbox" name="actionCdOption" value="${code.cd}" <c:if test="${fn:contains(project.actionCd, code.cd)}">checked</c:if>> ${code.nm}</label>
							</c:if>
						</c:forEach>
					</div>
				</div>
				<div class="form-group">
					<label for="noisyDate">소음일</label>
					<input type="text" id="noisyDate" name="noisyDate" maxlength="500" class="form-control" value="${project.noisyDate}">
				</div>
            </div>

            <div class="project-permit-section" id="projectPermitPanel" role="tabpanel" aria-labelledby="projectPermitTab" data-project-panel="permit" hidden>
                <div class="form-group">
                    <label for="permitDeadline">허가처리기한</label>
                    <input type="date" id="permitDeadline" name="permitDeadline" class="form-control" value="<c:out value='${project.permitDeadline}' />">
                </div>
                <div class="form-group">
                    <label for="permitDate">허가처리일</label>
                    <input type="date" id="permitDate" name="permitDate" class="form-control" value="<c:out value='${project.permitDate}' />">
                </div>
                <div class="form-group project-drawing-attachments" data-permit-attachment>
                    <label for="drawingFiles">도면파일</label>
                    <input type="file" id="drawingFiles" name="drawingFiles" multiple class="form-control" aria-describedby="drawingAttachmentHelp">
                    <p id="drawingAttachmentHelp">파일당 20MB, 일반 첨부와 도면을 합쳐 전체 95MB 이하, 파일명 50자 이내.</p>
                    <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                        <jsp:param name="attachmentMenu" value="project"/>
                        <jsp:param name="attachmentKey" value="${project.id}"/>
                        <jsp:param name="attachmentPurpose" value="DRAWING"/>
                        <jsp:param name="attachmentPurposeField" value="drawingAttachmentPurpose"/>
                        <jsp:param name="attachmentDeleteField" value="deleteDrawingAttachIds"/>
                        <jsp:param name="attachmentListAttribute" value="drawingAttachments"/>
                        <jsp:param name="allowAttachmentDelete" value="true"/>
                    </jsp:include>
                </div>
            </div>

            <div class="project-inspection-section" id="projectInspectionPanel" role="tabpanel" aria-labelledby="projectInspectionTab" data-project-panel="inspection" hidden>
                <c:set var="selectedInspectionTargetCds" value=",${project.inspectionTargetCd},"/>
                <div class="form-group project-inspection-targets">
                    <label>사용검사대상</label>
                    <div class="checkbox-group">
                        <c:forEach var="code" items="${globalCodeList}">
                            <c:if test="${code.grp == 'INSPECTION_TARGET'}">
                                <c:set var="inspectionTargetToken" value=",${code.cd},"/>
                                <label><input type="checkbox" name="inspectionTargetCdOption" value="${code.cd}" <c:if test="${fn:contains(selectedInspectionTargetCds, inspectionTargetToken)}">checked</c:if>> <c:out value="${code.nm}"/></label>
                            </c:if>
                        </c:forEach>
                    </div>
                </div>
                <div class="form-group">
                    <label for="inspectionDeadline">검사처리기한</label>
                    <input type="date" id="inspectionDeadline" name="inspectionDeadline" class="form-control" value="<c:out value='${project.inspectionDeadline}' />">
                </div>
                <div class="form-group">
                    <label for="inspectionDate">검사처리일</label>
                    <input type="date" id="inspectionDate" name="inspectionDate" class="form-control" value="<c:out value='${project.inspectionDate}' />">
                </div>
                <div class="form-group">
                    <label for="firesafetyDate">방화시설설치일</label>
                    <input type="date" id="firesafetyDate" name="firesafetyDate" class="form-control" value="<c:out value='${project.firesafetyDate}' />">
                </div>
            </div>

			<div class="form-group">
				<label for="comment">특이사항</label>
				<textarea id="comment" name="comment" rows="5" class="form-control">${project.comment}</textarea>
			</div>
			<div class="form-group">
				<label for="processCd">진행상태</label>
				<select id="processCd" name="processCd" class="form-control">
					<option value="">-- 선택 --</option>
					<c:forEach var="code" items="${globalCodeList}">
						<c:if test="${code.grp == 'PROJECT_PROCESS'}">
							<option value="${code.cd}" ${code.cd == project.processCd ? 'selected' : ''}>${code.nm}</option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="runnerId">수행자</label>
				<select id="runnerId" name="runnerId" class="form-control" required>
					<option value="">-- 선택 --</option>
					<c:forEach var="user" items="${globalUserList}">
						<c:if test="${user.typeCd eq 'USER'}">
							<option value="<c:out value='${user.id}' />" ${user.id eq project.runnerId ? 'selected' : ''}><c:out value="${user.nm}" /></option>
						</c:if>
					</c:forEach>
				</select>
			</div>
			<div class="form-group">
				<label for="runDate">수행일자</label>
				<input type="date" id="runDate" name="runDate" class="form-control" value="<c:out value='${project.runDate}' />">
			</div>

			<div class="form-group">
				<label for="completionDateRequest">완료요청일</label>
				<input type="date" id="completionDateRequest" name="completionDateRequest" class="form-control" value="${project.completionDateRequest}">
			</div>
			<div class="form-group">
				<label for="completionDateResult">완료결과일</label>
				<input type="date" id="completionDateResult" name="completionDateResult" class="form-control" value="${project.completionDateResult}">
			</div>
            <div class="form-group" style="grid-column:1 / -1;">
                <label for="files">첨부파일</label>
                <c:if test="${not empty uploadError}"><p role="alert" class="upload-error"><c:out value="${uploadError}"/> 입력 내용과 파일을 다시 확인해 주세요.</p></c:if>
                <input type="file" id="files" name="files" multiple class="form-control" aria-describedby="attachmentHelp">
                <p id="attachmentHelp">파일당 20MB, 전체 95MB 이하, 파일명 50자 이내. 삭제 선택은 저장 시 반영됩니다.</p>
                <jsp:include page="/WEB-INF/views/w/comm/attachList.jsp">
                    <jsp:param name="attachmentMenu" value="project"/>
                    <jsp:param name="attachmentPurpose" value="DEFAULT"/>
                    <jsp:param name="attachmentKey" value="${project.id}"/>
                    <jsp:param name="allowAttachmentDelete" value="true"/>
                </jsp:include>
            </div>
			<!--
			<div class="form-group">
				<label>프로젝트 ID</label>
				<input type="text" class="form-control" value="${project.id}" disabled>
			</div>
			 -->
			        <c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
            <div class="form-group">
                <label for="delYn">삭제여부</label>
                <select id="delYn" name="delYn" class="form-control">
                    <option value="N" ${project.delYn != 'Y' ? 'selected' : ''}>N</option>
                    <option value="Y" ${project.delYn == 'Y' ? 'selected' : ''}>Y</option>
                </select>
            </div>
        </c:if>
            <div class="btn-group">
				<button type="button" class="btn btn-primary" onclick="submitProjectUpdate();">저장</button>
				<button type="button" class="btn btn-secondary" onclick="cancelProjectUpdate();">취소</button>
			</div>

			<input type="hidden" name="id" value="${project.id}">
		</form>
	</div>

	<form id="searchParaForm" method="post" style="display:none;">
        <input type="hidden" name="searchPermitList" value="<c:out value='${param.searchPermitList}' />">
        <input type="hidden" name="searchDelYn" value="<c:out value='${param.searchDelYn}' />">
        <input type="hidden" name="recordPerPage" value="<c:out value='${empty param.recordPerPage ? 15 : param.recordPerPage}' />">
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