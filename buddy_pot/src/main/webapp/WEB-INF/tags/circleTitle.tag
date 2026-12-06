<%@ tag language="java" pageEncoding="UTF-8" body-content="empty" %>
<%@ attribute name="text" required="true" type="java.lang.String" %>
<%@ attribute name="sub" required="false" type="java.lang.String" %>
<%@ attribute name="pre" required="false" type="java.lang.String" %>
<%@ attribute name="css" required="false" type="java.lang.String" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%-- 글자마다 분홍·노랑 동그라미 제목 (예: 어서오세요, 로그인) --%>
<div class="hello ${css}">
<c:if test="${not empty pre}"><span class="sub" style="margin:0 10px 0 0"><c:out value="${pre}"/></span></c:if>
<%
	String t = (String) jspContext.getAttribute("text");
	int i = 0;
	for (int k = 0; k < t.length(); ) {
		int cp = t.codePointAt(k);
		String ch = new String(Character.toChars(cp));
		k += Character.charCount(cp);
		if (ch.isBlank()) { out.write("&nbsp;"); continue; }
		out.write("<span class=\"c " + (i++ % 2 == 0 ? "p" : "y") + "\">"
				+ ch.replace("&", "&amp;").replace("<", "&lt;") + "</span>");
	}
%>
	<c:if test="${not empty sub}"><span class="sub"><c:out value="${sub}"/></span></c:if>
</div>
