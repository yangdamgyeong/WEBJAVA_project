<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>마이페이지 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="page-title">
			<h2>마이페이지</h2>
			<a class="btn" href="${ctx}/member/modifyForm.do">정보 수정</a>
		</div>

		<div class="card">
			<div class="writer-box">
				<bp:avatar emoji="${member.avatar}" name="${member.nickname}" size="lg"/>
				<div>
					<div><b><c:out value="${member.nickname}"/></b>
						<span class="meta">(<c:out value="${member.id}"/> · ${member.genderName})</span>
						<c:if test="${member.admin}"><span class="badge">관리자</span></c:if>
					</div>
					<div class="meta"><c:out value="${empty member.intro ? '소개글이 없습니다.' : member.intro}"/></div>
				</div>
			</div>
			<div class="profile-stats">
				<div><b class="manner">${member.mannerScore}℃</b>매너 온도</div>
				<div><b>${myBoards.size()}</b>작성한 팟</div>
				<div><b>${myApplies.size()}</b>신청 내역</div>
				<div><b><c:out value="${empty member.favArtist ? '-' : member.favArtist}"/></b>좋아하는 아티스트</div>
			</div>
		</div>

		<div class="section-head">
			<h3 class="section-title">내가 만든 팟</h3>
		</div>
		<c:choose>
			<c:when test="${empty myBoards}">
				<div class="empty">아직 만든 팟이 없습니다. <a href="${ctx}/board/writeForm.do" style="color:var(--primary)">팟 만들기</a></div>
			</c:when>
			<c:otherwise>
				<table class="list-table card" style="padding:0">
					<tr><th>상태</th><th>제목</th><th>공연</th><th>출발</th><th>인원</th></tr>
					<c:forEach var="b" items="${myBoards}">
						<tr>
							<td><span class="badge badge-${b.status}">${b.statusName}</span></td>
							<td><a href="${ctx}/board/detail.do?no=${b.no}"><c:out value="${b.title}"/></a></td>
							<td><c:out value="${b.eventTitle}"/></td>
							<td>${b.departTime}</td>
							<td>${b.acceptedCount}/${b.capacity}</td>
						</tr>
					</c:forEach>
				</table>
			</c:otherwise>
		</c:choose>

		<div class="section-head">
			<h3 class="section-title">내 신청 내역</h3>
		</div>
		<c:choose>
			<c:when test="${empty myApplies}">
				<div class="empty">신청한 팟이 없습니다.</div>
			</c:when>
			<c:otherwise>
				<table class="list-table card" style="padding:0">
					<tr><th>신청 상태</th><th>팟</th><th>공연</th><th>출발</th><th></th></tr>
					<c:forEach var="a" items="${myApplies}">
						<tr>
							<td><span class="badge badge-${a.status}">${a.statusName}</span></td>
							<td><a href="${ctx}/board/detail.do?no=${a.boardNo}"><c:out value="${a.boardTitle}"/></a></td>
							<td><c:out value="${a.eventTitle}"/></td>
							<td>${a.departTime}</td>
							<td>
								<c:if test="${a.active and (a.boardStatus eq 'OPEN' or a.boardStatus eq 'CLOSED')}">
									<form class="inline" method="post" action="${ctx}/apply/cancel.do"
										  onsubmit="return confirm('신청을 취소할까요?\n출발 3시간 이내 수락 취소는 매너 온도가 내려갑니다.')">
										<input type="hidden" name="no" value="${a.no}">
										<input type="hidden" name="from" value="my">
										<button class="btn btn-sm btn-danger">취소</button>
									</form>
								</c:if>
							</td>
						</tr>
					</c:forEach>
				</table>
			</c:otherwise>
		</c:choose>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
