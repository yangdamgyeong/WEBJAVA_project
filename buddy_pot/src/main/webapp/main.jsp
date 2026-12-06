<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>BUDDY POT - 공연 교통 동행 모집</title>
<jsp:include page="/include/head.jsp"/>
<script src="${ctx}/resources/js/carousel.js"></script>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">

		<%-- ===== 인사말 : 로그인 전 / 후 ===== --%>
		<c:choose>
			<c:when test="${empty loginUser}">
				<bp:circleTitle text="어서오세요" sub="당신의 BUDDY를 찾으세요 🐇"/>
			</c:when>
			<c:otherwise>
				<bp:circleTitle text="환영합니다" pre="${loginUser.avatar} ${loginUser.nickname} BUDDY님"/>
			</c:otherwise>
		</c:choose>
		<p class="luck">행운을 빕니다 ✷</p>

		<%-- ===== 바탕화면 아이콘 (드래그로 옮길 수 있음) ===== --%>
		<div class="icons">
			<a class="folder" href="${ctx}/board/list.do">
				<svg viewBox="0 0 64 56" width="58" height="50"><path d="M2 10h22l6 6h32v38H2z" fill="#cddafd" stroke="#26305a" stroke-width="3"/><circle cx="30" cy="34" r="9" fill="#fff" stroke="#26305a" stroke-width="3"/><path d="M37 41l8 8" stroke="#26305a" stroke-width="4"/></svg>
				<span class="name">BUDDY 찾기</span>
			</a>
			<a class="folder" href="${ctx}/board/list.do?openOnly=Y">
				<span class="new">NEW</span>
				<svg viewBox="0 0 64 56" width="58" height="50"><path d="M2 10h22l6 6h32v38H2z" fill="#c8efe4" stroke="#26305a" stroke-width="3"/><path d="M22 34l7 7 14-14" fill="none" stroke="#14897e" stroke-width="5"/></svg>
				<span class="name">모집중인 POT</span>
			</a>
			<a class="folder" href="${ctx}/board/writeForm.do">
				<svg viewBox="0 0 64 56" width="58" height="50"><rect x="6" y="6" width="52" height="46" fill="#fff" stroke="#26305a" stroke-width="3"/><path d="M32 16v26M19 29h26" stroke="#14897e" stroke-width="6"/></svg>
				<span class="name">POT 만들기</span>
			</a>
			<a class="folder" href="${ctx}/event/list.do">
				<svg viewBox="0 0 64 56" width="58" height="50"><path d="M4 12h56v10a6 6 0 0 0 0 12v10H4V34a6 6 0 0 0 0-12z" fill="#cddafd" stroke="#26305a" stroke-width="3"/><path d="M24 12v32" stroke="#26305a" stroke-width="2" stroke-dasharray="4 3"/><path d="M38 23l2 4 4 .5-3 3 1 4-4-2-4 2 1-4-3-3 4-.5z" fill="#14897e"/></svg>
				<span class="name">POT 검색</span>
			</a>
			<c:choose>
				<c:when test="${empty loginUser}">
					<a class="folder" href="${ctx}/member/loginForm.do">
						<svg viewBox="0 0 64 56" width="58" height="50"><rect x="14" y="24" width="36" height="28" fill="#c8efe4" stroke="#26305a" stroke-width="3"/><path d="M22 24v-8a10 10 0 0 1 20 0v8" fill="none" stroke="#26305a" stroke-width="3"/><rect x="29" y="33" width="6" height="10" fill="#26305a"/></svg>
						<span class="name">로그인</span>
					</a>
					<a class="folder" href="${ctx}/member/joinForm.do">
						<svg viewBox="0 0 64 56" width="58" height="50"><circle cx="28" cy="18" r="10" fill="#cddafd" stroke="#26305a" stroke-width="3"/><path d="M8 52c2-12 10-18 20-18s18 6 20 18z" fill="#cddafd" stroke="#26305a" stroke-width="3"/><path d="M50 16v16M42 24h16" stroke="#14897e" stroke-width="5"/></svg>
						<span class="name">회원가입</span>
					</a>
				</c:when>
				<c:otherwise>
					<a class="folder" href="${ctx}/member/myPage.do">
						<svg viewBox="0 0 64 56" width="58" height="50"><circle cx="32" cy="18" r="10" fill="#c8efe4" stroke="#26305a" stroke-width="3"/><path d="M12 52c2-12 10-18 20-18s18 6 20 18z" fill="#c8efe4" stroke="#26305a" stroke-width="3"/></svg>
						<span class="name">마이페이지</span>
					</a>
				</c:otherwise>
			</c:choose>
		</div>

		<%-- ===== 다가오는 공연 (→ 로 옆으로 넘기기) ===== --%>
		<div class="section-head">
			<h3 class="section-title">다가오는 공연</h3>
			<a class="more-link" href="${ctx}/event/list.do">전체 보기 →</a>
		</div>
		<c:choose>
			<c:when test="${empty eventList}">
				<div class="empty">등록된 공연이 없습니다.</div>
			</c:when>
			<c:otherwise>
				<div class="board carousel">
					<button type="button" class="nav prev" aria-label="이전">←</button>
					<div class="track">
						<c:forEach var="ev" items="${eventList}">
							<bp:eventCard ev="${ev}"/>
						</c:forEach>
					</div>
					<button type="button" class="nav next" aria-label="다음">→</button>
				</div>
			</c:otherwise>
		</c:choose>
		<p class="kopis-credit">공연 정보 출처: (재)예술경영지원센터 공연예술통합전산망(www.kopis.or.kr)</p>

		<%-- ===== POT 모집 (→ 로 옆으로 넘기기) ===== --%>
		<div class="section-head">
			<h3 class="section-title">POT 모집</h3>
			<a class="more-link" href="${ctx}/board/list.do?openOnly=Y">전체 보기 →</a>
		</div>
		<c:choose>
			<c:when test="${empty boardList}">
				<div class="empty">아직 모집중인 POT 이 없어요. 첫 POT 을 만들어 보세요!</div>
			</c:when>
			<c:otherwise>
				<div class="board carousel">
					<button type="button" class="nav prev" aria-label="이전">←</button>
					<div class="track">
						<c:forEach var="b" items="${boardList}">
							<bp:potCard board="${b}"/>
						</c:forEach>
					</div>
					<button type="button" class="nav next" aria-label="다음">→</button>
				</div>
			</c:otherwise>
		</c:choose>
	</main>
	<jsp:include page="/include/footer.jsp"/>

	<%-- 바탕화면 아이콘 : 드래그로 옮길 수 있게 (옮긴 경우엔 클릭 무시) --%>
	<script>
		document.querySelectorAll('.folder').forEach(function (icon) {
			let x = 0, y = 0, sx = 0, sy = 0, dragging = false, moved = false;
			icon.addEventListener('mousedown', function (e) {
				e.preventDefault();
				dragging = true; moved = false; sx = e.clientX; sy = e.clientY;
			});
			document.addEventListener('mousemove', function (e) {
				if (!dragging) return;
				const dx = e.clientX - sx, dy = e.clientY - sy;
				if (Math.abs(dx) > 5 || Math.abs(dy) > 5) moved = true;
				icon.style.transform = 'translate(' + (x + dx) + 'px,' + (y + dy) + 'px)';
			});
			document.addEventListener('mouseup', function (e) {
				if (!dragging) return;
				dragging = false;
				x += e.clientX - sx; y += e.clientY - sy;
			});
			icon.addEventListener('dragstart', function (e) { e.preventDefault(); });
			icon.addEventListener('click', function (e) { if (moved) e.preventDefault(); }, true);
		});
	</script>
</body>
</html>
