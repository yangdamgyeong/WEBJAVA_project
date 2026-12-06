<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>오류 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="empty">
			<h2>앗, 문제가 생겼어요</h2>
			<p><c:out value="${empty msg ? '요청을 처리할 수 없습니다.' : msg}"/></p>
			<a class="btn" href="${pageContext.request.contextPath}/main.do">메인으로</a>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
