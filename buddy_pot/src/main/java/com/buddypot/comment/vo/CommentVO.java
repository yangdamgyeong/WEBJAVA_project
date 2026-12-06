package com.buddypot.comment.vo;

public class CommentVO {

	private int no;
	private int boardNo;
	private int writerNo;
	private String writerNick;
	private String writerAvatar;
	private String content;
	private String deleted;   // Y, N
	private String regDate;

	public boolean isRemoved() {
		return "Y".equals(deleted);
	}

	public int getNo() { return no; }
	public void setNo(int no) { this.no = no; }
	public int getBoardNo() { return boardNo; }
	public void setBoardNo(int boardNo) { this.boardNo = boardNo; }
	public int getWriterNo() { return writerNo; }
	public void setWriterNo(int writerNo) { this.writerNo = writerNo; }
	public String getWriterNick() { return writerNick; }
	public void setWriterNick(String writerNick) { this.writerNick = writerNick; }
	public String getWriterAvatar() { return writerAvatar; }
	public void setWriterAvatar(String writerAvatar) { this.writerAvatar = writerAvatar; }
	public String getContent() { return content; }
	public void setContent(String content) { this.content = content; }
	public String getDeleted() { return deleted; }
	public void setDeleted(String deleted) { this.deleted = deleted; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }
}
