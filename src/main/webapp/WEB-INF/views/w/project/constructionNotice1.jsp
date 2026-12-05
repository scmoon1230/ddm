<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="ko_KR" />
<fmt:parseDate value="${project.constDateFr}" pattern="yyyy-MM-dd" var="noticeDateFrom" />
<fmt:parseDate value="${project.constDateTo}" pattern="yyyy-MM-dd" var="noticeDateTo" />
<fmt:formatDate value="${noticeDateFrom}" pattern="M월 d일" var="noticeDateFromText" />
<fmt:formatDate value="${noticeDateTo}" pattern="M월 d일" var="noticeDateToText" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>공사안내문1</title>
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice.css' />">
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice-variants.css' />">
</head>
<body>
    <div class="notice-toolbar">
        <button type="button" onclick="window.print();">인쇄</button>
        <button type="button" onclick="window.close();">닫기</button>
    </div>
    <main class="notice-page notice-one">
        <h1>공 사 안 내 문</h1>
        <div class="notice-one-intro">
            <p><span class="notice-intro-mark">-</span>
            	<span>
            	<c:forEach var="part" items="${noticeAddressParts}">
		            <c:choose>
			            <c:when test="${part.number}">
            				<span class="notice-house-number"><c:out value="${part.text}" /></span>
			            </c:when>
            			<c:otherwise><c:out value="${part.text}" /></c:otherwise>
		            </c:choose>
		        </c:forEach>
	            에서 인테리어 공사가 진행됨을 알려드리며, 입주민 여러분께 불편을 끼쳐 대단히 죄송합니다.
            	</span>
            </p>
            <p><span class="notice-intro-mark">-</span><span>공사기간 중 소음이 발생될 수 있으니 이점 양지하여 주시기 바랍니다.</span></p>
            <p><span class="notice-intro-mark">-</span><span>최대한 신속하고, 안전한 공사가 되도록 최선을 다하겠습니다.</span></p>
        </div>
        <div class="notice-one-box">
            <dl class="variant-fields">
                <div><dt>공사세대 :</dt><dd><c:forEach var="part" items="${noticeAddressParts}"><c:choose><c:when test="${part.number}"><span class="notice-house-number"><c:out value="${part.text}" /></span></c:when><c:otherwise><c:out value="${part.text}" /></c:otherwise></c:choose></c:forEach></dd></div>
                <div><dt>공사기간 :</dt><dd><c:out value="${noticeDateFromText}" default="-" /> ~ <c:out value="${noticeDateToText}" default="-" /></dd></div>
                <div><dt>공사내용 :</dt><dd><c:out value="${project.actionNm}" default="-" /></dd></div>
                <div><dt>공사업체 :</dt><dd><c:out value="${project.contractorNm}" default="-" /></dd></div>
                <div><dt>연 락 처 :</dt><dd><c:out value="${project.chargerPhone}" default="-" /></dd></div>
            </dl>
            <dl class="variant-fields notice-one-noise">
                <div><dt>소음심한날 :</dt><dd><c:out value="${fn:replace(project.noisyDate, \"'\", \"\")}" default="-" /></dd></div>
            </dl>
        </div>
    </main>
</body>
</html>
