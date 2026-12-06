<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="ev" required="true" type="com.buddypot.event.vo.EventVO" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 공연 카드 (메인 · 공연 목록 공통) : 포스터가 있으면 위쪽에 표시 --%>
<a class="soft-card" href="${pageContext.request.contextPath}/event/detail.do?no=${ev.no}">
	<div class="ph">
		<c:if test="${not empty ev.poster}"><img src="<c:out value='${ev.poster}'/>" alt="" loading="lazy"></c:if>
	</div>
	<div class="sb">
		<div>
			<span class="pill-tag"><c:out value="${ev.category}"/></span>
			<c:if test="${ev.status ne 'SCHEDULED'}"><span class="pill-tag g">${ev.statusName}</span></c:if>
		</div>
		<div class="d">${ev.eventDate}</div>
		<div class="tt"><c:out value="${ev.title}"/></div>
		<div class="mm">📍 <c:out value="${ev.venue}"/></div>
		<div class="row"><span class="mm">모집중 팟</span><span class="cnt">${ev.potCount}개</span></div>
	</div>
</a>
