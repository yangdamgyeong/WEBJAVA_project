package com.buddypot.controller;

import com.buddypot.apply.service.ApplyServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApplyRequestController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int boardNo = WebUtil.toInt(request.getParameter("boardNo"), 0);

		new ApplyServiceImpl().request(boardNo, WebUtil.trim(request.getParameter("message")), user);
		return WebUtil.alert(request, "동행 신청이 완료되었습니다. 작성자의 수락을 기다려 주세요.",
				"/board/detail.do?no=" + boardNo);
	}
}
