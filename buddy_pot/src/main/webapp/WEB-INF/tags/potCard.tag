<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="board" required="true" type="com.buddypot.board.vo.BoardVO" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<%-- 동행 팟 카드 (메인 · 목록 · 공연 상세 공통) --%>
<a class="soft-card" href="${pageContext.request.contextPath}/board/detail.do?no=${board.no}">
	<div class="sb">
		<div class="who">
			<bp:avatar emoji="${board.writerAvatar}" name="${board.writerNick}"/>
			<div style="flex:1; min-width:0">
				<b style="font-size:13.5px"><c:out value="${board.writerNick}"/></b>
				<div class="mm">매너 <span class="manner">${board.writerManner}℃</span></div>
			</div>
		</div>
		<div>
			<span class="pill-tag ${board.status eq 'OPEN' ? (board.direction eq 'ROUND' ? 'y' : '') : 'g'}">${board.statusName} · ${board.directionName}</span>
			<c:if test="${board.genderLimit eq 'SAME'}"><span class="pill-tag g">동성만</span></c:if>
		</div>
		<div class="tt"><c:out value="${board.title}"/></div>
		<div class="ev"><c:out value="${board.eventTitle}"/></div>
		<div class="rt">
			<c:out value="${board.departPlace}"/> → <c:out value="${board.arrivePlace}"/>
			<div class="mm">🕘 ${board.departTime} 출발 · ${board.transportName}</div>
		</div>
		<div class="row">
			<span class="pr">1인 <fmt:formatNumber value="${board.costPerPerson}"/>원</span>
			<span class="st">남은 자리 ${board.remainSeats}/${board.capacity}</span>
		</div>
	</div>
</a>
