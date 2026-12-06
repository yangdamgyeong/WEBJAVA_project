package com.buddypot.member.dao;

import com.buddypot.member.vo.MemberVO;

public interface MemberDAO {

	void insert(MemberVO member);

	MemberVO findById(String id);

	MemberVO findByNo(int no);

	boolean exists(String column, String value);

	void update(MemberVO member);

	void addMannerScore(int memberNo, double delta);
}
