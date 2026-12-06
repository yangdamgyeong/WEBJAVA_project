<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title><c:out value="${event.title}"/> - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="card">
			<span class="badge badge-${event.status}">${event.statusName}</span>
			<span class="badge badge-gray"><c:out value="${event.category}"/></span>
			<c:if test="${not empty event.poster}"><img class="ev-poster-lg" src="<c:out value='${event.poster}'/>" alt=""></c:if>
			<h2 style="margin:8px 0 4px"><c:out value="${event.title}"/></h2>
			<c:if test="${not empty event.kopisId}"><span class="badge badge-gray">ᴋᴏᴘɪꜱ 자동 등록</span></c:if>
			<div class="meta">${event.eventDate} · <c:out value="${event.venue}"/></div>

			<div class="actions">
				<c:if test="${event.openForPot}">
					<a class="btn btn-primary" href="${ctx}/board/writeForm.do?eventNo=${event.no}">이 공연으로 팟 만들기</a>
				</c:if>
				<c:if test="${loginUser.admin}">
					<form class="inline" method="post" action="${ctx}/admin/event/status.do"
						  onsubmit="return confirm('공연 상태를 변경할까요?\n취소 시 이 공연의 팟이 모두 취소됩니다.')">
						<input type="hidden" name="no" value="${event.no}">
						<select name="status" class="btn">
							<option value="SCHEDULED" ${event.status eq 'SCHEDULED' ? 'selected' : ''}>예정</option>
							<option value="POSTPONED" ${event.status eq 'POSTPONED' ? 'selected' : ''}>연기</option>
							<option value="CANCELED"  ${event.status eq 'CANCELED' ? 'selected' : ''}>취소</option>
							<option value="ENDED"     ${event.status eq 'ENDED' ? 'selected' : ''}>종료</option>
						</select>
						<button class="btn">상태 변경(관리자)</button>
					</form>
				</c:if>
			</div>
			<c:if test="${not event.openForPot}">
				<div class="notice-box" style="margin:14px 0 0">${event.statusName}된 공연이라 새 팟을 만들 수 없습니다.</div>
			</c:if>
		</div>

		<div class="section-head">
			<h3 class="section-title">갈 때 (공연장으로) · ${goList.size()}</h3>
		</div>
		<c:choose>
			<c:when test="${empty goList}"><div class="empty">등록된 동행 팟이 없습니다.</div></c:when>
			<c:otherwise>
				<div class="grid">
					<c:forEach var="b" items="${goList}"><bp:potCard board="${b}"/></c:forEach>
				</div>
			</c:otherwise>
		</c:choose>

		<div class="section-head">
			<h3 class="section-title">올 때 (공연 끝나고) · ${backList.size()}</h3>
		</div>
		<c:choose>
			<c:when test="${empty backList}"><div class="empty">등록된 동행 팟이 없습니다.</div></c:when>
			<c:otherwise>
				<div class="grid">
					<c:forEach var="b" items="${backList}"><bp:potCard board="${b}"/></c:forEach>
				</div>
			</c:otherwise>
		</c:choose>
		<p class="kopis-credit">공연 정보 출처: (재)예술경영지원센터 공연예술통합전산망(www.kopis.or.kr)</p>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
