<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>공연 등록 - 동행팟 관리자</title>
<jsp:include page="/include/head.jsp"/>
<script>
	function checkEvent(f) {
		if (!f.title.value.trim()) { alert('공연명을 입력해 주세요.'); return false; }
		if (!f.eventDate.value) { alert('공연 일시를 입력해 주세요.'); return false; }
		if (!f.venue.value.trim()) { alert('장소를 입력해 주세요.'); return false; }
		return true;
	}
</script>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<div class="card form-card" style="margin-bottom:28px">
			<h2 style="margin-top:0">ᴋᴏᴘɪꜱ 인기 공연 가져오기 <span class="badge">관리자</span></h2>
			<p class="meta" style="margin-top:0">공연예술통합전산망(KOPIS)에서 다가오는 <b>대중음악</b> 공연을 가져와 공연 목록에 자동 등록해요.
				이미 가져온 공연은 다시 등록하지 않아요. (하루 1번 자동으로도 실행돼요)</p>
			<c:if test="${empty initParam.kopisKey}">
				<div class="notice-box">WEB-INF/keys.properties 의 <b>kopisKey</b> 에 KOPIS 서비스키를 넣어야 사용할 수 있어요.</div>
			</c:if>
			<form method="post" action="${ctx}/admin/event/import.do">
				<div class="form-2col">
					<div class="form-row">
						<label>공연명 검색어 (선택)</label>
						<input type="text" name="keyword" maxlength="50" placeholder="예) IVE, NMIXX, 아이브">
						<div class="hint">비우면 대중음악 공연 전체에서 가져와요</div>
					</div>
					<div class="form-row">
						<label>기간</label>
						<select name="days">
							<option value="30">앞으로 30일</option>
							<option value="60" selected>앞으로 60일</option>
							<option value="90">앞으로 90일</option>
							<option value="180">앞으로 180일</option>
						</select>
					</div>
				</div>
				<button type="submit" class="btn btn-primary">ᴋᴏᴘɪꜱ 에서 가져오기</button>
			</form>
		</div>

		<div class="card form-card form-narrow">
			<h2 style="margin-top:0">공연 직접 등록 <span class="badge">관리자</span></h2>
			<form method="post" action="${ctx}/admin/event/write.do" onsubmit="return checkEvent(this)">
				<div class="form-row">
					<label>공연명 <span class="req">*</span></label>
					<input type="text" name="title" maxlength="100">
				</div>
				<div class="form-row">
					<label>공연 일시 <span class="req">*</span></label>
					<input type="datetime-local" name="eventDate">
				</div>
				<div class="form-row">
					<label>장소 <span class="req">*</span></label>
					<input type="text" name="venue" maxlength="100" placeholder="예) 고척스카이돔">
				</div>
				<div class="form-row">
					<label>종류</label>
					<select name="category">
						<option>콘서트</option>
						<option>팬미팅</option>
						<option>페스티벌</option>
						<option>뮤지컬</option>
						<option>스포츠</option>
						<option>기타</option>
					</select>
				</div>
				<button type="submit" class="btn btn-primary btn-block">등록하기</button>
			</form>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
