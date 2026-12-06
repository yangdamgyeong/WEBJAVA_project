package com.buddypot.member.service;

import com.buddypot.member.vo.MemberVO;

public interface MemberService {

	void join(MemberVO member, String passwordConfirm, boolean agree);

	MemberVO login(String id, String password);

	MemberVO getMember(int no);

	MemberVO modify(MemberVO loginUser, String nickname, String intro, String favArtist,
			String avatar, String currentPassword, String newPassword);
}
