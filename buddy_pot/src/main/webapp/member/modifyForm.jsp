<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="bp" tagdir="/WEB-INF/tags" %>
<c:set var="ctx" value="${pageContext.request.contextPath}"/>
<!DOCTYPE html>
<html lang="ko">
<head>
<meta charset="UTF-8">
<title>정보 수정 - 동행팟</title>
<jsp:include page="/include/head.jsp"/>
</head>
<body>
	<jsp:include page="/include/topMenu.jsp"/>
	<main class="container">
		<bp:circleTitle text="정보수정" css="center small"/>
		<div class="card form-card">
			<form method="post" action="${ctx}/member/modify.do"
				  onsubmit="if(!this.currentPassword.value){alert('현재 비밀번호를 입력해 주세요.');return false;}">
				<div class="form-row">
					<label>아이디 · 성별</label>
					<input type="text" value="<c:out value='${member.id}'/> · ${member.genderName}" disabled>
					<div class="hint">아이디와 성별은 수정할 수 없습니다.</div>
				</div>
				<div class="form-row">
					<label>닉네임 <span class="req">*</span></label>
					<input type="text" name="nickname" maxlength="15" value="<c:out value='${member.nickname}'/>">
				</div>
				<jsp:include page="/include/avatarPicker.jsp"/>
				<div class="form-row">
					<label>좋아하는 아티스트</label>
					<input type="text" name="favArtist" maxlength="50" value="<c:out value='${member.favArtist}'/>">
				</div>
				<div class="form-row">
					<label>한 줄 소개</label>
					<input type="text" name="intro" maxlength="200" value="<c:out value='${member.intro}'/>">
				</div>
				<div class="form-row">
					<label>새 비밀번호</label>
					<input type="password" name="newPassword" placeholder="바꾸지 않으려면 비워 두세요">
				</div>
				<div class="form-row">
					<label>현재 비밀번호 <span class="req">*</span></label>
					<input type="password" name="currentPassword">
				</div>
				<button type="submit" class="btn btn-primary btn-block">수정하기</button>
			</form>
		</div>
	</main>
	<jsp:include page="/include/footer.jsp"/>
</body>
</html>
