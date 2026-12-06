package com.buddypot.controller;

import com.buddypot.member.service.MemberServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.AvatarUtil;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class MemberModifyFormController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		MemberVO user = WebUtil.requireLogin(request);
		MemberVO member = new MemberServiceImpl().getMember(user.getNo());
		request.setAttribute("member", member);
		request.setAttribute("avatarGroups", AvatarUtil.getGroups());
		request.setAttribute("selectedAvatar", AvatarUtil.normalize(member.getAvatar()));
		return "/member/modifyForm.jsp";
	}
}
