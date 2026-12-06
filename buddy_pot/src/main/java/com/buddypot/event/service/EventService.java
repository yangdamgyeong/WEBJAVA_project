package com.buddypot.event.service;

import java.util.List;

import com.buddypot.event.vo.EventVO;

public interface EventService {

	List<EventVO> getEventList(boolean onlyUpcoming);

	EventVO getEvent(int no);

	void addEvent(EventVO event);

	void changeStatus(int no, String status);

	/** KOPIS 에서 다가오는 대중음악 공연을 가져와 새 공연만 등록 @return 새로 등록한 수 */
	int importFromKopis(String kopisKey, String keyword, int days);
}
