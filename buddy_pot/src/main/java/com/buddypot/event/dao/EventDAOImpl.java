package com.buddypot.event.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.buddypot.event.vo.EventVO;
import com.buddypot.util.ConnectionFactory;
import com.buddypot.util.JDBCClose;

public class EventDAOImpl implements EventDAO {

	private static final String SELECT =
			"select e.no, e.title, to_char(e.event_date, 'yyyy-mm-dd hh24:mi') event_date, "
			+ "       e.venue, e.category, e.status, e.kopis_id, e.poster, "
			+ "       (select count(*) from bp_board b where b.event_no = e.no and b.status = 'OPEN') pot_count "
			+ "  from bp_event e ";

	@Override
	public List<EventVO> findAll(boolean onlyUpcoming) {
		List<EventVO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = SELECT;
			if (onlyUpcoming) {
				sql += " where e.status in ('SCHEDULED', 'POSTPONED') and e.event_date >= trunc(sysdate) ";
			}
			sql += " order by e.event_date ";
			pstmt = conn.prepareStatement(sql);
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

	@Override
	public EventVO findByNo(int no) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(SELECT + " where e.no = ? ");
			pstmt.setInt(1, no);
			rs = pstmt.executeQuery();
			return rs.next() ? toVO(rs) : null;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	@Override
	public void insert(EventVO ev) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "insert into bp_event(no, title, event_date, venue, category, kopis_id, poster) "
					   + " values(seq_bp_event_no.nextval, ?, to_date(?, 'yyyy-mm-dd hh24:mi'), ?, ?, ?, ?) ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, ev.getTitle());
			pstmt.setString(2, ev.getEventDate());
			pstmt.setString(3, ev.getVenue());
			pstmt.setString(4, ev.getCategory());
			pstmt.setString(5, ev.getKopisId());
			pstmt.setString(6, ev.getPoster());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	@Override
	public void updateStatus(int no, String status) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement("update bp_event set status = ? where no = ? ");
			pstmt.setString(1, status);
			pstmt.setInt(2, no);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	@Override
	public boolean existsKopisId(String kopisId) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement("select count(*) from bp_event where kopis_id = ? ");
			pstmt.setString(1, kopisId);
			rs = pstmt.executeQuery();
			rs.next();
			return rs.getInt(1) > 0;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	private EventVO toVO(ResultSet rs) throws SQLException {
		EventVO ev = new EventVO();
		ev.setNo(rs.getInt("no"));
		ev.setTitle(rs.getString("title"));
		ev.setEventDate(rs.getString("event_date"));
		ev.setVenue(rs.getString("venue"));
		ev.setCategory(rs.getString("category"));
		ev.setStatus(rs.getString("status"));
		ev.setPotCount(rs.getInt("pot_count"));
		ev.setKopisId(rs.getString("kopis_id"));
		ev.setPoster(rs.getString("poster"));
		return ev;
	}
}
