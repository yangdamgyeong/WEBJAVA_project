<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 동물 이모지 프로필 선택기 (request 속성 avatarGroups, selectedAvatar 사용) --%>
<div class="form-row">
	<label>내 BUDDY 캐릭터 <span class="hint" style="display:inline">· 글 카드와 댓글에 프로필로 보여요</span></label>
	<div class="avatar-picker">
		<div class="avatar-preview">
			<div class="avatar emoji lg" id="avatarPreview"><c:out value="${selectedAvatar}"/></div>
			<span class="meta">선택한 캐릭터</span>
		</div>
		<div class="avatar-groups">
			<c:forEach var="g" items="${avatarGroups}">
				<div class="avatar-group">
					<div class="group-name">★ ${g.key}</div>
					<c:forEach var="e" items="${g.value}">
						<label class="emoji-opt">
							<input type="radio" name="avatar" value="${e}" ${e eq selectedAvatar ? 'checked' : ''}>
							<span>${e}</span>
						</label>
					</c:forEach>
				</div>
			</c:forEach>
		</div>
	</div>
</div>
<script>
	document.querySelectorAll('input[name=avatar]').forEach(function (r) {
		r.addEventListener('change', function () {
			document.getElementById('avatarPreview').textContent = this.value;
		});
	});
</script>
