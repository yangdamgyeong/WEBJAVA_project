package com.buddypot.board.service;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Set;

import com.buddypot.board.dao.BoardDAO;
import com.buddypot.board.dao.BoardDAOImpl;
import com.buddypot.board.vo.BoardSearch;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.event.dao.EventDAO;
import com.buddypot.event.dao.EventDAOImpl;
import com.buddypot.event.vo.EventVO;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.BizException;
import com.buddypot.util.ContentFilter;
import com.buddypot.util.WebUtil;

public class BoardServiceImpl implements BoardService {

	public static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
	private static final int DAILY_LIMIT = 3;

	private static final Set<String> TRANSPORTS = Set.of("CAR", "TAXI", "ETC");
	private static final Set<String> DIRECTIONS = Set.of("GO", "BACK", "ROUND");

	private BoardDAO boardDAO = new BoardDAOImpl();
	private EventDAO eventDAO = new EventDAOImpl();

	@Override
	public List<BoardVO> getBoardList(BoardSearch search) {
		search.setTotalCount(boardDAO.count(search));
		return boardDAO.findList(search);
	}

	@Override
	public BoardVO getBoard(int no, boolean increaseHit) {
		BoardVO board = boardDAO.findByNo(no);
		if (board == null) {
			throw new BizException("존재하지 않는 게시글입니다.", "/board/list.do");
		}
		if (increaseHit) {
			boardDAO.increaseHit(no);
			board.setHit(board.getHit() + 1);
		}
		return board;
	}

	@Override
	public BoardVO getBoardForModify(int no, MemberVO user) {
		BoardVO board = getBoard(no, false);
		checkOwner(board, user, false);
		if (!"OPEN".equals(board.getStatus()) && !"CLOSED".equals(board.getStatus())) {
			throw new BizException("종료·취소된 글은 수정할 수 없습니다.");
		}
		return board;
	}

	@Override
	public void addBoard(BoardVO b, MemberVO user, boolean carAgree) {
		b.setWriterNo(user.getNo());
		validate(b, carAgree);

		if (boardDAO.countTodayByWriter(user.getNo()) >= DAILY_LIMIT) {
			throw new BizException("동행 글은 하루에 " + DAILY_LIMIT + "건까지 작성할 수 있습니다.");
		}
		if (boardDAO.existsActive(user.getNo(), b.getEventNo(), b.getDirection())) {
			throw new BizException("같은 공연·같은 방향으로 진행 중인 글이 이미 있습니다.");
		}
		boardDAO.insert(b);
	}

	@Override
	public void modifyBoard(BoardVO b, MemberVO user, boolean carAgree) {
		BoardVO saved = getBoardForModify(b.getNo(), user);

		if (LocalDateTime.parse(saved.getDepartTime(), FMT).isBefore(LocalDateTime.now())) {
			throw new BizException("출발 이후에는 수정할 수 없습니다.");
		}
		validate(b, carAgree);
		if (b.getCapacity() < saved.getAcceptedCount()) {
			throw new BizException("모집 인원을 현재 수락 인원(" + saved.getAcceptedCount() + "명)보다 적게 바꿀 수 없습니다.");
		}
		boardDAO.update(b);

		// 정원 변경에 따른 상태 자동 조정
		if (b.getCapacity() == saved.getAcceptedCount() && saved.isOpen()) {
			boardDAO.updateStatus(b.getNo(), "CLOSED");
		}
	}

	@Override
	public boolean removeBoard(int no, MemberVO user) {
		BoardVO board = getBoard(no, false);
		checkOwner(board, user, true);

		if ("DONE".equals(board.getStatus())) {
			throw new BizException("종료된 글은 삭제할 수 없습니다.");
		}
		if (board.getAcceptedCount() > 0 && !user.isAdmin()) {
			// 수락된 참여자가 있으면 삭제 대신 취소 처리 (기록 보존)
			boardDAO.updateStatus(no, "CANCEL");
			return false;
		}
		boardDAO.delete(no);
		return true;
	}

	@Override
	public void changeStatus(int no, MemberVO user, String status) {
		BoardVO board = getBoard(no, false);
		checkOwner(board, user, true);

		if (!"OPEN".equals(board.getStatus()) && !"CLOSED".equals(board.getStatus())) {
			throw new BizException("종료·취소된 글은 상태를 바꿀 수 없습니다.");
		}
		if ("OPEN".equals(status)) {
			if (board.getRemainSeats() <= 0) {
				throw new BizException("남은 자리가 없어 재오픈할 수 없습니다.");
			}
		} else if (!"CLOSED".equals(status)) {
			throw new BizException("잘못된 상태값입니다.");
		}
		boardDAO.updateStatus(no, status);
	}

	@Override
	public List<BoardVO> getMyBoards(int writerNo) {
		return boardDAO.findByWriter(writerNo);
	}

	@Override
	public List<BoardVO> getBoardsByEvent(int eventNo) {
		return boardDAO.findByEvent(eventNo);
	}

	@Override
	public List<BoardVO> getSimilarBoards(BoardVO board) {
		return boardDAO.findSimilar(board.getEventNo(), board.getDirection(), board.getNo());
	}

	@Override
	public int finishExpired() {
		return boardDAO.finishExpired();
	}

	// ------------------------------------------------------------

	private void checkOwner(BoardVO board, MemberVO user, boolean allowAdmin) {
		boolean owner = board.getWriterNo() == user.getNo();
		if (!owner && !(allowAdmin && user.isAdmin())) {
			throw new BizException("권한이 없습니다.");
		}
	}

	/** 등록·수정 공통 검증 + 1인당 비용 계산 */
	private void validate(BoardVO b, boolean carAgree) {
		if (WebUtil.isBlank(b.getTitle()) || WebUtil.isBlank(b.getDepartPlace())
				|| WebUtil.isBlank(b.getArrivePlace()) || WebUtil.isBlank(b.getDepartTime())) {
			throw new BizException("필수 항목을 모두 입력해 주세요.");
		}
		if (!TRANSPORTS.contains(b.getTransport()) || !DIRECTIONS.contains(b.getDirection())) {
			throw new BizException("이동수단과 방향을 선택해 주세요.");
		}
		if (!"SAME".equals(b.getGenderLimit())) {
			b.setGenderLimit("ANY");
		}
		if (b.getCapacity() < 1 || b.getCapacity() > 10) {
			throw new BizException("모집 인원은 1~10명입니다.");
		}
		if (b.getTotalCost() < 0) {
			throw new BizException("예상 비용이 올바르지 않습니다.");
		}
		if ("CAR".equals(b.getTransport()) && !carAgree) {
			throw new BizException("자차 동행은 '수익 목적 금지·실비 분담' 안내에 동의해야 합니다.");
		}

		// 공연 확인
		EventVO ev = eventDAO.findByNo(b.getEventNo());
		if (ev == null) throw new BizException("공연을 선택해 주세요.");
		if (!ev.isOpenForPot()) throw new BizException("취소·연기·종료된 공연에는 글을 쓸 수 없습니다.");

		// 출발 시간 확인 (datetime-local "2026-12-20T21:30" → "2026-12-20 21:30")
		String time = b.getDepartTime().replace('T', ' ');
		if (time.length() > 16) time = time.substring(0, 16);
		LocalDateTime depart;
		try {
			depart = LocalDateTime.parse(time, FMT);
		} catch (Exception e) {
			throw new BizException("출발 일시 형식이 올바르지 않습니다.");
		}
		if (depart.isBefore(LocalDateTime.now())) {
			throw new BizException("출발 일시는 현재 이후여야 합니다.");
		}
		LocalDateTime eventTime = LocalDateTime.parse(ev.getEventDate(), FMT);
		if (depart.isAfter(eventTime.plusHours(12))) {
			throw new BizException("출발 일시가 공연 일정과 맞지 않습니다.");
		}
		b.setDepartTime(time);

		// 금칙어·연락처 필터
		ContentFilter.check(b.getTitle(), b.getContent(), b.getDepartPlace(), b.getArrivePlace());

		// 1인당 비용 = 총비용 ÷ (모집 인원 + 작성자), 100원 단위 올림
		int people = b.getCapacity() + 1;
		int per = (int) Math.ceil(b.getTotalCost() / (double) people / 100.0) * 100;
		b.setCostPerPerson(per);
	}
}
