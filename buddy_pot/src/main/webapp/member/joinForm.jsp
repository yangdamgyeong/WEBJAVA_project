<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>회원가입 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
<script>
	document.addEventListener('DOMContentLoaded', function () {
		document.querySelector('#joinForm').addEventListener('submit', function (e) {
			const f = this;
			let msg = null;
			if (!/^[a-zA-Z0-9_]{4,20}$/.test(f.elements['id'].value)) msg = '아이디는 영문·숫자·_ 4~20자로 입력해 주세요.';
			else if (f.password.value.length < 8) msg = '비밀번호는 8자 이상이어야 합니다.';
			else if (f.password.value !== f.passwordConfirm.value) msg = '비밀번호 확인이 일치하지 않습니다.';
			else if (!f.nickname.value.trim()) msg = '닉네임을 입력해 주세요.';
			else if (!f.email.value.trim()) msg = '이메일을 입력해 주세요.';
			else if (!f.querySelector('[name=gender]:checked')) msg = '성별을 선택해 주세요.';
			else if (!f.agree.checked) msg = '이용 수칙(필수)에 동의해 주세요.';
			if (msg) { e.preventDefault(); alert(msg); }
		});
	});
</script>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<bp:circleTitle text="회원가입" css="center small"/>
		<div class="card form-card">
			<form id="joinForm" method="post" action="${ctx}/member/join.do">
				<div class="form-row">
					<label>아이디 <span class="req">*</span></label>
					<input type="text" name="id" maxlength="20" placeholder="영문·숫자 4~20자">
				</div>
				<div class="form-row">
					<label>비밀번호 <span class="req">*</span></label>
					<input type="password" name="password" placeholder="8자 이상">
				</div>
				<div class="form-row">
					<label>비밀번호 확인 <span class="req">*</span></label>
					<input type="password" name="passwordConfirm">
				</div>
				<div class="form-row">
					<label>닉네임 <span class="req">*</span></label>
					<input type="text" name="nickname" maxlength="15">
				</div>
				<div class="form-row">
					<label>이메일 <span class="req">*</span></label>
					<input type="email" name="email">
				</div>
				<div class="form-row">
					<label>성별 <span class="req">*</span></label>
					<div class="radio-group">
						<label><input type="radio" name="gender" value="M"> 남성</label>
						<label><input type="radio" name="gender" value="F"> 여성</label>
					</div>
					<div class="hint">'동성만' 조건 팟 신청에 사용되며 가입 후 바꿀 수 없습니다.</div>
				</div>
				<jsp:include page="/include/avatarPicker.jsp"/>
				<div class="form-row">
					<label>좋아하는 아티스트</label>
					<input type="text" name="favArtist" maxlength="50">
				</div>
				<div class="form-row">
					<label>한 줄 소개</label>
					<input type="text" name="intro" maxlength="200">
				</div>
				<div class="notice-box">
					<b>이용 수칙</b><br>
					· 선입금·계좌 송금 요구 금지 &nbsp;· 수익 목적 운행 금지<br>
					· 연락처는 게시글에 쓰지 않고, 수락 후 오픈채팅으로 공유<br>
					· 늦은 취소·노쇼 시 매너 점수가 깎입니다
				</div>
				<div class="form-row">
					<label><input type="checkbox" name="agree" value="Y"> 이용 수칙에 동의합니다 (필수)</label>
				</div>
				<button type="submit" class="btn btn-primary btn-block">가입하기</button>
			</form>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
