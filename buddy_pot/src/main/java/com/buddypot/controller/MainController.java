package com.buddypot.controller;

import java.util.List;

import com.buddypot.board.service.BoardService;
import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardSearch;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.event.service.EventService;
import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.event.vo.EventVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/** 메인 화면 : 다가오는 공연 + 최신 모집중 팟 */
public class MainController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		EventService eventService = new EventServiceImpl();
		BoardService boardService = new BoardServiceImpl();

		List<EventVO> eventList = eventService.getEventList(true);
		if (eventList.size() > 12) eventList = eventList.subList(0, 12);  // 메인 가로 넘기기용

		BoardSearch search = new BoardSearch();
		search.setOpenOnly(true);
		List<BoardVO> boardList = boardService.getBoardList(search);
		if (boardList.size() > 12) boardList = boardList.subList(0, 12);

		request.setAttribute("eventList", eventList);
		request.setAttribute("boardList", boardList);
		return "/main.jsp";
	}
}
