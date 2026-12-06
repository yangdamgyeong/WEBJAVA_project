package com.buddypot.controller;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 조기 마감 / 재오픈 */
public class BoardStatusController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int no = WebUtil.toInt(request.getParameter("no"), 0);

		new BoardServiceImpl().changeStatus(no, user, request.getParameter("status"));
		return "redirect:/board/detail.do?no=" + no;
	}
}
