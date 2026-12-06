package com.buddypot.board.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.buddypot.board.vo.BoardSearch;
import com.buddypot.board.vo.BoardVO;
import com.buddypot.util.ConnectionFactory;
import com.buddypot.util.JDBCClose;
import com.buddypot.util.WebUtil;

public class BoardDAOImpl implements BoardDAO {

	private static final String SELECT =
			"select b.no, b.event_no, e.title event_title, "
			+ "       to_char(e.event_date, 'yyyy-mm-dd hh24:mi') event_date, "
			+ "       b.writer_no, m.nickname writer_nick, m.manner_score writer_manner, m.gender writer_gender, m.avatar writer_avatar, "
			+ "       b.title, b.transport, b.direction, b.depart_place, b.arrive_place, "
			+ "       to_char(b.depart_time, 'yyyy-mm-dd hh24:mi') depart_time, "
			+ "       b.capacity, b.total_cost, b.cost_per_person, b.gender_limit, b.content, "
			+ "       b.meet_place, b.chat_link, b.status, b.hit, "
			+ "       to_char(b.reg_date, 'yyyy-mm-dd') reg_date, "
			+ "       (select count(*) from bp_apply a where a.board_no = b.no and a.status = 'ACCEPT') accepted_count "
			+ "  from bp_board b "
			+ "  join bp_event e on b.event_no = e.no "
			+ "  join bp_member m on b.writer_no = m.no ";

	// ------------------------------------------------------------
	// 목록 / 검색
	// ------------------------------------------------------------
	@Override
	public List<BoardVO> findList(BoardSearch s) {
		List<Object> params = new ArrayList<>();
		String sql = SELECT + where(s, params)
				   + " order by case when b.status = 'OPEN' then 0 else 1 end, b.no desc "
				   + " offset ? rows fetch next ? rows only ";
		params.add(s.getOffset());
		params.add(BoardSearch.PAGE_SIZE);
		return query(sql, params.toArray());
	}

	@Override
	public int count(BoardSearch s) {
		List<Object> params = new ArrayList<>();
		String sql = "select count(*) from bp_board b join bp_event e on b.event_no = e.no "
				   + where(s, params);
		return queryInt(sql, params.toArray());
	}

	/** 검색 조건 → where 절 (값은 모두 ? 바인딩) */
	private String where(BoardSearch s, List<Object> params) {
		StringBuilder sb = new StringBuilder(" where b.status <> 'CANCEL' ");
		if (s.getEventNo() > 0) {
			sb.append(" and b.event_no = ? ");
			params.add(s.getEventNo());
		}
		if (!WebUtil.isBlank(s.getDirection())) {
			sb.append(" and b.direction = ? ");
			params.add(s.getDirection());
		}
		if (!WebUtil.isBlank(s.getTransport())) {
			sb.append(" and b.transport = ? ");
			params.add(s.getTransport());
		}
		if (!WebUtil.isBlank(s.getKeyword())) {
			sb.append(" and (b.title like ? or e.title like ? or b.depart_place like ?) ");
			String kw = "%" + s.getKeyword().trim() + "%";
			params.add(kw);
			params.add(kw);
			params.add(kw);
		}
		if (s.isOpenOnly()) {
			sb.append(" and b.status = 'OPEN' ");
		}
		return sb.toString();
	}

	@Override
	public BoardVO findByNo(int no) {
		List<BoardVO> list = query(SELECT + " where b.no = ? ", no);
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public List<BoardVO> findByWriter(int writerNo) {
		return query(SELECT + " where b.writer_no = ? order by b.no desc ", writerNo);
	}

	@Override
	public List<BoardVO> findByEvent(int eventNo) {
		return query(SELECT + " where b.event_no = ? and b.status <> 'CANCEL' "
				+ " order by b.depart_time ", eventNo);
	}

	@Override
	public List<BoardVO> findSimilar(int eventNo, String direction, int excludeNo) {
		return query(SELECT + " where b.event_no = ? and b.direction = ? and b.no <> ? "
				+ " and b.status = 'OPEN' order by b.depart_time fetch first 3 rows only ",
				eventNo, direction, excludeNo);
	}

	@Override
	public int countTodayByWriter(int writerNo) {
		return queryInt("select count(*) from bp_board where writer_no = ? "
				+ " and reg_date >= trunc(sysdate) ", writerNo);
	}

	@Override
	public boolean existsActive(int writerNo, int eventNo, String direction) {
		return queryInt("select count(*) from bp_board where writer_no = ? and event_no = ? "
				+ " and direction = ? and status in ('OPEN', 'CLOSED') ",
				writerNo, eventNo, direction) > 0;
	}

	// ------------------------------------------------------------
	// 등록 / 수정 / 삭제
	// ------------------------------------------------------------
	@Override
	public void insert(BoardVO b) {
		String sql = "insert into bp_board(no, event_no, writer_no, title, transport, direction, "
				   + " depart_place, arrive_place, depart_time, capacity, total_cost, cost_per_person, "
				   + " gender_limit, content, meet_place, chat_link) "
				   + " values(seq_bp_board_no.nextval, ?, ?, ?, ?, ?, ?, ?, "
				   + " to_date(?, 'yyyy-mm-dd hh24:mi'), ?, ?, ?, ?, ?, ?, ?) ";
		update(sql, b.getEventNo(), b.getWriterNo(), b.getTitle(), b.getTransport(), b.getDirection(),
				b.getDepartPlace(), b.getArrivePlace(), b.getDepartTime(), b.getCapacity(),
				b.getTotalCost(), b.getCostPerPerson(), b.getGenderLimit(), b.getContent(),
				b.getMeetPlace(), b.getChatLink());
	}

	@Override
	public void update(BoardVO b) {
		String sql = "update bp_board set event_no = ?, title = ?, transport = ?, direction = ?, "
				   + " depart_place = ?, arrive_place = ?, depart_time = to_date(?, 'yyyy-mm-dd hh24:mi'), "
				   + " capacity = ?, total_cost = ?, cost_per_person = ?, gender_limit = ?, content = ?, "
				   + " meet_place = ?, chat_link = ? "
				   + " where no = ? ";
		update(sql, b.getEventNo(), b.getTitle(), b.getTransport(), b.getDirection(),
				b.getDepartPlace(), b.getArrivePlace(), b.getDepartTime(), b.getCapacity(),
				b.getTotalCost(), b.getCostPerPerson(), b.getGenderLimit(), b.getContent(),
				b.getMeetPlace(), b.getChatLink(), b.getNo());
	}

	@Override
	public void delete(int no) {
		// 댓글·신청은 ON DELETE CASCADE 로 함께 삭제
		update("delete from bp_board where no = ? ", no);
	}

	@Override
	public void increaseHit(int no) {
		update("update bp_board set hit = hit + 1 where no = ? ", no);
	}

	@Override
	public void updateStatus(int no, String status) {
		update("update bp_board set status = ? where no = ? ", status, no);
	}

	@Override
	public void updateStatusByEvent(int eventNo, String status, String fromStatuses) {
		update("update bp_board set status = ? where event_no = ? and status in (" + fromStatuses + ") ",
				status, eventNo);
	}

	@Override
	public int finishExpired() {
		return update("update bp_board set status = 'DONE' "
				+ " where status in ('OPEN', 'CLOSED') and depart_time < sysdate ");
	}

	// ------------------------------------------------------------
	// JDBC 공통 처리
	// ------------------------------------------------------------
	private List<BoardVO> query(String sql, Object... params) {
		List<BoardVO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(sql);
			bind(pstmt, params);
			rs = pstmt.executeQuery();
			while (rs.next()) {
				list.add(toVO(rs));
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
		return list;
	}

	private int queryInt(String sql, Object... params) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(sql);
			bind(pstmt, params);
			rs = pstmt.executeQuery();
			rs.next();
			return rs.getInt(1);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	private int update(String sql, Object... params) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(sql);
			bind(pstmt, params);
			return pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	private void bind(PreparedStatement pstmt, Object... params) throws SQLException {
		for (int i = 0; i < params.length; i++) {
			if (params[i] == null) {
				pstmt.setNull(i + 1, java.sql.Types.VARCHAR);
			} else {
				pstmt.setObject(i + 1, params[i]);
			}
		}
	}

	private BoardVO toVO(ResultSet rs) throws SQLException {
		BoardVO b = new BoardVO();
		b.setNo(rs.getInt("no"));
		b.setEventNo(rs.getInt("event_no"));
		b.setEventTitle(rs.getString("event_title"));
		b.setEventDate(rs.getString("event_date"));
		b.setWriterNo(rs.getInt("writer_no"));
		b.setWriterNick(rs.getString("writer_nick"));
		b.setWriterManner(rs.getDouble("writer_manner"));
		b.setWriterGender(rs.getString("writer_gender"));
		b.setWriterAvatar(rs.getString("writer_avatar"));
		b.setTitle(rs.getString("title"));
		b.setTransport(rs.getString("transport"));
		b.setDirection(rs.getString("direction"));
		b.setDepartPlace(rs.getString("depart_place"));
		b.setArrivePlace(rs.getString("arrive_place"));
		b.setDepartTime(rs.getString("depart_time"));
		b.setCapacity(rs.getInt("capacity"));
		b.setTotalCost(rs.getInt("total_cost"));
		b.setCostPerPerson(rs.getInt("cost_per_person"));
		b.setGenderLimit(rs.getString("gender_limit"));
		b.setContent(rs.getString("content"));
		b.setMeetPlace(rs.getString("meet_place"));
		b.setChatLink(rs.getString("chat_link"));
		b.setStatus(rs.getString("status"));
		b.setHit(rs.getInt("hit"));
		b.setRegDate(rs.getString("reg_date"));
		b.setAcceptedCount(rs.getInt("accepted_count"));
		return b;
	}
}
