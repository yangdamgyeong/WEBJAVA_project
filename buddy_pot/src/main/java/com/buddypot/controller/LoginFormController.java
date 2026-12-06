package com.buddypot.controller;

import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginFormController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		if (WebUtil.loginUser(request) != null) {
			return "redirect:/main.do";
		}
		return "/member/loginForm.jsp";
	}
}
