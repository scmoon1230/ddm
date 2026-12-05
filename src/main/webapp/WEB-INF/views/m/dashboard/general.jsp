<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>상황판</title>
    <link rel="stylesheet" href="<c:url value='/css/m/common.css' />">
    <link rel="stylesheet" href="<c:url value='/css/m/menu.css' />">
    <link rel="stylesheet" href="<c:url value='/css/dashboard.css' />">
    <jsp:include page="/WEB-INF/views/common.jsp" />
    <script defer src="<c:url value='/js/dashboard.js' />"></script>
</head>
<body class="dashboard-page dashboard-m">
    <jsp:include page="/WEB-INF/views/m/comm/menu.jsp">
        <jsp:param name="pageTitle" value="상황판"/>
    </jsp:include>
    <jsp:include page="/WEB-INF/views/comm/dashboardGeneral.jsp"/>
</body>
</html>