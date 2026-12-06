package com.buddypot.controller;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardSearch;
import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardListController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		BoardSearch search = new BoardSearch();
		search.setEventNo(WebUtil.toInt(request.getParameter("eventNo"), 0));
		search.setDirection(request.getParameter("direction"));
		search.setTransport(request.getParameter("transport"));
		search.setKeyword(WebUtil.trim(request.getParameter("keyword")));
		search.setOpenOnly("Y".equals(request.getParameter("openOnly")));
		search.setPage(WebUtil.toInt(request.getParameter("page"), 1));

		request.setAttribute("boardList", new BoardServiceImpl().getBoardList(search));
		request.setAttribute("search", search);
		request.setAttribute("eventList", new EventServiceImpl().getEventList(true)); // 필터용
		return "/board/list.jsp";
	}
}
