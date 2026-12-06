package com.buddypot.board.dao;

import java.util.List;

import com.buddypot.board.vo.BoardSearch;
import com.buddypot.board.vo.BoardVO;

public interface BoardDAO {

	List<BoardVO> findList(BoardSearch search);

	int count(BoardSearch search);

	BoardVO findByNo(int no);

	void increaseHit(int no);

	void insert(BoardVO board);

	void update(BoardVO board);

	void delete(int no);

	void updateStatus(int no, String status);

	/** fromStatuses 예: "'OPEN','CLOSED'" (서비스 내부 상수만 전달) */
	void updateStatusByEvent(int eventNo, String status, String fromStatuses);

	int countTodayByWriter(int writerNo);

	boolean existsActive(int writerNo, int eventNo, String direction);

	List<BoardVO> findByWriter(int writerNo);

	List<BoardVO> findByEvent(int eventNo);

	List<BoardVO> findSimilar(int eventNo, String direction, int excludeNo);

	/** 출발 시간이 지난 모집중·마감 글을 종료 처리 (스케줄러) */
	int finishExpired();
}
