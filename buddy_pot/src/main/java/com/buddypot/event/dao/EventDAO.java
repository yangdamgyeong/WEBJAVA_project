package com.buddypot.event.dao;

import java.util.List;

import com.buddypot.event.vo.EventVO;

public interface EventDAO {

	/** @param onlyUpcoming true 면 예정·연기 공연만 */
	List<EventVO> findAll(boolean onlyUpcoming);

	EventVO findByNo(int no);

	void insert(EventVO event);

	void updateStatus(int no, String status);

	boolean existsKopisId(String kopisId);
}
