package com.buddypot.controller;

import com.buddypot.apply.service.ApplyServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 신청 수락 / 거절 (글 작성자) */
public class ApplyDecideController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int applyNo = WebUtil.toInt(request.getParameter("no"), 0);
		boolean accept = "Y".equals(request.getParameter("accept"));

		int boardNo = new ApplyServiceImpl().decide(applyNo, accept, user);
		return "redirect:/board/detail.do?no=" + boardNo + "#applies";
	}
}
