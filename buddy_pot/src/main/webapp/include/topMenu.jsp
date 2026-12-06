<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- 현재 화면(JSP 경로)으로 메뉴 활성화 --%>
<c:set var="uri" value="${pageContext.request.requestURI}"/>
<header class="site-header">
	<div class="inner">
		<a class="logo" href="${ctx}/main.do">BUDDY POT</a>
		<nav class="gnb">
			<span class="spark">˚ ⁺‧₊</span>
			<a class="pill ${fn:contains(uri, '/board/list') or fn:contains(uri, '/board/detail') ? 'active' : ''}" href="${ctx}/board/list.do">🐇 동행찾기</a>
			<span class="spark big">✷</span><span class="spark">˚ ⁺‧₊</span>
			<a class="pill ${fn:contains(uri, '/event/') ? 'active' : ''}" href="${ctx}/event/list.do">공연별 팟</a>
			<span class="spark big">✷</span><span class="spark">˚ ⁺‧₊</span>
			<a class="pill ${fn:contains(uri, '/board/writeForm') ? 'active' : ''}" href="${ctx}/board/writeForm.do">팟 만들기</a>
			<span class="spark">˚ ⁺‧₊</span>
		</nav>
		<div class="user-menu">
			<c:if test="${loginUser.admin}">
				<a class="admin-link" href="${ctx}/admin/event/writeForm.do">공연 등록</a>
			</c:if>
			<c:choose>
				<c:when test="${empty loginUser}">
					<a href="${ctx}/member/loginForm.do">로그인</a>
					<a class="btn-gray" href="${ctx}/member/joinForm.do">회원 가입</a>
				</c:when>
				<c:otherwise>
					<a href="${ctx}/member/myPage.do"><span class="inline-avatar"><c:out value="${loginUser.avatar}"/></span> <c:out value="${loginUser.nickname}"/>님</a>
					<a class="btn-gray" href="${ctx}/member/logout.do">로그아웃</a>
				</c:otherwise>
			</c:choose>
		</div>
	</div>
</header>
