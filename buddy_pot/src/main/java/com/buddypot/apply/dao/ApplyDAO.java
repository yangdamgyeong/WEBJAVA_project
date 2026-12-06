package com.buddypot.apply.dao;

import java.util.List;

import com.buddypot.apply.vo.ApplyVO;

public interface ApplyDAO {

	void insert(ApplyVO apply);

	ApplyVO findByNo(int no);

	List<ApplyVO> findByBoard(int boardNo);

	/** 대기·수락 상태의 내 신청 (없으면 null) */
	ApplyVO findActive(int boardNo, int memberNo);

	List<ApplyVO> findByMember(int memberNo);

	void updateStatus(int no, String status);

	/**
	 * 트랜잭션으로 남은 좌석 확인 후 수락. 정원이 차면 글을 자동 마감한다.
	 * @return 좌석이 없어 실패하면 false
	 */
	boolean accept(int applyNo, int boardNo);

	/** 출발 시간 앞뒤 2시간 안에 이미 수락된 다른 팟 수 */
	int countTimeConflict(int memberNo, String departTime, int excludeBoardNo);
}
