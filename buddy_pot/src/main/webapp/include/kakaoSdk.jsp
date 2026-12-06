<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 카카오 지도 SDK : keys.properties 의 kakaoJsKey 가 있을 때만 불러온다 --%>
<c:if test="${not empty initParam.kakaoJsKey}">
	<script src="//dapi.kakao.com/v2/maps/sdk.js?appkey=${initParam.kakaoJsKey}&libraries=services&autoload=false"></script>
	<script src="${pageContext.request.contextPath}/resources/js/kakaoMap.js"></script>
</c:if>
