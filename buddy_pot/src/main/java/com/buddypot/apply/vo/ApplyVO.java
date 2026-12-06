package com.buddypot.apply.vo;

/** 동행 신청 */
public class ApplyVO {

	private int no;
	private int boardNo;
	private int memberNo;
	private String memberNick;
	private double memberManner;
	private String memberAvatar;
	private String message;
	private String status;   // WAIT, ACCEPT, REJECT, CANCEL, LATE_CANCEL
	private String regDate;

	// 내 신청 내역 화면용
	private String boardTitle;
	private String eventTitle;
	private String departTime;
	private String boardStatus;

	public boolean isActive() {
		return "WAIT".equals(status) || "ACCEPT".equals(status);
	}

	public String getStatusName() {
		if (status == null) return "";
		switch (status) {
			case "WAIT":        return "대기";
			case "ACCEPT":      return "수락";
			case "REJECT":      return "거절";
			case "CANCEL":      return "취소";
			case "LATE_CANCEL": return "늦은 취소";
			default:            return status;
		}
	}

	public int getNo() { return no; }
	public void setNo(int no) { this.no = no; }
	public int getBoardNo() { return boardNo; }
	public void setBoardNo(int boardNo) { this.boardNo = boardNo; }
	public int getMemberNo() { return memberNo; }
	public void setMemberNo(int memberNo) { this.memberNo = memberNo; }
	public String getMemberNick() { return memberNick; }
	public void setMemberNick(String memberNick) { this.memberNick = memberNick; }
	public double getMemberManner() { return memberManner; }
	public void setMemberManner(double memberManner) { this.memberManner = memberManner; }
	public String getMemberAvatar() { return memberAvatar; }
	public void setMemberAvatar(String memberAvatar) { this.memberAvatar = memberAvatar; }
	public String getMessage() { return message; }
	public void setMessage(String message) { this.message = message; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
	public String getBoardTitle() { return boardTitle; }
	public void setBoardTitle(String boardTitle) { this.boardTitle = boardTitle; }
	public String getEventTitle() { return eventTitle; }
	public void setEventTitle(String eventTitle) { this.eventTitle = eventTitle; }
	public String getDepartTime() { return departTime; }
	public void setDepartTime(String departTime) { this.departTime = departTime; }
	public String getBoardStatus() { return boardStatus; }
	public void setBoardStatus(String boardStatus) { this.boardStatus = boardStatus; }
}
