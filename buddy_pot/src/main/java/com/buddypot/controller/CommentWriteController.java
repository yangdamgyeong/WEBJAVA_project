package com.buddypot.controller;

import com.buddypot.comment.service.CommentServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class CommentWriteController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int boardNo = WebUtil.toInt(request.getParameter("boardNo"), 0);

		new CommentServiceImpl().addComment(boardNo, request.getParameter("content"), user);
		return "redirect:/board/detail.do?no=" + boardNo + "#comments";
	}
}
