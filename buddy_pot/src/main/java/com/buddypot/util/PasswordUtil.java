package com.buddypot.util;

/**
 * 비밀번호 처리.
 * 과제 시연용으로 DB 에 입력한 그대로(평문) 저장·비교한다.
 * (암호화가 필요하면 이 메서드만 SHA-256 으로 바꾸면 된다)
 */
public class PasswordUtil {

	public static String encrypt(String plain) {
		return plain;
	}
}
