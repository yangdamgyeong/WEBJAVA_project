package com.buddypot.member.vo;

import java.io.Serializable;

public class MemberVO implements Serializable {

	private static final long serialVersionUID = 1L;

	private int no;
	private String id;
	private String password;
	private String nickname;
	private String email;
	private String gender;      // M, F
	private String intro;
	private String favArtist;
	private double mannerScore;
	private String role;        // U(일반), A(관리자)
	private String status;      // ACTIVE, SUSPENDED, WITHDRAWN
	private String regDate;
	private String avatar;       // 프로필 동물 이모지

	public boolean isAdmin() {
		return "A".equals(role);
	}

	public String getGenderName() {
		return "M".equals(gender) ? "남성" : "여성";
	}

	public int getNo() { return no; }
	public void setNo(int no) { this.no = no; }
	public String getId() { return id; }
	public void setId(String id) { this.id = id; }
	public String getPassword() { return password; }
	public void setPassword(String password) { this.password = password; }
	public String getNickname() { return nickname; }
	public void setNickname(String nickname) { this.nickname = nickname; }
	public String getEmail() { return email; }
	public void setEmail(String email) { this.email = email; }
	public String getGender() { return gender; }
	public void setGender(String gender) { this.gender = gender; }
	public String getIntro() { return intro; }
	public void setIntro(String intro) { this.intro = intro; }
	public String getFavArtist() { return favArtist; }
	public void setFavArtist(String favArtist) { this.favArtist = favArtist; }
	public double getMannerScore() { return mannerScore; }
	public void setMannerScore(double mannerScore) { this.mannerScore = mannerScore; }
	public String getRole() { return role; }
	public void setRole(String role) { this.role = role; }
	public String getStatus() { return status; }
	public void setStatus(String status) { this.status = status; }
	public String getAvatar() { return avatar; }
	public void setAvatar(String avatar) { this.avatar = avatar; }
	public String getRegDate() { return regDate; }
	public void setRegDate(String regDate) { this.regDate = regDate; }

	@Override
	public String toString() {
		return "MemberVO [no=" + no + ", id=" + id + ", nickname=" + nickname + ", role=" + role + "]";
	}
}
