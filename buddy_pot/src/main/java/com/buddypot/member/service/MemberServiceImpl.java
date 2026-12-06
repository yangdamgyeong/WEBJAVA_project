package com.buddypot.member.service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.buddypot.member.dao.MemberDAO;
import com.buddypot.member.dao.MemberDAOImpl;
import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.AvatarUtil;
import com.buddypot.util.BizException;
import com.buddypot.util.PasswordUtil;
import com.buddypot.util.WebUtil;

public class MemberServiceImpl implements MemberService {

	private static final int MAX_FAIL = 5;
	private static final long LOCK_MILLIS = 5 * 60 * 1000L; // 5분

	// 아이디별 연속 로그인 실패 기록 {실패 횟수, 마지막 실패 시각}
	private static final Map<String, long[]> FAIL_MAP = new ConcurrentHashMap<>();

	private MemberDAO memberDAO = new MemberDAOImpl();

	@Override
	public void join(MemberVO m, String passwordConfirm, boolean agree) {
		// 1) 필수값 · 형식 검증
		if (WebUtil.isBlank(m.getId()) || WebUtil.isBlank(m.getPassword())
				|| WebUtil.isBlank(m.getNickname()) || WebUtil.isBlank(m.getEmail())
				|| WebUtil.isBlank(m.getGender())) {
			throw new BizException("필수 항목을 모두 입력해 주세요.");
		}
		if (!agree) {
			throw new BizException("이용 수칙(필수)에 동의해야 가입할 수 있습니다.");
		}
		if (!m.getId().matches("^[a-zA-Z0-9_]{4,20}$")) {
			throw new BizException("아이디는 영문·숫자·_ 4~20자로 입력해 주세요.");
		}
		if (m.getPassword().length() < 8) {
			throw new BizException("비밀번호는 8자 이상이어야 합니다.");
		}
		if (!m.getPassword().equals(passwordConfirm)) {
			throw new BizException("비밀번호 확인이 일치하지 않습니다.");
		}
		if (!m.getEmail().matches("^[\\w.+-]+@[\\w-]+\\.[\\w.]+$")) {
			throw new BizException("이메일 형식이 올바르지 않습니다.");
		}
		if (!"M".equals(m.getGender()) && !"F".equals(m.getGender())) {
			throw new BizException("성별을 선택해 주세요.");
		}

		// 2) 중복 검사
		if (memberDAO.exists("id", m.getId())) throw new BizException("이미 사용 중인 아이디입니다.");
		if (memberDAO.exists("nickname", m.getNickname())) throw new BizException("이미 사용 중인 닉네임입니다.");
		if (memberDAO.exists("email", m.getEmail())) throw new BizException("이미 가입된 이메일입니다.");

		// 3) 프로필 이모지는 목록에 있는 것만 허용
		m.setAvatar(AvatarUtil.normalize(m.getAvatar()));

		// 4) 비밀번호 암호화 후 저장
		m.setPassword(PasswordUtil.encrypt(m.getPassword()));
		memberDAO.insert(m);
	}

	@Override
	public MemberVO login(String id, String password) {
		if (WebUtil.isBlank(id) || WebUtil.isBlank(password)) {
			throw new BizException("아이디와 비밀번호를 입력해 주세요.");
		}

		// 연속 5회 실패 시 5분 제한
		long[] fail = FAIL_MAP.get(id);
		if (fail != null && fail[0] >= MAX_FAIL) {
			long remain = LOCK_MILLIS - (System.currentTimeMillis() - fail[1]);
			if (remain > 0) {
				throw new BizException("로그인 5회 실패로 " + (remain / 60000 + 1) + "분 후에 다시 시도할 수 있습니다.");
			}
			FAIL_MAP.remove(id);
		}

		MemberVO member = memberDAO.findById(id);

		// 탈퇴 회원은 존재하지 않는 계정으로 처리
		if (member == null || "WITHDRAWN".equals(member.getStatus())
				|| !member.getPassword().equals(PasswordUtil.encrypt(password))) {
			FAIL_MAP.merge(id, new long[] { 1, System.currentTimeMillis() },
					(o, n) -> new long[] { o[0] + 1, n[1] });
			throw new BizException("아이디 또는 비밀번호가 올바르지 않습니다.");
		}
		if ("SUSPENDED".equals(member.getStatus())) {
			throw new BizException("정지된 계정입니다. 관리자에게 문의하세요.");
		}

		FAIL_MAP.remove(id);
		member.setPassword(null); // 세션에는 비밀번호를 올리지 않는다
		return member;
	}

	@Override
	public MemberVO getMember(int no) {
		MemberVO m = memberDAO.findByNo(no);
		if (m != null) m.setPassword(null);
		return m;
	}

	@Override
	public MemberVO modify(MemberVO loginUser, String nickname, String intro, String favArtist,
			String avatar, String currentPassword, String newPassword) {

		MemberVO saved = memberDAO.findByNo(loginUser.getNo());

		if (WebUtil.isBlank(currentPassword)
				|| !saved.getPassword().equals(PasswordUtil.encrypt(currentPassword))) {
			throw new BizException("현재 비밀번호가 일치하지 않습니다.");
		}
		if (WebUtil.isBlank(nickname)) {
			throw new BizException("닉네임을 입력해 주세요.");
		}
		if (!nickname.equals(saved.getNickname()) && memberDAO.exists("nickname", nickname)) {
			throw new BizException("이미 사용 중인 닉네임입니다.");
		}

		saved.setNickname(nickname);
		saved.setIntro(intro);
		saved.setFavArtist(favArtist);
		saved.setAvatar(AvatarUtil.normalize(avatar));
		if (!WebUtil.isBlank(newPassword)) {
			if (newPassword.length() < 8) throw new BizException("새 비밀번호는 8자 이상이어야 합니다.");
			saved.setPassword(PasswordUtil.encrypt(newPassword));
		}
		memberDAO.update(saved);

		saved.setPassword(null);
		return saved; // 세션 갱신용
	}
}
