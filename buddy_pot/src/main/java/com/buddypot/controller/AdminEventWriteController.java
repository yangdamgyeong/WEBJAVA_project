package com.buddypot.controller;

import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.event.vo.EventVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AdminEventWriteController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		WebUtil.requireAdmin(request);

		EventVO ev = new EventVO();
		ev.setTitle(WebUtil.trim(request.getParameter("title")));
		ev.setEventDate(request.getParameter("eventDate"));
		ev.setVenue(WebUtil.trim(request.getParameter("venue")));
		ev.setCategory(WebUtil.trim(request.getParameter("category")));

		new EventServiceImpl().addEvent(ev);
		return "redirect:/event/list.do";
	}
}
