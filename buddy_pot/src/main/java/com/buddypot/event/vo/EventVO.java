package com.buddypot.event.vo;

public class EventVO {

	private int no;
	private String title;
	private String eventDate;   // yyyy-MM-dd HH:mm
	private String venue;
	private String category;
	private String status;      // SCHEDULED, POSTPONED, CANCELED, ENDED
	private int potCount;       // 모집중인 팟 수
	private String kopisId;     // KOPIS 공연 ID (자동 가져온 공연만)
	private String poster;      // 포스터 이미지 URL

	public String getStatusName() {
		if (status == null) return "";
		switch (status) {
			case "SCHEDULED": return "예정";
			case "POSTPONED": return "연기";
			case "CANCELED":  return "취소";
			case "ENDED":     return "종료";
			default:          return status;
		}
	}

	/** 새 팟을 만들 수 있는 공연인지 */
	public boolean isOpenForPot() {
		return "SCHEDULED".equals(status);
	}

	public int getNo() { return no; }
	public void setNo(int no) { this.no = no; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getEventDate() { return eventDate; }
	public void setEventDate(String eventDate) { this.eventDate = eventDate; }
	public String getVenue() { return venue; }
	public void setVenue(String venue) { this.venue = venue; }
	public String getCategory() { return category; }
	public void setCategory(String category) { this.category = category; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getKopisId() { return kopisId; }
	public void setKopisId(String kopisId) { this.kopisId = kopisId; }
	public String getPoster() { return poster; }
	public void setPoster(String poster) { this.poster = poster; }
	public int getPotCount() { return potCount; }
	public void setPotCount(int potCount) { this.potCount = potCount; }
}
