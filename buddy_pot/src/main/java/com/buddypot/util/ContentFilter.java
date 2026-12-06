package com.buddypot.util;

import java.util.List;
import java.util.regex.Pattern;

/**
 * 금칙어 · 연락처 · 계좌번호 차단 필터.
 * 글/댓글/신청 메시지 저장 전에 check() 를 호출한다.
 */
public class ContentFilter {

	// 휴대폰 번호 (010-1234-5678, 01012345678, 010 1234 5678 …)
	private static final Pattern PHONE = Pattern.compile("01[016789][-.\\s]?\\d{3,4}[-.\\s]?\\d{4}");
	// 계좌번호 형태 (123-456-789012 …)
	private static final Pattern ACCOUNT = Pattern.compile("\\d{2,6}-\\d{2,6}-\\d{2,8}");

	// 금칙어 (향후 관리자 화면에서 DB 관리로 확장)
	private static final List<String> BAN_WORDS = List.of(
			"선입금", "입금먼저", "입금 먼저", "계좌로", "송금 먼저", "웃돈", "대리 예매");

	/** 문제가 있으면 BizException 을 던진다. */
	public static void check(String... texts) {
		for (String text : texts) {
			if (text == null) continue;
			if (PHONE.matcher(text).find()) {
				throw new BizException("연락처(전화번호)는 작성할 수 없습니다. 수락 후 오픈채팅을 이용하세요.");
			}
			if (ACCOUNT.matcher(text).find()) {
				throw new BizException("계좌번호는 작성할 수 없습니다. 선입금 요구는 금지되어 있습니다.");
			}
			for (String word : BAN_WORDS) {
				if (text.contains(word)) {
					throw new BizException("금칙어가 포함되어 있습니다 : " + word);
				}
			}
		}
	}
}
