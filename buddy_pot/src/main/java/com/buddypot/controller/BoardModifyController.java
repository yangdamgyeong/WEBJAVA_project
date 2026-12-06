package com.buddypot.controller;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardModifyController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);

		BoardVO board = BoardWriteController.bind(request);
		board.setNo(WebUtil.toInt(request.getParameter("no"), 0));
		boolean carAgree = request.getParameter("carAgree") != null;

		new BoardServiceImpl().modifyBoard(board, user, carAgree);
		return "redirect:/board/detail.do?no=" + board.getNo();
	}
}
