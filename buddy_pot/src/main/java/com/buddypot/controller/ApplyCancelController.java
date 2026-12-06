package com.buddypot.controller;

import com.buddypot.apply.service.ApplyServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class ApplyCancelController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int applyNo = WebUtil.toInt(request.getParameter("no"), 0);

		int boardNo = new ApplyServiceImpl().cancel(applyNo, user);
		String back = "my".equals(request.getParameter("from"))
				? "/member/myPage.do" : "/board/detail.do?no=" + boardNo;
		return WebUtil.alert(request, "신청이 취소되었습니다.", back);
	}
}
