package com.buddypot.apply.service;

import java.util.List;

import com.buddypot.apply.vo.ApplyVO;
import com.buddypot.member.vo.MemberVO;

public interface ApplyService {

	void request(int boardNo, String message, MemberVO user);

	/** @return 게시글 번호 */
	int decide(int applyNo, boolean accept, MemberVO user);

	/** @return 게시글 번호 */
	int cancel(int applyNo, MemberVO user);

	List<ApplyVO> getAppliesByBoard(int boardNo);

	ApplyVO getMyActiveApply(int boardNo, int memberNo);

	List<ApplyVO> getMyApplies(int memberNo);
}
