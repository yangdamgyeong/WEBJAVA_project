package com.buddypot.controller;

import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.util.WebUtil;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 관리자 : KOPIS 에서 다가오는 대중음악 공연 가져오기 */
public class AdminEventImportController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		WebUtil.requireAdmin(request);

		String key = request.getServletContext().getInitParameter("kopisKey");
		String keyword = WebUtil.trim(request.getParameter("keyword"));
		int days = WebUtil.toInt(request.getParameter("days"), 60);

		int added = new EventServiceImpl().importFromKopis(key, keyword, days);
		String msg = added == 0 ? "새로 추가할 공연이 없어요. (이미 가져왔거나 검색 결과 없음)"
				: "KOPIS 에서 공연 " + added + "건을 새로 가져왔어요.";
		return WebUtil.alert(request, msg, "/event/list.do");
	}
}
