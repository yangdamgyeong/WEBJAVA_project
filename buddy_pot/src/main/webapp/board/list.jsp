<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>동행 찾기 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="page-title">
			<h2>동행 찾기 <span class="meta">(${search.totalCount}건)</span></h2>
			<a class="btn btn-primary" href="${ctx}/board/writeForm.do">+ 팟 만들기</a>
		</div>

		<%-- 검색 필터 --%>
		<form class="filter" method="get" action="${ctx}/board/list.do">
			<select name="eventNo">
				<option value="0">전체 공연</option>
				<c:forEach var="ev" items="${eventList}">
					<option value="${ev.no}" ${search.eventNo eq ev.no ? 'selected' : ''}><c:out value="${ev.title}"/></option>
				</c:forEach>
			</select>
			<select name="direction">
				<option value="">방향 전체</option>
				<option value="GO"    ${search.direction eq 'GO' ? 'selected' : ''}>갈 때</option>
				<option value="BACK"  ${search.direction eq 'BACK' ? 'selected' : ''}>올 때</option>
				<option value="ROUND" ${search.direction eq 'ROUND' ? 'selected' : ''}>왕복</option>
			</select>
			<select name="transport">
				<option value="">이동수단 전체</option>
				<option value="TAXI" ${search.transport eq 'TAXI' ? 'selected' : ''}>택시</option>
				<option value="CAR"  ${search.transport eq 'CAR' ? 'selected' : ''}>자차</option>
				<option value="ETC"  ${search.transport eq 'ETC' ? 'selected' : ''}>기타</option>
			</select>
			<input type="text" name="keyword" placeholder="제목·공연명·출발지 검색" value="<c:out value='${search.keyword}'/>">
			<label><input type="checkbox" name="openOnly" value="Y" ${search.openOnly ? 'checked' : ''}> 모집중만</label>
			<button class="btn btn-primary">검색</button>
		</form>

		<div class="section-head">
			<h3 class="section-title">${search.openOnly ? '모집중인 POT' : 'POT 목록'}</h3>
		</div>
		<c:choose>
			<c:when test="${empty boardList}">
				<div class="empty">등록된 동행 팟이 없습니다.</div>
			</c:when>
			<c:otherwise>
				<div class="grid">
					<c:forEach var="b" items="${boardList}">
						<bp:potCard board="${b}"/>
					</c:forEach>
				</div>
			</c:otherwise>
		</c:choose>

		<%-- 페이징 (검색 조건 유지) --%>
		<c:if test="${search.totalPage > 1}">
			<div class="paging">
				<c:forEach var="p" begin="${search.startPage}" end="${search.endPage}">
					<c:url var="pageUrl" value="/board/list.do">
						<c:param name="page" value="${p}"/>
						<c:param name="eventNo" value="${search.eventNo}"/>
						<c:param name="direction" value="${search.direction}"/>
						<c:param name="transport" value="${search.transport}"/>
						<c:param name="keyword" value="${search.keyword}"/>
						<c:param name="openOnly" value="${search.openOnly ? 'Y' : ''}"/>
					</c:url>
					<c:if test="${p eq search.startPage and p > 1}">
						<c:url var="prevUrl" value="/board/list.do">
							<c:param name="page" value="${p - 1}"/>
							<c:param name="eventNo" value="${search.eventNo}"/>
							<c:param name="direction" value="${search.direction}"/>
							<c:param name="transport" value="${search.transport}"/>
							<c:param name="keyword" value="${search.keyword}"/>
							<c:param name="openOnly" value="${search.openOnly ? 'Y' : ''}"/>
						</c:url>
						<a href="${prevUrl}">&lt;</a>
					</c:if>
					<c:choose>
						<c:when test="${p eq search.page}"><span class="current">${p}</span></c:when>
						<c:otherwise><a href="${pageUrl}">${p}</a></c:otherwise>
					</c:choose>
					<c:if test="${p eq search.endPage and p < search.totalPage}">
						<c:url var="nextUrl" value="/board/list.do">
							<c:param name="page" value="${p + 1}"/>
							<c:param name="eventNo" value="${search.eventNo}"/>
							<c:param name="direction" value="${search.direction}"/>
							<c:param name="transport" value="${search.transport}"/>
							<c:param name="keyword" value="${search.keyword}"/>
							<c:param name="openOnly" value="${search.openOnly ? 'Y' : ''}"/>
						</c:url>
						<a href="${nextUrl}">&gt;</a>
					</c:if>
				</c:forEach>
			</div>
		</c:if>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
