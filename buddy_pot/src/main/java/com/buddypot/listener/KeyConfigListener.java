package com.buddypot.listener;

import java.io.InputStream;
import java.util.Properties;

import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;

/**
 * 외부 API 키 불러오기
 *  - /WEB-INF/keys.properties 를 읽어서 context-param 처럼 등록한다.
 *  - 그래서 JSP 는 ${initParam.kakaoJsKey}, 자바는 getInitParameter("kopisKey") 로 그대로 읽는다.
 *  - keys.properties 는 git 에 올리지 않는다 (.gitignore). keys.properties.example 을 복사해서 만든다.
 *  - 다른 리스너보다 먼저 실행되도록 web.xml 에 등록한다 (@WebListener 쓰지 않음).
 */
public class KeyConfigListener implements ServletContextListener {

	private static final String PATH = "/WEB-INF/keys.properties";

	@Override
	public void contextInitialized(ServletContextEvent sce) {
		ServletContext ctx = sce.getServletContext();

		try (InputStream in = ctx.getResourceAsStream(PATH)) {
			if (in == null) {
				System.out.println("[키 설정] " + PATH + " 없음 → 카카오맵·KOPIS 기능 꺼짐");
				return;
			}
			Properties props = new Properties();
			props.load(in);
			for (String name : props.stringPropertyNames()) {
				String value = props.getProperty(name).trim();
				if (!value.isEmpty()) {
					ctx.setInitParameter(name, value);
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
	}
}
