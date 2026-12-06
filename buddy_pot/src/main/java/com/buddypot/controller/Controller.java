package com.buddypot.controller;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public interface Controller {

	/**
	 * @return 이동할 JSP 경로, 또는 "redirect:/xxx.do"
	 */
	String handleRequest(HttpServletRequest request, HttpServletResponse response)
			throws Exception;
}
