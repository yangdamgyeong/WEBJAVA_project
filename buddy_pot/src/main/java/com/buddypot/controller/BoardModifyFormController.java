package com.buddypot.controller;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardModifyFormController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		MemberVO user = WebUtil.requireLogin(request);
		int no = WebUtil.toInt(request.getParameter("no"), 0);

		BoardVO board = new BoardServiceImpl().getBoardForModify(no, user); // 본인 확인
		request.setAttribute("board", board);
		request.setAttribute("eventList", new EventServiceImpl().getEventList(true));
		request.setAttribute("selectedEventNo", board.getEventNo());
		return "/board/writeForm.jsp";   // 작성 폼 재사용
	}
}
