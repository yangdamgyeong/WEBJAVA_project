package com.buddypot.controller;

import com.buddypot.member.service.MemberService;
import com.buddypot.member.service.MemberServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class LoginProcessController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);

		String id = WebUtil.trim(request.getParameter("id"));
		String password = request.getParameter("password");

		MemberService memberService = new MemberServiceImpl();
		MemberVO loginUser = memberService.login(id, password);   // 실패 시 BizException

		request.getSession().setAttribute("loginUser", loginUser);
		return "redirect:/main.do";
	}
}
