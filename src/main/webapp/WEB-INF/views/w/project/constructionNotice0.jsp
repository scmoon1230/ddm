<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>공사안내문0</title>
    <link rel="stylesheet" href="<c:url value='/css/w/construction-notice.css' />">
</head>
<body>
    <div class="notice-toolbar">
        <button type="button" onclick="window.print();">인쇄</button>
        <button type="button" onclick="window.close();">닫기</button>
    </div>
    <main class="notice-sheet" aria-label="공사안내문0 2부">
        <c:forEach begin="1" end="2" var="copy">
            <section class="construction-notice" aria-label="공사안내문0 ${copy}부">
                <h1>공 사 안 내 문</h1>
                <div class="notice-greeting">
                    <p>안녕하세요. <c:out value="${project.addrDetail}" default="-" /> 입니다.</p>
                    <p>인테리어 공사가 있어 양해 말씀드리기 위해 방문하였으나 부재중이신 관계로<br class="notice-line-break">
                    서면으로 인사드립니다. 공사로 인해 불편을 드리게 되어 죄송합니다.<br class="notice-line-break">
                    빠른 시일내에 안전하게 마무리 하도록 하겠습니다.</p>
                </div>
                <ol class="notice-details">
                    <li><span class="notice-label">공사세대 :</span> <span><c:out value="${project.addrDetail}" default="-" /></span></li>
                    <li><span class="notice-label">공사기간 :</span> <span><c:out value="${project.constDateFr}" default="-" /> ~ <c:out value="${project.constDateTo}" default="-" /></span></li>
                    <li><span class="notice-label">공사내용 :</span> <span><c:out value="${project.actionNm}" default="-" /></span></li>
                    <li><span class="notice-label">소음날짜 :</span> <span class="notice-noisy-date"><c:out value="${fn:replace(project.noisyDate, \"'\", \"\")}" default="-" /></span></li>
                    <li><span class="notice-label">연 락 처 :</span> <span><c:out value="${project.chargerPhone}" default="-" /></span></li>
                </ol>
            </section>
        </c:forEach>
    </main>
</body>
</html>