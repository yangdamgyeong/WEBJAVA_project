package com.buddypot.controller;

import java.util.ArrayList;
import java.util.List;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class EventDetailController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int no = WebUtil.toInt(request.getParameter("no"), 0);

		request.setAttribute("event", new EventServiceImpl().getEvent(no));

		// 공연별 팟을 갈 때 / 올 때(왕복 포함)로 나눠서 표시
		List<BoardVO> goList = new ArrayList<>();
		List<BoardVO> backList = new ArrayList<>();
		for (BoardVO b : new BoardServiceImpl().getBoardsByEvent(no)) {
			if ("GO".equals(b.getDirection())) {
				goList.add(b);
			} else if ("BACK".equals(b.getDirection())) {
				backList.add(b);
			} else {
				goList.add(b);
				backList.add(b);
			}
		}
		request.setAttribute("goList", goList);
		request.setAttribute("backList", backList);
		return "/event/detail.jsp";
	}
}
