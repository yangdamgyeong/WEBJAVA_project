package com.buddypot.event.service;

import java.util.List;
import java.util.Set;

import com.buddypot.board.dao.BoardDAO;
import com.buddypot.board.dao.BoardDAOImpl;
import com.buddypot.event.dao.EventDAO;
import com.buddypot.event.dao.EventDAOImpl;
import com.buddypot.event.vo.EventVO;
import com.buddypot.util.BizException;
import com.buddypot.util.KopisClient;
import com.buddypot.util.WebUtil;

public class EventServiceImpl implements EventService {

	private static final Set<String> STATUSES = Set.of("SCHEDULED", "POSTPONED", "CANCELED", "ENDED");

	private EventDAO eventDAO = new EventDAOImpl();
	private BoardDAO boardDAO = new BoardDAOImpl();

	@Override
	public List<EventVO> getEventList(boolean onlyUpcoming) {
		return eventDAO.findAll(onlyUpcoming);
	}

	@Override
	public EventVO getEvent(int no) {
		EventVO ev = eventDAO.findByNo(no);
		if (ev == null) throw new BizException("존재하지 않는 공연입니다.", "/event/list.do");
		return ev;
	}

	@Override
	public void addEvent(EventVO ev) {
		if (WebUtil.isBlank(ev.getTitle()) || WebUtil.isBlank(ev.getEventDate())
				|| WebUtil.isBlank(ev.getVenue())) {
			throw new BizException("공연명·일시·장소는 필수입니다.");
		}
		ev.setEventDate(ev.getEventDate().replace('T', ' ')); // datetime-local 값 보정
		eventDAO.insert(ev);
	}

	@Override
	public int importFromKopis(String kopisKey, String keyword, int days) {
		if (WebUtil.isBlank(kopisKey)) {
			throw new BizException("WEB-INF/keys.properties 의 kopisKey 에 KOPIS 서비스키를 먼저 넣어 주세요.");
		}
		List<EventVO> fetched;
		try {
			fetched = KopisClient.fetchUpcomingConcerts(kopisKey, keyword, Math.max(1, Math.min(days, 180)), 50);
		} catch (BizException e) {
			throw e;
		} catch (Exception e) {
			e.printStackTrace();
			throw new BizException("KOPIS 에 연결하지 못했습니다. 서비스키와 인터넷 연결을 확인해 주세요.");
		}

		int added = 0;
		for (EventVO ev : fetched) {
			if (!eventDAO.existsKopisId(ev.getKopisId())) {   // 이미 가져온 공연은 건너뜀
				eventDAO.insert(ev);
				added++;
			}
		}
		return added;
	}

	@Override
	public void changeStatus(int no, String status) {
		if (!STATUSES.contains(status)) throw new BizException("잘못된 상태값입니다.");
		getEvent(no);
		eventDAO.updateStatus(no, status);

		// 공연 취소 → 해당 공연의 모집중·마감 팟 모두 취소
		// 공연 연기 → 모집중 팟은 마감
		if ("CANCELED".equals(status)) {
			boardDAO.updateStatusByEvent(no, "CANCEL", "'OPEN','CLOSED'");
		} else if ("POSTPONED".equals(status)) {
			boardDAO.updateStatusByEvent(no, "CLOSED", "'OPEN'");
		}
	}
}
