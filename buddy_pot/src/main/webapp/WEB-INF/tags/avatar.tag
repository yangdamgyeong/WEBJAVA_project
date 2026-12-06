<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="emoji" required="false" type="java.lang.String" %>
<%@ attribute name="name" required="false" type="java.lang.String" %>
<%@ attribute name="size" required="false" type="java.lang.String" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 프로필 : 고른 동물 이모지, 없으면 닉네임 첫 글자 (size="lg" | "sm") --%>
<c:choose>
	<c:when test="${not empty emoji}">
		<div class="avatar emoji ${size}" title="<c:out value='${name}'/>"><c:out value="${emoji}"/></div>
	</c:when>
	<c:otherwise>
		<div class="avatar ${size}"><c:out value="${empty name ? '?' : name.substring(0,1)}"/></div>
	</c:otherwise>
</c:choose>
