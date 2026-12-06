package com.buddypot.board.service;

import java.util.List;

import com.buddypot.board.vo.BoardSearch;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.member.vo.MemberVO;

public interface BoardService {

	List<BoardVO> getBoardList(BoardSearch search);

	BoardVO getBoard(int no, boolean increaseHit);

	/** 수정 화면용 — 작성자 본인 확인 포함 */
	BoardVO getBoardForModify(int no, MemberVO user);

	void addBoard(BoardVO board, MemberVO user, boolean carAgree);

	void modifyBoard(BoardVO board, MemberVO user, boolean carAgree);

	/** @return 실제 삭제면 true, 수락 인원이 있어 '취소' 처리했으면 false */
	boolean removeBoard(int no, MemberVO user);

	void changeStatus(int no, MemberVO user, String status);

	List<BoardVO> getMyBoards(int writerNo);

	List<BoardVO> getBoardsByEvent(int eventNo);

	List<BoardVO> getSimilarBoards(BoardVO board);

	/** 서버 주기 작업용 */
	int finishExpired();
}
