package com.buddypot.controller;

import com.buddypot.comment.service.CommentServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CommentDeleteController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int commentNo = WebUtil.toInt(request.getParameter("no"), 0);

		int boardNo = new CommentServiceImpl().removeComment(commentNo, user);
		return "redirect:/board/detail.do?no=" + boardNo + "#comments";
	}
}
