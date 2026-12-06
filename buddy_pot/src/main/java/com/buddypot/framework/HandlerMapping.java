package com.buddypot.framework;

import java.util.HashMap;
import java.util.Map;

import com.buddypot.controller.*;

public class HandlerMapping {

	private Map<String, Controller> mappings;

	public HandlerMapping() {
		mappings = new HashMap<String, Controller>();

		// 메인
		mappings.put("/main.do", new MainController());

		// 회원
		mappings.put("/member/joinForm.do", new MemberJoinFormController());
		mappings.put("/member/join.do", new MemberJoinController());
		mappings.put("/member/loginForm.do", new LoginFormController());
		mappings.put("/member/login.do", new LoginProcessController());
		mappings.put("/member/logout.do", new LogoutController());
		mappings.put("/member/myPage.do", new MyPageController());
		mappings.put("/member/modifyForm.do", new MemberModifyFormController());
		mappings.put("/member/modify.do", new MemberModifyController());

		// 공연
		mappings.put("/event/list.do", new EventListController());
		mappings.put("/event/detail.do", new EventDetailController());
		mappings.put("/admin/event/writeForm.do", new AdminEventWriteFormController());
		mappings.put("/admin/event/write.do", new AdminEventWriteController());
		mappings.put("/admin/event/status.do", new AdminEventStatusController());
		mappings.put("/admin/event/import.do", new AdminEventImportController());

		// 동행 글
		mappings.put("/board/list.do", new BoardListController());
		mappings.put("/board/detail.do", new BoardDetailController());
		mappings.put("/board/writeForm.do", new BoardWriteFormController());
		mappings.put("/board/write.do", new BoardWriteController());
		mappings.put("/board/modifyForm.do", new BoardModifyFormController());
		mappings.put("/board/modify.do", new BoardModifyController());
		mappings.put("/board/delete.do", new BoardDeleteController());
		mappings.put("/board/status.do", new BoardStatusController());

		// 댓글
		mappings.put("/comment/write.do", new CommentWriteController());
		mappings.put("/comment/delete.do", new CommentDeleteController());

		// 동행 신청
		mappings.put("/apply/request.do", new ApplyRequestController());
		mappings.put("/apply/decide.do", new ApplyDecideController());
		mappings.put("/apply/cancel.do", new ApplyCancelController());
	}

	public Controller getController(String uri) {
		return mappings.get(uri);
	}
}
