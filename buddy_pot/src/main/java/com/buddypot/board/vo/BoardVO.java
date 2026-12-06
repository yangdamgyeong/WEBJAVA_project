package com.buddypot.board.vo;

/** 동행 모집글 */
public class BoardVO {

	private int no;
	private int eventNo;
	private String eventTitle;
	private String eventDate;
	private int writerNo;
	private String writerNick;
	private double writerManner;
	private String writerGender;
	private String writerAvatar;
	private String title;
	private String transport;     // CAR, TAXI, ETC
	private String direction;     // GO, BACK, ROUND
	private String departPlace;
	private String arrivePlace;
	private String departTime;    // yyyy-MM-dd HH:mm
	private int capacity;         // 모집 인원 (작성자 제외)
	private int totalCost;
	private int costPerPerson;
	private String genderLimit;   // ANY, SAME
	private String content;
	private String meetPlace;     // 수락자에게만 공개
	private String chatLink;      // 수락자에게만 공개
	private String status;        // OPEN, CLOSED, DONE, CANCEL
	private int hit;
	private String regDate;
	private int acceptedCount;

	// ---------- 화면 표시용 ----------
	public int getRemainSeats() {
		return Math.max(0, capacity - acceptedCount);
	}

	public boolean isOpen() {
		return "OPEN".equals(status);
	}

	public String getStatusName() {
		if (status == null) return "";
		switch (status) {
			case "OPEN":   return "모집중";
			case "CLOSED": return "마감";
			case "DONE":   return "종료";
			case "CANCEL": return "취소";
			default:       return status;
		}
	}

	public String getDirectionName() {
		if (direction == null) return "";
		switch (direction) {
			case "GO":    return "갈 때";
			case "BACK":  return "올 때";
			case "ROUND": return "왕복";
			default:      return direction;
		}
	}

	public String getTransportName() {
		if (transport == null) return "";
		switch (transport) {
			case "CAR":  return "자차";
			case "TAXI": return "택시";
			default:     return "기타";
		}
	}

	public String getGenderLimitName() {
		return "SAME".equals(genderLimit) ? "동성만" : "누구나";
	}

	// ---------- getter / setter ----------
	public int getNo() { return no; }
	public void setNo(int no) { this.no = no; }
	public int getEventNo() { return eventNo; }
	public void setEventNo(int eventNo) { this.eventNo = eventNo; }
	public String getEventTitle() { return eventTitle; }
	public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
	public String getEventDate() { return eventDate; }
	public void setEventDate(String eventDate) { this.eventDate = eventDate; }
	public int getWriterNo() { return writerNo; }
	public void setWriterNo(int writerNo) { this.writerNo = writerNo; }
	public String getWriterNick() { return writerNick; }
	public void setWriterNick(String writerNick) { this.writerNick = writerNick; }
	public double getWriterManner() { return writerManner; }
	public void setWriterManner(double writerManner) { this.writerManner = writerManner; }
	public String getWriterGender() { return writerGender; }
	public void setWriterGender(String writerGender) { this.writerGender = writerGender; }
	public String getWriterAvatar() { return writerAvatar; }
	public void setWriterAvatar(String writerAvatar) { this.writerAvatar = writerAvatar; }
	public String getTitle() { return title; }
	public void setTitle(String title) { this.title = title; }
	public String getTransport() { return transport; }
	public void setTransport(String transport) { this.transport = transport; }
	public String getDirection() { return direction; }
	public void setDirection(String direction) { this.direction = direction; }
	public String getDepartPlace() { return departPlace; }
	public void setDepartPlace(String departPlace) { this.departPlace = departPlace; }
	public String getArrivePlace() { return arrivePlace; }
	public void setArrivePlace(String arrivePlace) { this.arrivePlace = arrivePlace; }
	public String getDepartTime() { return departTime; }
	public void setDepartTime(String departTime) { this.departTime = departTime; }
	public int getCapacity() { return capacity; }
	public void setCapacity(int capacity) { this.capacity = capacity; }
	public int getTotalCost() { return totalCost; }
	public void setTotalCost(int totalCost) { this.totalCost = totalCost; }
	public int getCostPerPerson() { return costPerPerson; }
	public void setCostPerPerson(int costPerPerson) { this.costPerPerson = costPerPerson; }
	public String getGenderLimit() { return genderLimit; }
	public void setGenderLimit(String genderLimit) { this.genderLimit = genderLimit; }
	public String getContent() { return content; }
	public void setContent(String content) { this.content = content; }
	public String getMeetPlace() { return meetPlace; }
	public void setMeetPlace(String meetPlace) { this.meetPlace = meetPlace; }
	public String getChatLink() { return chatLink; }
	public void setChatLink(String chatLink) { this.chatLink = chatLink; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public int getHit() { return hit; }
	public void setHit(int hit) { this.hit = hit; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
	public int getAcceptedCount() { return acceptedCount; }
	public void setAcceptedCount(int acceptedCount) { this.acceptedCount = acceptedCount; }
}
