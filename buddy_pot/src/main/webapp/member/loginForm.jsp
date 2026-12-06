<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>로그인 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
<script>
	function checkLogin(f) {
		if (!f.elements['id'].value.trim()) { alert('아이디를 입력해 주세요.'); f.elements['id'].focus(); return false; }
		if (!f.password.value) { alert('비밀번호를 입력해 주세요.'); f.password.focus(); return false; }
		return true;
	}
</script>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<bp:circleTitle text="로그인" css="center small"/>
		<div class="card form-card form-narrow">
			<form method="post" action="${ctx}/member/login.do" onsubmit="return checkLogin(this)">
				<div class="form-row">
					<label>아이디</label>
					<input type="text" name="id" autofocus>
				</div>
				<div class="form-row">
					<label>비밀번호</label>
					<input type="password" name="password">
				</div>
				<button type="submit" class="btn btn-primary btn-block">로그인</button>
			</form>
			<p class="hint" style="text-align:center; margin-top:16px">
				아직 회원이 아니신가요? <a href="${ctx}/member/joinForm.do" style="color:var(--primary)">회원가입</a>
			</p>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
