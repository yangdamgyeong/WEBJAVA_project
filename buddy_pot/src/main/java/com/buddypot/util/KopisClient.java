package com.buddypot.util;

import java.io.ByteArrayInputStream;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;

import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

import com.buddypot.event.vo.EventVO;

/**
 * KOPIS(공연예술통합전산망) Open API - 공연목록 조회
 *   대중음악(CCCD) 장르 중 '공연예정' 공연을 가져와 EventVO 로 바꾼다.
 *   응답은 XML : <dbs><db><mt20id/><prfnm/><prfpdfrom/><fcltynm/><poster/> ...</db></dbs>
 */
public class KopisClient {

	private static final String LIST_URL = "http://www.kopis.or.kr/openApi/restful/pblprfr";
	private static final DateTimeFormatter YMD = DateTimeFormatter.ofPattern("yyyyMMdd");

	/** 공연 시작 시간은 목록 API 에 없어서 기본값으로 넣는다 (관리자가 필요하면 수정) */
	private static final String DEFAULT_TIME = "18:00";

	/**
	 * @param key     KOPIS 서비스키
	 * @param keyword 공연명 검색어 (없으면 전체)
	 * @param days    오늘부터 며칠 뒤 공연까지
	 * @param rows    최대 몇 건
	 */
	public static List<EventVO> fetchUpcomingConcerts(String key, String keyword, int days, int rows) throws Exception {
		LocalDate today = LocalDate.now();
		StringBuilder url = new StringBuilder(LIST_URL)
				.append("?service=").append(enc(key))
				.append("&stdate=").append(today.format(YMD))
				.append("&eddate=").append(today.plusDays(days).format(YMD))
				.append("&cpage=1&rows=").append(rows)
				.append("&shcate=CCCD")      // 장르 : 대중음악
				.append("&prfstate=01");     // 상태 : 공연예정
		if (!WebUtil.isBlank(keyword)) {
			url.append("&shprfnm=").append(enc(keyword.trim()));
		}

		HttpClient client = HttpClient.newBuilder()
				.connectTimeout(Duration.ofSeconds(10))
				.followRedirects(HttpClient.Redirect.NORMAL)
				.build();
		HttpRequest req = HttpRequest.newBuilder(URI.create(url.toString()))
				.timeout(Duration.ofSeconds(15)).GET().build();
		HttpResponse<byte[]> res = client.send(req, HttpResponse.BodyHandlers.ofByteArray());
		if (res.statusCode() != 200) {
			throw new BizException("KOPIS 응답 오류 (HTTP " + res.statusCode() + ")");
		}
		return parse(res.body());
	}

	static List<EventVO> parse(byte[] xml) throws Exception {
		DocumentBuilderFactory f = DocumentBuilderFactory.newInstance();
		f.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true); // XXE 방지
		DocumentBuilder b = f.newDocumentBuilder();
		Document doc = b.parse(new ByteArrayInputStream(xml));

		List<EventVO> list = new ArrayList<>();
		NodeList dbs = doc.getElementsByTagName("db");
		for (int i = 0; i < dbs.getLength(); i++) {
			Element db = (Element) dbs.item(i);
			String id = text(db, "mt20id");
			String title = text(db, "prfnm");
			String from = text(db, "prfpdfrom");   // 2026.12.20
			if (id == null || title == null || from == null) continue;

			EventVO ev = new EventVO();
			ev.setKopisId(id);
			ev.setTitle(cut(title, 190));
			ev.setEventDate(from.replace('.', '-') + " " + DEFAULT_TIME);
			ev.setVenue(cut(text(db, "fcltynm") == null ? "장소 미정" : text(db, "fcltynm"), 190));
			ev.setCategory("콘서트");
			ev.setPoster(text(db, "poster"));
			list.add(ev);
		}
		return list;
	}

	private static String text(Element parent, String tag) {
		NodeList nl = parent.getElementsByTagName(tag);
		if (nl.getLength() == 0) return null;
		String v = nl.item(0).getTextContent();
		return v == null || v.isBlank() ? null : v.trim();
	}

	private static String cut(String s, int max) {
		return s.length() > max ? s.substring(0, max) : s;
	}

	private static String enc(String s) {
		return URLEncoder.encode(s, StandardCharsets.UTF_8);
	}
}
