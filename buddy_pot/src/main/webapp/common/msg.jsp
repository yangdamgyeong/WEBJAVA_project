<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 알림창 후 이동 (url 이 없으면 이전 페이지)
     메시지는 data 속성에 escape 해서 넣고 JS 로 읽는다 (따옴표가 들어가도 안전) --%>
<!DOCTYPE html>
<html lang="ko">
<head><meta charset="UTF-8"><title>알림</title></head>
<body>
<div id="msgData" data-msg="<c:out value='${msg}'/>" data-url="<c:out value='${url}'/>"></div>
<script>
	const data = document.getElementById('msgData').dataset;
	alert(data.msg);
	if (data.url) {
		location.href = data.url;
	} else {
		history.back();
	}
</script>
</body>
</html>
