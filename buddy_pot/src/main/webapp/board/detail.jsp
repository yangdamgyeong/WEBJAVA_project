<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fmt" uri="jakarta.tags.fmt" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title><c:out value="${board.title}"/> - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
<jsp:include page="/include/kakaoSdk.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="two-col">

			<%-- ===================== 왼쪽 : 글 내용 ===================== --%>
			<div>
				<div class="card">
					<div class="detail-head">
						<span class="badge badge-${board.status}">${board.statusName}</span>
						<span class="badge badge-gray">${board.directionName}</span>
						<span class="badge badge-gray">${board.transportName}</span>
						<span class="badge badge-gray">${board.genderLimitName}</span>
						<h2><c:out value="${board.title}"/></h2>
						<div class="meta">
							<a href="${ctx}/event/detail.do?no=${board.eventNo}"><c:out value="${board.eventTitle}"/></a>
							· 공연 ${board.eventDate} · 조회 ${board.hit} · 작성 ${board.regDate}
						</div>
					</div>

					<table class="info-table">
						<tr><th>경로</th>
							<td class="route"><c:out value="${board.departPlace}"/><span class="arrow">→</span><c:out value="${board.arrivePlace}"/></td></tr>
						<tr><th>출발 일시</th><td>${board.departTime}</td></tr>
						<tr><th>모집 인원</th>
							<td>${board.capacity}명 (본인 제외) · <span class="seats">남은 자리 ${board.remainSeats}</span></td></tr>
						<tr><th>예상 비용</th>
							<td>총 <fmt:formatNumber value="${board.totalCost}"/>원 → <b>1인당 약 <fmt:formatNumber value="${board.costPerPerson}"/>원</b>
								<span class="meta">(작성자 포함 ${board.capacity + 1}명 기준)</span></td></tr>
						<tr><th>만남 장소 · 채팅</th>
							<td>
								<c:choose>
									<c:when test="${canSeePrivate}">
										<div class="private-box">
											<div>📍 <c:out value="${empty board.meetPlace ? '작성자가 아직 입력하지 않았습니다.' : board.meetPlace}"/></div>
											<c:if test="${not empty board.chatLink}">
												<div>💬 <a href="<c:out value='${board.chatLink}'/>" target="_blank" rel="noopener" style="color:var(--primary)">오픈채팅 입장</a></div>
											</c:if>
										</div>
									</c:when>
									<c:otherwise><span class="meta">🔒 수락된 참여자에게만 공개됩니다.</span></c:otherwise>
								</c:choose>
							</td></tr>
					</table>

					<%-- 출발지 → 도착지 지도 (카카오 지도) --%>
					<div class="map-box">
						<c:choose>
							<c:when test="${not empty initParam.kakaoJsKey}">
								<div id="routeMap" class="route-map"
									 data-depart="<c:out value='${board.departPlace}'/>"
									 data-arrive="<c:out value='${board.arrivePlace}'/>"></div>
								<div id="routeResult" class="meta map-result">지도를 불러오는 중…</div>
							</c:when>
							<c:otherwise>
								<div class="map-empty">지도 준비 중 · keys.properties 에 카카오 JavaScript 키를 넣으면 경로 지도가 보여요</div>
							</c:otherwise>
						</c:choose>
					</div>

					<div class="content-box"><c:out value="${board.content}"/></div>

					<%-- 작성자 / 관리자 메뉴 --%>
					<c:if test="${isWriter or loginUser.admin}">
						<div class="actions">
							<c:if test="${isWriter and (board.status eq 'OPEN' or board.status eq 'CLOSED')}">
								<a class="btn" href="${ctx}/board/modifyForm.do?no=${board.no}">수정</a>
							</c:if>
							<c:if test="${board.status eq 'OPEN'}">
								<form class="inline" method="post" action="${ctx}/board/status.do"
									  onsubmit="return confirm('모집을 조기 마감할까요?')">
									<input type="hidden" name="no" value="${board.no}">
									<input type="hidden" name="status" value="CLOSED">
									<button class="btn">조기 마감</button>
								</form>
							</c:if>
							<c:if test="${board.status eq 'CLOSED' and board.remainSeats > 0}">
								<form class="inline" method="post" action="${ctx}/board/status.do">
									<input type="hidden" name="no" value="${board.no}">
									<input type="hidden" name="status" value="OPEN">
									<button class="btn">재오픈</button>
								</form>
							</c:if>
							<c:if test="${board.status ne 'DONE' and board.status ne 'CANCEL'}">
								<form class="inline" method="post" action="${ctx}/board/delete.do"
									  onsubmit="return confirm('삭제할까요?\n수락된 참여자가 있으면 삭제 대신 취소 처리됩니다.')">
									<input type="hidden" name="no" value="${board.no}">
									<button class="btn btn-danger">삭제</button>
								</form>
							</c:if>
						</div>
					</c:if>
				</div>

				<%-- ===================== 신청자 관리 (작성자) ===================== --%>
				<c:if test="${not empty applyList or isWriter}">
					<div class="card" id="applies">
						<h3 style="margin-top:0">신청자 (${board.acceptedCount}/${board.capacity} 수락)</h3>
						<c:choose>
							<c:when test="${empty applyList}">
								<p class="meta">아직 신청자가 없습니다.</p>
							</c:when>
							<c:otherwise>
								<table class="list-table">
									<tr><th>닉네임</th><th>매너</th><th>메시지</th><th>상태</th><th></th></tr>
									<c:forEach var="a" items="${applyList}">
										<tr>
											<td><span class="inline-avatar"><c:out value="${a.memberAvatar}"/></span> <c:out value="${a.memberNick}"/></td>
											<td class="manner">${a.memberManner}℃</td>
											<td><c:out value="${a.message}"/></td>
											<td><span class="badge badge-${a.status}">${a.statusName}</span></td>
											<td style="white-space:nowrap">
												<c:if test="${isWriter and a.status eq 'WAIT'}">
													<form class="inline" method="post" action="${ctx}/apply/decide.do">
														<input type="hidden" name="no" value="${a.no}">
														<input type="hidden" name="accept" value="Y">
														<button class="btn btn-sm btn-primary">수락</button>
													</form>
													<form class="inline" method="post" action="${ctx}/apply/decide.do"
														  onsubmit="return confirm('거절할까요?')">
														<input type="hidden" name="no" value="${a.no}">
														<input type="hidden" name="accept" value="N">
														<button class="btn btn-sm">거절</button>
													</form>
												</c:if>
											</td>
										</tr>
									</c:forEach>
								</table>
							</c:otherwise>
						</c:choose>
					</div>
				</c:if>

				<%-- ===================== 댓글 ===================== --%>
				<div class="card" id="comments">
					<h3 style="margin-top:0">댓글 ${commentList.size()}</h3>
					<c:if test="${empty commentList}">
						<p class="meta">첫 댓글을 남겨 보세요. 궁금한 점은 신청 전에 물어보면 좋아요.</p>
					</c:if>
					<c:forEach var="cm" items="${commentList}">
						<div class="comment ${cm.removed ? 'removed' : ''}">
							<span class="inline-avatar"><c:out value="${cm.writerAvatar}"/></span> <span class="who"><c:out value="${cm.writerNick}"/></span>
							<c:if test="${cm.writerNo eq board.writerNo}"><span class="badge">작성자</span></c:if>
							<span class="when">${cm.regDate}</span>
							<c:if test="${not cm.removed and (cm.writerNo eq loginUser.no or loginUser.admin)}">
								<form class="inline" method="post" action="${ctx}/comment/delete.do"
									  onsubmit="return confirm('댓글을 삭제할까요?')">
									<input type="hidden" name="no" value="${cm.no}">
									<button class="btn btn-sm" style="padding:1px 7px; margin-left:6px">삭제</button>
								</form>
							</c:if>
							<div class="text">
								<c:choose>
									<c:when test="${cm.removed}">삭제된 댓글입니다.</c:when>
									<c:otherwise><c:out value="${cm.content}"/></c:otherwise>
								</c:choose>
							</div>
						</div>
					</c:forEach>

					<c:choose>
						<c:when test="${not empty loginUser}">
							<form class="comment-form" method="post" action="${ctx}/comment/write.do"
								  onsubmit="if(!this.content.value.trim()){alert('댓글 내용을 입력해 주세요.');return false;}">
								<input type="hidden" name="boardNo" value="${board.no}">
								<textarea name="content" maxlength="500" placeholder="연락처·계좌번호는 쓸 수 없어요"></textarea>
								<button class="btn btn-primary">등록</button>
							</form>
						</c:when>
						<c:otherwise>
							<p class="meta"><a href="${ctx}/member/loginForm.do" style="color:var(--primary)">로그인</a> 후 댓글을 쓸 수 있습니다.</p>
						</c:otherwise>
					</c:choose>
				</div>
			</div>

			<%-- ===================== 오른쪽 : 작성자 · 신청 ===================== --%>
			<aside>
				<div class="card">
					<div class="writer-box">
						<bp:avatar emoji="${board.writerAvatar}" name="${board.writerNick}" size="lg"/>
						<div>
							<b><c:out value="${board.writerNick}"/></b>
							<div class="meta">매너 온도 <span class="manner">${board.writerManner}℃</span></div>
						</div>
					</div>
				</div>

				<div class="card">
					<c:choose>
						<c:when test="${isWriter}">
							<p style="margin:0">내가 만든 팟입니다. 왼쪽에서 신청자를 수락하세요.</p>
						</c:when>
						<c:when test="${not empty myApply}">
							<p style="margin-top:0">내 신청 상태 :
								<span class="badge badge-${myApply.status}">${myApply.statusName}</span></p>
							<form method="post" action="${ctx}/apply/cancel.do"
								  onsubmit="return confirm('신청을 취소할까요?\n출발 3시간 이내 수락 취소는 매너 온도가 내려갑니다.')">
								<input type="hidden" name="no" value="${myApply.no}">
								<button class="btn btn-danger btn-block">신청 취소</button>
							</form>
						</c:when>
						<c:when test="${board.status eq 'OPEN' and not empty loginUser}">
							<form method="post" action="${ctx}/apply/request.do">
								<input type="hidden" name="boardNo" value="${board.no}">
								<div class="form-row">
									<label>신청 메시지 (선택)</label>
									<textarea name="message" maxlength="300" style="min-height:70px"
											  placeholder="예) 앵콜 끝나고 바로 나갈 수 있어요"></textarea>
								</div>
								<button class="btn btn-primary btn-block">동행 신청하기</button>
							</form>
						</c:when>
						<c:when test="${board.status eq 'OPEN'}">
							<a class="btn btn-primary btn-block" style="text-align:center"
							   href="${ctx}/member/loginForm.do">로그인하고 신청하기</a>
						</c:when>
						<c:otherwise>
							<p style="margin:0" class="meta">${board.statusName}된 팟이라 신청할 수 없습니다.</p>
						</c:otherwise>
					</c:choose>
				</div>

				<c:if test="${not empty similarList}">
					<h4 style="margin:22px 0 10px">같은 공연 · 같은 방향 팟</h4>
					<c:forEach var="s" items="${similarList}">
						<div style="margin-bottom:10px"><bp:potCard board="${s}"/></div>
					</c:forEach>
				</c:if>

				<p style="margin-top:18px"><a class="btn btn-block" style="text-align:center" href="${ctx}/board/list.do">목록으로</a></p>
			</aside>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
	<script>
		(function () {
			var el = document.getElementById('routeMap');
			if (el && typeof BuddyMap !== 'undefined') {
				BuddyMap.drawRoute('routeMap', el.dataset.depart, el.dataset.arrive, 'routeResult');
			}
		})();
	</script>
</body>
</html>
