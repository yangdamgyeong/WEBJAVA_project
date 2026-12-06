package com.buddypot.controller;

import com.buddypot.member.service.MemberService;
import com.buddypot.member.service.MemberServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class MemberModifyController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);

		MemberService memberService = new MemberServiceImpl();
		MemberVO updated = memberService.modify(user,
				WebUtil.trim(request.getParameter("nickname")),
				WebUtil.trim(request.getParameter("intro")),
				WebUtil.trim(request.getParameter("favArtist")),
				request.getParameter("avatar"),
				request.getParameter("currentPassword"),
				request.getParameter("newPassword"));

		request.getSession().setAttribute("loginUser", updated); // 세션 갱신
		return WebUtil.alert(request, "회원 정보가 수정되었습니다.", "/member/myPage.do");
	}
}
