package com.buddypot.controller;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardDeleteController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		WebUtil.requirePost(request);
		MemberVO user = WebUtil.requireLogin(request);
		int no = WebUtil.toInt(request.getParameter("no"), 0);

		boolean deleted = new BoardServiceImpl().removeBoard(no, user);
		String msg = deleted ? "게시글이 삭제되었습니다."
				: "수락된 참여자가 있어 삭제 대신 '취소' 처리되었습니다.";
		return WebUtil.alert(request, msg, "/board/list.do");
	}
}
