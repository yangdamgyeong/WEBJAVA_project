package com.buddypot.controller;

import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class EventListController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		MemberVO user = WebUtil.loginUser(request);
		boolean all = user != null && user.isAdmin(); // 관리자는 종료·취소 공연까지 표시
		request.setAttribute("eventList", new EventServiceImpl().getEventList(!all));
		return "/event/list.jsp";
	}
}
