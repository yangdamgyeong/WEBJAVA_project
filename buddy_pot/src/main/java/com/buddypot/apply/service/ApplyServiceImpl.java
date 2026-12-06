package com.buddypot.apply.service;

import java.time.LocalDateTime;
import java.util.List;

import com.buddypot.apply.dao.ApplyDAO;
import com.buddypot.apply.dao.ApplyDAOImpl;
import com.buddypot.apply.vo.ApplyVO;
import com.buddypot.board.dao.BoardDAO;
import com.buddypot.board.dao.BoardDAOImpl;
import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.member.dao.MemberDAO;
import com.buddypot.member.dao.MemberDAOImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.BizException;
import com.buddypot.util.ContentFilter;

public class ApplyServiceImpl implements ApplyService {

	private static final int CANCEL_DEADLINE_HOURS = 3;   // 출발 3시간 전까지 일반 취소
	private static final double LATE_CANCEL_PENALTY = -1.0;

	private ApplyDAO applyDAO = new ApplyDAOImpl();
	private BoardDAO boardDAO = new BoardDAOImpl();
	private MemberDAO memberDAO = new MemberDAOImpl();

	@Override
	public void request(int boardNo, String message, MemberVO user) {
		BoardVO board = boardDAO.findByNo(boardNo);
		if (board == null) throw new BizException("존재하지 않는 게시글입니다.", "/board/list.do");
		if (!board.isOpen()) throw new BizException("모집중인 글에만 신청할 수 있습니다.");
		if (board.getWriterNo() == user.getNo()) throw new BizException("본인 글에는 신청할 수 없습니다.");
		if (applyDAO.findActive(boardNo, user.getNo()) != null) {
			throw new BizException("이미 신청한 팟입니다.");
		}
		if ("SAME".equals(board.getGenderLimit()) && !board.getWriterGender().equals(user.getGender())) {
			throw new BizException("이 팟은 동성만 신청할 수 있습니다.");
		}
		if (applyDAO.countTimeConflict(user.getNo(), board.getDepartTime(), boardNo) > 0) {
			throw new BizException("같은 시간대에 이미 수락된 다른 팟이 있습니다.");
		}
		if (message != null && message.length() > 300) {
			throw new BizException("신청 메시지는 300자까지 입력할 수 있습니다.");
		}
		ContentFilter.check(message);

		ApplyVO ap = new ApplyVO();
		ap.setBoardNo(boardNo);
		ap.setMemberNo(user.getNo());
		ap.setMessage(message);
		applyDAO.insert(ap);
	}

	@Override
	public int decide(int applyNo, boolean accept, MemberVO user) {
		ApplyVO ap = applyDAO.findByNo(applyNo);
		if (ap == null) throw new BizException("존재하지 않는 신청입니다.");

		BoardVO board = boardDAO.findByNo(ap.getBoardNo());
		if (board.getWriterNo() != user.getNo()) throw new BizException("글 작성자만 처리할 수 있습니다.");
		if (!"WAIT".equals(ap.getStatus())) throw new BizException("이미 처리되었거나 취소된 신청입니다.");
		if (!"OPEN".equals(board.getStatus()) && !"CLOSED".equals(board.getStatus())) {
			throw new BizException("종료·취소된 팟입니다.");
		}

		if (accept) {
			if (!applyDAO.accept(applyNo, board.getNo())) {
				throw new BizException("남은 자리가 없어 수락할 수 없습니다.");
			}
		} else {
			applyDAO.updateStatus(applyNo, "REJECT");
		}
		return board.getNo();
	}

	@Override
	public int cancel(int applyNo, MemberVO user) {
		ApplyVO ap = applyDAO.findByNo(applyNo);
		if (ap == null || ap.getMemberNo() != user.getNo()) {
			throw new BizException("본인 신청만 취소할 수 있습니다.");
		}
		if (!ap.isActive()) throw new BizException("이미 처리된 신청입니다.");

		BoardVO board = boardDAO.findByNo(ap.getBoardNo());
		LocalDateTime depart = LocalDateTime.parse(board.getDepartTime(), BoardServiceImpl.FMT);
		LocalDateTime now = LocalDateTime.now();
		if (depart.isBefore(now) || "DONE".equals(board.getStatus())) {
			throw new BizException("이미 출발했거나 종료된 팟은 취소할 수 없습니다.");
		}

		boolean wasAccepted = "ACCEPT".equals(ap.getStatus());
		boolean late = wasAccepted && now.isAfter(depart.minusHours(CANCEL_DEADLINE_HOURS));

		applyDAO.updateStatus(applyNo, late ? "LATE_CANCEL" : "CANCEL");
		if (late) {
			memberDAO.addMannerScore(user.getNo(), LATE_CANCEL_PENALTY);
		}
		// 수락자가 빠져서 자리가 생기면 자동 재오픈
		if (wasAccepted && "CLOSED".equals(board.getStatus())) {
			boardDAO.updateStatus(board.getNo(), "OPEN");
		}
		return board.getNo();
	}

	@Override
	public List<ApplyVO> getAppliesByBoard(int boardNo) {
		return applyDAO.findByBoard(boardNo);
	}

	@Override
	public ApplyVO getMyActiveApply(int boardNo, int memberNo) {
		return applyDAO.findActive(boardNo, memberNo);
	}

	@Override
	public List<ApplyVO> getMyApplies(int memberNo) {
		return applyDAO.findByMember(memberNo);
	}
}
