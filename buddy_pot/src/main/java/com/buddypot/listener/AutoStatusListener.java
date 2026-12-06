package com.buddypot.listener;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import com.buddypot.board.service.BoardServiceImpl;
import com.buddypot.event.service.EventServiceImpl;
import com.buddypot.util.WebUtil;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

/**
 * SYSTEM-FUNC-01 : 서버 주기 작업
 *  - 10분마다 : 출발 시간이 지난 모집중·마감 글을 '종료'로
 *  - 하루 1번  : KOPIS 에서 다가오는 대중음악 공연 자동 가져오기 (keys.properties 에 kopisKey 가 있을 때만)
 */
@WebListener
public class AutoStatusListener implements ServletContextListener {

	private ScheduledExecutorService scheduler;

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		scheduler = Executors.newScheduledThreadPool(2);

		scheduler.scheduleAtFixedRate(() -> {
			try {
				int count = new BoardServiceImpl().finishExpired();
				if (count > 0) {
					System.out.println("[자동 종료] " + count + "건");
				}
			} catch (Exception e) {
				e.printStackTrace(); // 오류가 나도 다음 주기에 다시 시도
			}
		}, 1, 10, TimeUnit.MINUTES);

		String kopisKey = sce.getServletContext().getInitParameter("kopisKey");
		if (!WebUtil.isBlank(kopisKey)) {
			scheduler.scheduleAtFixedRate(() -> {
				try {
					int added = new EventServiceImpl().importFromKopis(kopisKey, null, 60);
					System.out.println("[KOPIS 자동 가져오기] 새 공연 " + added + "건");
				} catch (Exception e) {
					System.out.println("[KOPIS 자동 가져오기 실패] " + e.getMessage());
				}
			}, 2, 24 * 60, TimeUnit.MINUTES);
		}
	}

	@Override
	public void contextDestroyed(ServletContextEvent sce) {
		if (scheduler != null) {
			scheduler.shutdownNow();
		}
	}
}
