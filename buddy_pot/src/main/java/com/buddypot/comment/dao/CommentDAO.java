package com.buddypot.comment.dao;

import java.util.List;

import com.buddypot.comment.vo.CommentVO;

public interface CommentDAO {

	void insert(CommentVO comment);

	List<CommentVO> findByBoard(int boardNo);

	CommentVO findByNo(int no);

	void softDelete(int no);
}
