package com.buddypot.util;

/**
 * 업무 규칙 위반 시 던지는 예외.
 * DispatcherServlet 이 잡아서 메시지를 alert 로 보여주고
 * url 이 있으면 그곳으로, 없으면 이전 페이지로 돌려보낸다.
 */
public class BizException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	private final String url;

	public BizException(String message) {
		this(message, null);
	}

	public BizException(String message, String url) {
		super(message);
		this.url = url;
	}

	public String getUrl() {
		return url;
	}
}
