package com.buddypot.controller;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardWriteController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);

		BoardVO board = bind(request);
		boolean carAgree = request.getParameter("carAgree") != null;

		new BoardServiceImpl().addBoard(board, user, carAgree);
		return "redirect:/board/list.do";
	}

	/** 작성·수정 폼 파라미터 → BoardVO (BoardModifyController 에서도 사용) */
	static BoardVO bind(HttpServletRequest request) {
		BoardVO b = new BoardVO();
		b.setEventNo(WebUtil.toInt(request.getParameter("eventNo"), 0));
		b.setTitle(WebUtil.trim(request.getParameter("title")));
		b.setTransport(request.getParameter("transport"));
		b.setDirection(request.getParameter("direction"));
		b.setDepartPlace(WebUtil.trim(request.getParameter("departPlace")));
		b.setArrivePlace(WebUtil.trim(request.getParameter("arrivePlace")));
		b.setDepartTime(request.getParameter("departTime"));
		b.setCapacity(WebUtil.toInt(request.getParameter("capacity"), 0));
		b.setTotalCost(WebUtil.toInt(request.getParameter("totalCost"), 0));
		b.setGenderLimit(request.getParameter("genderLimit"));
		b.setContent(WebUtil.trim(request.getParameter("content")));
		b.setMeetPlace(WebUtil.trim(request.getParameter("meetPlace")));
		b.setChatLink(WebUtil.trim(request.getParameter("chatLink")));
		return b;
	}
}
