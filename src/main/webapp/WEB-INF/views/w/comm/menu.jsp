<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>

<a class="skip-link" href="#mainContent">본문 바로가기</a>
<header class="pc-header">
	<a class="brand" href="<c:url value='/projectRun/list' />"><jsp:include page="/WEB-INF/views/comm/systemTitle.jsp" /></a>
	<nav class="pc-nav" aria-label="주 메뉴">
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<a href="<c:url value='/board/list' />">게시판</a>
		</c:if>
		<a href="<c:url value='/projectRun/list' />">프로젝트수행</a>
		<c:if test="${sessionScope.loginUser.roleCd eq 'MANAGER' || sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<a href="<c:url value='/project/list' />">프로젝트</a>
			<a href="<c:url value='/project/permitlist' />">허가프로젝트</a>
			<a href="<c:url value='/apart/list' />">아파트</a>
			<a href="<c:url value='/contractor/list' />">시공업체</a>
			<c:if test="${useAgency}"><a href="<c:url value='/agency/list' />">발주처</a></c:if>
			<a href="<c:url value='/user/list' />">사용자</a>
			<a href="<c:url value='/dashboard/general' />">상황판</a>
		<c:if test="${sessionScope.loginUser.roleCd eq 'ADMIN'}">
			<a href="<c:url value='/code/list' />">코드</a>
            <a href="<c:url value='/prprt/list' />">환경설정</a>
			<a href="<c:url value='/connect/list' />">접속이력</a>
		</c:if>
		</c:if>
	    <jsp:include page="/WEB-INF/views/comm/screenMode.jsp">
	        <jsp:param name="targetScreenMode" value="m" />
	    </jsp:include>
	</nav>
	<div class="pc-account">
		<a class="pc-profile-link" href="<c:url value='/userself/update' />" title="내 정보 수정" aria-label="내 정보 수정">
            <span class="pc-profile-avatar" aria-hidden="true">
                <svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round"><circle cx="12" cy="8" r="3.5"/><path d="M5 20v-2a7 7 0 0 1 14 0v2"/></svg>
            </span>
            <span class="pc-profile-name"><c:out value="${sessionScope.loginUser.nm}" /></span><span class="pc-profile-suffix">님</span>
            <svg class="pc-profile-edit" aria-hidden="true" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.8" stroke-linecap="round" stroke-linejoin="round"><path d="m16 4 4 4M4 20l4-1L20 7a2.8 2.8 0 0 0-4-4L4 15z"/></svg>
        </a>
		<a href="<c:url value='/logout' />">로그아웃</a>
	</div>
</header>
<script>
(function () {
 var section = location.pathname.split('/').slice(0,-1).join('/');
 var permitProjectView = location.pathname.endsWith('/project/permitlist') || ${param.searchPermitList eq 'Y'};
 document.querySelectorAll('.pc-nav a').forEach(function (link) {
  if (section.endsWith('/project') && new URL(link.href).pathname !== section + (permitProjectView ? '/permitlist' : '/list')) return;
  if (new URL(link.href).pathname.split('/').slice(0,-1).join('/') === section) {
   link.classList.add('active'); link.setAttribute('aria-current','page');
  }
 });
})();
</script>