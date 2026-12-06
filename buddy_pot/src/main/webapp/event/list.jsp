<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>공연별 팟 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="page-title">
			<h2>공연별 팟</h2>
			<c:if test="${loginUser.admin}">
				<a class="btn btn-primary" href="${ctx}/admin/event/writeForm.do">+ 공연 등록</a>
			</c:if>
		</div>

		<div class="section-head">
	        <h3 class="section-title">다가오는 공연</h3>
        </div>
		<c:choose>
			<c:when test="${empty eventList}">
				<div class="empty">등록된 공연이 없습니다.</div>
			</c:when>
			<c:otherwise>
				<div class="grid">
					<c:forEach var="ev" items="${eventList}">
						<bp:eventCard ev="${ev}"/>
					</c:forEach>
				</div>
			</c:otherwise>
		</c:choose>
		<p class="kopis-credit">공연 정보 출처: (재)예술경영지원센터 공연예술통합전산망(www.kopis.or.kr)</p>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
