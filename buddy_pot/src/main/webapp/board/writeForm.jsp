<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<%-- board 가 있으면 수정, 없으면 새 글 작성 --%>
<c:set var="isModify" value="${not empty board}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>${isModify ? '팟 수정' : '팟 만들기'} - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
<script src="${ctx}/resources/js/board.js"></script>
<jsp:include page="/include/kakaoSdk.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<bp:circleTitle text="${isModify ? '팟수정' : '팟만들기'}" sub="${isModify ? '내용을 고쳐 주세요' : '같이 갈 BUDDY를 모아 보세요 🐇'}" css="small"/>
		<div class="card form-card">

			<c:if test="${empty eventList}">
				<div class="notice-box">등록된 예정 공연이 없습니다. 관리자가 공연을 등록하면 팟을 만들 수 있어요.</div>
			</c:if>

			<form id="boardForm" method="post" action="${ctx}/board/${isModify ? 'modify' : 'write'}.do">
				<c:if test="${isModify}"><input type="hidden" name="no" value="${board.no}"></c:if>

				<fieldset>
					<legend>공연 · 기본 정보</legend>
					<div class="form-row">
						<label>공연 <span class="req">*</span></label>
						<select name="eventNo">
							<option value="">공연을 선택하세요</option>
							<c:forEach var="ev" items="${eventList}">
								<c:if test="${ev.openForPot}">
									<option value="${ev.no}" ${selectedEventNo eq ev.no ? 'selected' : ''}>
										<c:out value="${ev.title}"/> (${ev.eventDate})
									</option>
								</c:if>
							</c:forEach>
						</select>
					</div>
					<div class="form-row">
						<label>제목 <span class="req">*</span></label>
						<input type="text" name="title" maxlength="60" value="<c:out value='${board.title}'/>"
							   placeholder="예) 공연 끝나고 강남역까지 택시 같이 타요">
					</div>
				</fieldset>

				<fieldset>
					<legend>교통 정보</legend>
					<div class="form-2col">
						<div class="form-row">
							<label>이동수단 <span class="req">*</span></label>
							<div class="radio-group">
								<label><input type="radio" name="transport" value="TAXI" ${board.transport eq 'TAXI' or not isModify ? 'checked' : ''}> 택시</label>
								<label><input type="radio" name="transport" value="CAR" ${board.transport eq 'CAR' ? 'checked' : ''}> 자차</label>
								<label><input type="radio" name="transport" value="ETC" ${board.transport eq 'ETC' ? 'checked' : ''}> 기타</label>
							</div>
						</div>
						<div class="form-row">
							<label>방향 <span class="req">*</span></label>
							<div class="radio-group">
								<label><input type="radio" name="direction" value="GO" ${board.direction eq 'GO' ? 'checked' : ''}> 갈 때</label>
								<label><input type="radio" name="direction" value="BACK" ${board.direction eq 'BACK' or not isModify ? 'checked' : ''}> 올 때</label>
								<label><input type="radio" name="direction" value="ROUND" ${board.direction eq 'ROUND' ? 'checked' : ''}> 왕복</label>
							</div>
						</div>
					</div>
					<div class="notice-box" id="carNotice" style="display:none">
						자차 동행은 <b>유류비·통행료 실비 분담만</b> 허용됩니다. 수익 목적 운행은 금지됩니다.<br>
						<label><input type="checkbox" name="carAgree" value="Y" ${isModify and board.transport eq 'CAR' ? 'checked' : ''}> 위 내용에 동의합니다</label>
					</div>
					<div class="form-2col">
						<div class="form-row">
							<label>출발지 <span class="req">*</span></label>
							<input type="text" name="departPlace" maxlength="50" value="<c:out value='${board.departPlace}'/>" placeholder="역·랜드마크 단위">
						</div>
						<div class="form-row">
							<label>도착지 <span class="req">*</span></label>
							<input type="text" name="arrivePlace" maxlength="50" value="<c:out value='${board.arrivePlace}'/>">
						</div>
					</div>
					<c:if test="${not empty initParam.kakaoJsKey}">
						<div class="form-row">
							<button type="button" class="btn btn-sm" id="mapCheckBtn">📍 지도에서 출발지·도착지 확인</button>
							<div id="writeMap" class="route-map" style="display:none; margin-top:10px"></div>
							<div id="writeMapResult" class="meta map-result"></div>
							<div class="hint">역·랜드마크 이름으로 쓰면 지도에서 더 잘 찾아요 (예: 강남역, KSPO DOME)</div>
						</div>
					</c:if>
					<div class="form-2col">
						<div class="form-row">
							<label>출발 일시 <span class="req">*</span></label>
							<input type="datetime-local" name="departTime" value="${fn:replace(board.departTime, ' ', 'T')}">
						</div>
						<div class="form-row">
							<label>성별 조건</label>
							<select name="genderLimit">
								<option value="ANY">누구나</option>
								<option value="SAME" ${board.genderLimit eq 'SAME' ? 'selected' : ''}>동성만</option>
							</select>
						</div>
					</div>
				</fieldset>

				<fieldset>
					<legend>인원 · 비용</legend>
					<div class="form-2col">
						<div class="form-row">
							<label>모집 인원 (본인 제외) <span class="req">*</span></label>
							<input type="number" name="capacity" min="1" max="10" value="${isModify ? board.capacity : 3}">
						</div>
						<div class="form-row">
							<label>예상 총비용 (원)</label>
							<input type="number" name="totalCost" min="0" step="100" value="${isModify ? board.totalCost : ''}"
								   placeholder="택시비·통행료·유류비 합계">
						</div>
					</div>
					<div class="form-row">
						<div class="cost-result" id="costResult"></div>
					</div>
				</fieldset>

				<fieldset>
					<legend>상세 내용</legend>
					<div class="form-row">
						<label>내용</label>
						<textarea name="content" maxlength="1000" placeholder="짐 크기, 출발 기준(앵콜 후 등), 지켜 주셨으면 하는 점"><c:out value="${board.content}"/></textarea>
						<div class="hint">전화번호·계좌번호·선입금 요구는 작성할 수 없습니다.</div>
					</div>
					<div class="form-row">
						<label>정확한 만남 장소 (수락된 참여자에게만 공개)</label>
						<input type="text" name="meetPlace" maxlength="100" value="<c:out value='${board.meetPlace}'/>">
					</div>
					<div class="form-row">
						<label>오픈채팅 링크 (수락된 참여자에게만 공개)</label>
						<input type="url" name="chatLink" maxlength="300" value="<c:out value='${board.chatLink}'/>" placeholder="https://open.kakao.com/...">
					</div>
				</fieldset>

				<div class="actions">
					<a class="btn" href="javascript:history.back()">취소</a>
					<button type="submit" class="btn btn-primary">${isModify ? '수정하기' : '등록하기'}</button>
				</div>
			</form>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
	<script>
		(function () {
			var btn = document.getElementById('mapCheckBtn');
			if (!btn || typeof BuddyMap === 'undefined') return;
			btn.addEventListener('click', function () {
				var f = document.getElementById('boardForm');
				var dep = f.departPlace.value.trim(), arr = f.arrivePlace.value.trim();
				if (!dep || !arr) { alert('출발지와 도착지를 먼저 입력해 주세요.'); return; }
				document.getElementById('writeMap').style.display = 'block';
				BuddyMap.drawRoute('writeMap', dep, arr, 'writeMapResult');
			});
		})();
	</script>
</body>
</html>
