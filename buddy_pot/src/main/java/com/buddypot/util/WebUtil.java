package com.buddypot.util;

import com.buddypot.member.vo.MemberVO;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

public class WebUtil {

	/** 세션의 로그인 회원 (없으면 null) */
	public static MemberVO loginUser(HttpServletRequest request) {
		HttpSession session = request.getSession(false);
		if (session == null) return null;
		return (MemberVO) session.getAttribute("loginUser");
	}

	/** 로그인 필수 기능에서 호출 — 비로그인이면 BizException */
	public static MemberVO requireLogin(HttpServletRequest request) {
		MemberVO user = loginUser(request);
		if (user == null) {
			throw new BizException("로그인이 필요한 기능입니다.", "/member/loginForm.do");
		}
		return user;
	}

	/** 관리자 전용 기능에서 호출 */
	public static MemberVO requireAdmin(HttpServletRequest request) {
		MemberVO user = requireLogin(request);
		if (!user.isAdmin()) {
			throw new BizException("관리자만 사용할 수 있습니다.");
		}
		return user;
	}

	/** POST 요청만 허용 (삭제·상태 변경 등) */
	public static void requirePost(HttpServletRequest request) {
		if (!"POST".equalsIgnoreCase(request.getMethod())) {
			throw new BizException("잘못된 접근입니다.");
		}
	}

	/**
	 * 알림창을 띄우고 url 로 이동 (url 이 null 이면 이전 페이지)
	 * @return msg.jsp 경로 — 컨트롤러에서 그대로 return 하면 된다
	 */
	public static String alert(HttpServletRequest request, String msg, String url) {
		request.setAttribute("msg", msg);
		request.setAttribute("url", url == null ? null : request.getContextPath() + url);
		return "/common/msg.jsp";
	}

	public static int toInt(String value, int defaultValue) {
		try {
			return Integer.parseInt(value.trim());
		} catch (Exception e) {
			return defaultValue;
		}
	}

	public static boolean isBlank(String s) {
		return s == null || s.trim().isEmpty();
	}

	public static String trim(String s) {
		return s == null ? null : s.trim();
	}
}
