package com.buddypot.controller;

import com.buddypot.apply.service.ApplyService;
import com.buddypot.apply.service.ApplyServiceImpl;
import com.buddypot.apply.vo.ApplyVO;
import com.buddypot.board.service.BoardService;
import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.comment.service.CommentServiceImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.WebUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class BoardDetailController implements Controller {

	@Override
	public String handleRequest(HttpServletRequest request, HttpServletResponse response) throws Exception {
		int no = WebUtil.toInt(request.getParameter("no"), 0);

		BoardService boardService = new BoardServiceImpl();
		ApplyService applyService = new ApplyServiceImpl();

		BoardVO board = boardService.getBoard(no, true);   // 조회수 +1
		MemberVO user = WebUtil.loginUser(request);

		boolean isWriter = user != null && user.getNo() == board.getWriterNo();
		boolean isAdmin = user != null && user.isAdmin();
		ApplyVO myApply = (user == null || isWriter) ? null
				: applyService.getMyActiveApply(no, user.getNo());

		// 만남 장소·오픈채팅은 작성자 / 수락된 참여자 / 관리자에게만 공개
		boolean canSeePrivate = isWriter || isAdmin
				|| (myApply != null && "ACCEPT".equals(myApply.getStatus()));

		request.setAttribute("board", board);
		request.setAttribute("isWriter", isWriter);
		request.setAttribute("myApply", myApply);
		request.setAttribute("canSeePrivate", canSeePrivate);
		request.setAttribute("commentList", new CommentServiceImpl().getComments(no));
		request.setAttribute("similarList", boardService.getSimilarBoards(board));
		if (isWriter || isAdmin) {
			request.setAttribute("applyList", applyService.getAppliesByBoard(no));
		}
		return "/board/detail.jsp";
	}
}
