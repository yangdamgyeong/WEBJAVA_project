package com.buddypot.controller;

import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardWriteFormController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requireLogin(request);
		request.setAttribute("eventList", new EventServiceImpl().getEventList(true));
		request.setAttribute("selectedEventNo", WebUtil.toInt(request.getParameter("eventNo"), 0));
		return "/board/writeForm.jsp";
	}
}
