package com.buddypot.comment.service;

import java.util.List;

import com.buddypot.comment.vo.CommentVO;
import com.buddypot.member.vo.MemberVO;

public interface CommentService {

	void addComment(int boardNo, String content, MemberVO user);

	List<CommentVO> getComments(int boardNo);

	/** @return 댓글이 달린 게시글 번호 */
	int removeComment(int commentNo, MemberVO user);
}
