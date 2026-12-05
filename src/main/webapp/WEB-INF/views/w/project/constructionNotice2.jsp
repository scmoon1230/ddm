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
    <title>공사안내문2</title>
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice.css' />">
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice-variants.css' />">
</head>
<body>
    <div class="notice-toolbar">
        <button type="button" onclick="window.print();">인쇄</button>
        <button type="button" onclick="window.close();">닫기</button>
    </div>
    <main class="notice-page notice-two">
        <h1>공 사 안 내 문</h1>
        <div class="notice-two-paper">
            <div class="notice-two-intro">
                <p>안녕하세요. <c:out value="${project.addrDetail}" default="-" /> 입니다.</p>
                <p>다름이 아니라 아래 내용과 같이 공사가 있어 안내드립니다.<br>
                이번 공사로 주민 여러분께 불편을 드리게 되어 대단히 죄송합니다.<br>
                안전하고 신속한 공사로 주민 여러분의 불편을 최소화 하도록 노력 하겠습니다.</p>
                <p>공사로 인한 소음, 먼지 발생 등 양해 부탁드리며 불편사항은 아래 담당자 연락처로 연락주시면 신속히 처리하도록 하겠습니다.<br>감사합니다.</p>
            </div>
            <div class="notice-two-message"><p>아래와 같이 공사 예정입니다</p><strong>양해 부탁드립니다</strong></div>
            <dl class="variant-fields notice-two-fields">
                <div><dt>공사세대 :</dt><dd><c:out value="${project.addrDetail}" default="-" /></dd></div>
                <div><dt>공사기간 :</dt><dd><c:out value="${noticeDateFromText}" default="-" /> ~ <c:out value="${noticeDateToText}" default="-" /></dd></div>
                <div><dt>공사내용 :</dt><dd><c:out value="${project.actionNm}" default="-" /></dd></div>
                <div><dt>연 락 처 :</dt><dd><c:out value="${project.chargerPhone}" default="-" /></dd></div>
                <div class="notice-noisy-date"><dt>소음발생일 :</dt><dd><c:out value="${fn:replace(project.noisyDate, \"'\", \"\")}" default="-" /></dd></div>
            </dl>
        </div>
    </main>
</body>
</html>
