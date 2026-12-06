package com.buddypot.controller;

import com.buddypot.apply.service.ApplyService;
import com.buddypot.apply.service.ApplyServiceImpl;
import com.buddypot.board.service.BoardService;
import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.member.service.MemberService;
import com.buddypot.member.service.MemberServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class MyPageController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		MemberVO user = WebUtil.requireLogin(request);

		MemberService memberService = new MemberServiceImpl();
		BoardService boardService = new BoardServiceImpl();
		ApplyService applyService = new ApplyServiceImpl();

		request.setAttribute("member", memberService.getMember(user.getNo())); // 매너 점수 최신값
		request.setAttribute("myBoards", boardService.getMyBoards(user.getNo()));
		request.setAttribute("myApplies", applyService.getMyApplies(user.getNo()));
		return "/member/myPage.jsp";
	}
}
