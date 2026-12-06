package com.buddypot.comment.service;

import java.util.List;

import com.buddypot.board.dao.BoardDAO;
import com.buddypot.board.dao.BoardDAOImpl;
import com.buddypot.comment.dao.CommentDAO;
import com.buddypot.comment.dao.CommentDAOImpl;
import com.buddypot.comment.vo.CommentVO;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.BizException;
import com.buddypot.util.ContentFilter;
import com.buddypot.util.WebUtil;

public class CommentServiceImpl implements CommentService {

	private CommentDAO commentDAO = new CommentDAOImpl();
	private BoardDAO boardDAO = new BoardDAOImpl();

	@Override
	public void addComment(int boardNo, String content, MemberVO user) {
		if (WebUtil.isBlank(content)) {
			throw new BizException("댓글 내용을 입력해 주세요.");
		}
		if (content.length() > 500) {
			throw new BizException("댓글은 500자까지 작성할 수 있습니다.");
		}
		if (boardDAO.findByNo(boardNo) == null) {
			throw new BizException("존재하지 않는 게시글입니다.", "/board/list.do");
		}
		ContentFilter.check(content);

		CommentVO c = new CommentVO();
		c.setBoardNo(boardNo);
		c.setWriterNo(user.getNo());
		c.setContent(content.trim());
		commentDAO.insert(c);
	}

	@Override
	public List<CommentVO> getComments(int boardNo) {
		return commentDAO.findByBoard(boardNo);
	}

	@Override
	public int removeComment(int commentNo, MemberVO user) {
		CommentVO c = commentDAO.findByNo(commentNo);
		if (c == null || c.isRemoved()) {
			throw new BizException("이미 삭제되었거나 없는 댓글입니다.");
		}
		if (c.getWriterNo() != user.getNo() && !user.isAdmin()) {
			throw new BizException("본인 댓글만 삭제할 수 있습니다.");
		}
		commentDAO.softDelete(commentNo);
		return c.getBoardNo();
	}
}
