package com.buddypot.board.vo;

/** 동행 목록 검색 조건 + 페이징 */
public class BoardSearch {

	public static final int PAGE_SIZE = 9;   // 한 페이지 카드 수
	public static final int BLOCK_SIZE = 5;  // 페이지 번호 묶음

	private int eventNo;        // 0 이면 전체
	private String direction;   // GO, BACK, ROUND (빈 값이면 전체)
	private String transport;   // CAR, TAXI, ETC
	private String keyword;     // 제목·공연명
	private boolean openOnly;   // 모집중만
	private int page = 1;
	private int totalCount;

	public int getOffset() {
		return (page - 1) * PAGE_SIZE;
	}

	public int getTotalPage() {
		return Math.max(1, (int) Math.ceil(totalCount / (double) PAGE_SIZE));
	}

	public int getStartPage() {
		return (page - 1) / BLOCK_SIZE * BLOCK_SIZE + 1;
	}

	public int getEndPage() {
		return Math.min(getStartPage() + BLOCK_SIZE - 1, getTotalPage());
	}

	public int getEventNo() { return eventNo; }
	public void setEventNo(int eventNo) { this.eventNo = eventNo; }
	public String getDirection() { return direction; }
	public void setDirection(String direction) { this.direction = direction; }
	public String getTransport() { return transport; }
	public void setTransport(String transport) { this.transport = transport; }
	public String getKeyword() { return keyword; }
	public void setKeyword(String keyword) { this.keyword = keyword; }
	public boolean isOpenOnly() { return openOnly; }
	public void setOpenOnly(boolean openOnly) { this.openOnly = openOnly; }
	public int getPage() { return page; }
	public void setPage(int page) { this.page = Math.max(1, page); }
	public int getTotalCount() { return totalCount; }
	public void setTotalCount(int totalCount) { this.totalCount = totalCount; }
}
