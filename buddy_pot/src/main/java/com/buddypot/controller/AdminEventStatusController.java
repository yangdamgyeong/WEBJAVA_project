package com.buddypot.controller;

import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class AdminEventStatusController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		WebUtil.requireAdmin(request);

		int no = WebUtil.toInt(request.getParameter("no"), 0);
		new EventServiceImpl().changeStatus(no, request.getParameter("status"));
		return "redirect:/event/detail.do?no=" + no;
	}
}
