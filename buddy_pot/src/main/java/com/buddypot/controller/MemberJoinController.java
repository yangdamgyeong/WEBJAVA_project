package com.buddypot.controller;

import com.buddypot.member.service.MemberService;
import com.buddypot.member.service.MemberServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class MemberJoinController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);

		MemberVO member = new MemberVO();
		member.setId(WebUtil.trim(request.getParameter("id")));
		member.setPassword(request.getParameter("password"));
		member.setNickname(WebUtil.trim(request.getParameter("nickname")));
		member.setEmail(WebUtil.trim(request.getParameter("email")));
		member.setGender(request.getParameter("gender"));
		member.setIntro(WebUtil.trim(request.getParameter("intro")));
		member.setFavArtist(WebUtil.trim(request.getParameter("favArtist")));
		member.setAvatar(request.getParameter("avatar"));

		String passwordConfirm = request.getParameter("passwordConfirm");
		boolean agree = request.getParameter("agree") != null;

		MemberService memberService = new MemberServiceImpl();
		memberService.join(member, passwordConfirm, agree);

		return WebUtil.alert(request, "회원가입이 완료되었습니다. 로그인해 주세요.", "/member/loginForm.do");
	}
}
