<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="ko_KR" />
<fmt:parseDate value="${project.constDateFr}" pattern="yyyy-MM-dd" var="noticeDateFrom" />
<fmt:parseDate value="${project.constDateTo}" pattern="yyyy-MM-dd" var="noticeDateTo" />
<fmt:formatDate value="${noticeDateFrom}" pattern="yyyy년 M월 d일" var="noticeDateFromText" />
<fmt:formatDate value="${noticeDateTo}" pattern="yyyy년 M월 d일" var="noticeDateToText" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>공사안내문3</title>
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice.css' />">
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice-variants.css' />">
</head>
<body>
    <div class="notice-toolbar">
        <button type="button" onclick="window.print();">인쇄</button>
        <button type="button" onclick="window.close();">닫기</button>
    </div>
    <main class="notice-page notice-three">
        <header class="notice-three-header"><h1>인테리어 공사 안내문</h1><sup class="notice-three-brand">Apartmentary</sup></header>
        <div class="notice-three-intro">
            <p>안녕하세요. <c:out value="${project.addrDetail}" default="-" /> 인테리어를 진행하는 <c:out value="${project.contractorNm}" default="시공업체" />입니다.</p>
            <p>공사로 인한 불편에도 너그럽게 양해해주셔서 감사합니다.</p>
            <p>저희는 편안하고 오래 머무를 집을 위해 오늘도 꼼꼼히 작업하고 있습니다.</p>
            <p>빠르고 안전하게 마무리하겠습니다.</p>
        </div>
        <dl class="variant-fields notice-three-fields">
            <div><dt>공사 세대</dt><dd><c:out value="${project.addrDetail}" default="-" /></dd></div>
            <div><dt>공사 기간</dt><dd><c:out value="${noticeDateFromText}" default="-" /> ~ <c:out value="${noticeDateToText}" default="-" /></dd></div>
            <div><dt>공사 내용</dt><dd><c:out value="${project.actionNm}" default="-" /></dd></div>
            <div><dt>소음 심한 날</dt><dd class="notice-noisy-date"><c:out value="${fn:replace(project.noisyDate, \"'\", \"\")}" default="-" /></dd></div>
            <div><dt>현장 매니저 연락처</dt><dd><c:out value="${project.chargerPhone}" default="-" /></dd></div>
        </dl>
        <img class="notice-three-artwork" src="<c:url value='/image/project/notice-apartmentary-reference.png' />" alt="참고 안내문의 작업자 일러스트와 아파트멘터리 안내 QR 코드">
    </main>
</body>
</html>
