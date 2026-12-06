package com.buddypot.util;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 프로필로 고를 수 있는 동물 이모지 목록.
 * (이모지 목록 사이트의 '동물 및 자연' 분류를 참고해서 그룹으로 나눔)
 */
public class AvatarUtil {

	public static final String DEFAULT = "🐰";

	private static final Map<String, List<String>> GROUPS = new LinkedHashMap<>();

	static {
		GROUPS.put("포유류", List.of("🐰", "🐇", "🐶", "🐱", "🐻", "🐼", "🐨", "🦊", "🐯", "🦁",
				"🐹", "🐭", "🐮", "🐷", "🐵", "🦝", "🦔", "🐺", "🦄"));
		GROUPS.put("새", List.of("🐥", "🐤", "🐧", "🦆", "🦉", "🦜", "🐦", "🦩", "🐓"));
		GROUPS.put("바다", List.of("🐬", "🐳", "🐠", "🐙", "🦭", "🦀", "🐢", "🦦"));
		GROUPS.put("곤충·기타", List.of("🐸", "🐝", "🦋", "🐞", "🐌", "🦖", "🐲"));
	}

	/** 화면의 이모지 선택기용 (그룹명 → 이모지 목록) */
	public static Map<String, List<String>> getGroups() {
		return GROUPS;
	}

	public static List<String> getAll() {
		List<String> all = new ArrayList<>();
		GROUPS.values().forEach(all::addAll);
		return all;
	}

	/** 목록에 있는 이모지만 허용, 아니면 기본값 */
	public static String normalize(String emoji) {
		if (emoji == null) return DEFAULT;
		emoji = emoji.trim();
		return getAll().contains(emoji) ? emoji : DEFAULT;
	}
}
