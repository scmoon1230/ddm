<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<fmt:setLocale value="ko_KR" />
<fmt:parseDate value="${project.constDateFr}" pattern="yyyy-MM-dd" var="consentDateFrom" />
<fmt:parseDate value="${project.constDateTo}" pattern="yyyy-MM-dd" var="consentDateTo" />
<fmt:formatDate value="${consentDateFrom}" pattern="M월 d일" var="consentDateFromText" />
<fmt:formatDate value="${consentDateTo}" pattern="M월 d일" var="consentDateToText" />
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>비대면동의서${consentCopies}</title>
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice.css' />">
    <link rel="stylesheet" href="<c:url value='/css/w/non-face-consent.css' />">
</head>
<body>
    <div class="notice-toolbar">
        <button type="button" onclick="window.print();">인쇄</button>
        <button type="button" onclick="window.close();">닫기</button>
    </div>
    <main class="consent-sheet consent-copies-${consentCopies}" aria-label="비대면동의서 ${consentCopies}부">
        <c:forEach begin="1" end="${consentCopies}" var="copy">
            <section class="consent-form" aria-label="입주자 동의서 ${copy}부">
                <h1>입주자 동의서 (비대면)</h1>
                <div class="consent-greeting">
                    <p>안녕하세요. <c:out value="${project.addrDetail}" default="-" /> 입니다.</p>
                    <p>인테리어 공사가 있어 양해 말씀드리기 위해 방문하였으나 부재중이신 관계로<br class="consent-line-break">
                    서면으로 인사드립니다. 공사로 인해 불편을 드리게 되어 죄송합니다.<br class="consent-line-break">
                    빠른 시일내에 안전하게 마무리되도록 노력하겠습니다.</p>
                </div>
                <dl class="consent-details">
                    <div><dt>1. 공사세대 :</dt><dd><c:out value="${project.addrDetail}" default="-" /></dd></div>
                    <div><dt>2. 공사기간 :</dt><dd><c:out value="${consentDateFromText}" default="-" /> ~ <c:out value="${consentDateToText}" default="-" /></dd></div>
                    <div><dt>3. 공사내용 :</dt><dd><c:out value="${project.actionNm}" default="-" /></dd></div>
                    <div><dt>4. 소음날짜 :</dt><dd class="consent-noisy-date"><c:out value="${fn:replace(project.noisyDate, \"'\", \"\")}" default="-" /></dd></div>
                    <div><dt>5. 연 락 처 :</dt><dd><c:out value="${project.chargerPhone}" default="-" /></dd></div>
                </dl>
                <div class="consent-signature"><span>호 수 :</span><span></span><span>성 함 :</span><span class="consent-signature-mark">( 서 명 )</span></div>
                <p class="consent-collection">※ 동의서에 서명해 주시면 회수하도록 하겠습니다. 감사합니다.</p>
            </section>
        </c:forEach>
    </main>
</body>
</html>