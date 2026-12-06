package com.buddypot.util;

import java.sql.Connection;
import java.sql.DriverManager;

public class ConnectionFactory {

	// 본인 환경에 맞게 수정 (수업 실습과 동일: Oracle Free, hr/hr)
	private static final String URL = "jdbc:oracle:thin:@localhost:1521:free";
	private static final String USER = "hr";
	private static final String PASSWORD = "hr";

	public Connection getConnection() {
		Connection conn = null;
		try {
			// 1단계 : 드라이버 로딩
			Class.forName("oracle.jdbc.driver.OracleDriver");
			// 2단계 : DB 접속
			conn = DriverManager.getConnection(URL, USER, PASSWORD);
		} catch (Exception e) {
			e.printStackTrace();
			throw new RuntimeException("DB 연결 실패", e);
		}
		return conn;
	}
}
