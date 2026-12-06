package com.buddypot.framework;

import java.io.IOException;

import com.buddypot.controller.Controller;
import com.buddypot.util.BizException;
import com.buddypot.util.WebUtil;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletConfig;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("*.do")
public class DispatcherServlet extends HttpServlet {

	private HandlerMapping mappings;

	@Override
	public void init(ServletConfig config) throws ServletException {
		super.init(config);
		mappings = new HandlerMapping();
	}

	@Override
	protected void service(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {

		request.setCharacterEncoding("UTF-8");

		String context = request.getContextPath();
		String uri = request.getRequestURI().substring(context.length());
		System.out.println("요청 URI : " + uri);

		Controller control = mappings.getController(uri);
		if (control == null) {
			response.sendError(HttpServletResponse.SC_NOT_FOUND);
			return;
		}

		String callPage;
		try {
			callPage = control.handleRequest(request, response);
		} catch (BizException e) {
			// 업무 규칙 위반(권한 없음, 중복 신청 등) → 알림창 후 이전 페이지
			callPage = WebUtil.alert(request, e.getMessage(), e.getUrl());
		} catch (Exception e) {
			e.printStackTrace();
			request.setAttribute("msg", "처리 중 오류가 발생했습니다.");
			callPage = "/common/error.jsp";
		}

		if (callPage == null) {
			return; // 컨트롤러가 직접 응답한 경우
		}

		if (callPage.startsWith("redirect:")) {
			callPage = callPage.substring("redirect:".length());
			response.sendRedirect(context + callPage);
		} else {
			RequestDispatcher dispatcher = request.getRequestDispatcher(callPage);
			dispatcher.forward(request, response);
		}
	}
}
