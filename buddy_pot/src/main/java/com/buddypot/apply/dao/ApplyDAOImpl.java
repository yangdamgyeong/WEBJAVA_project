package com.buddypot.apply.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.buddypot.apply.vo.ApplyVO;
import com.buddypot.util.ConnectionFactory;
import com.buddypot.util.JDBCClose;

public class ApplyDAOImpl implements ApplyDAO {

	private static final String SELECT =
			"select a.no, a.board_no, a.member_no, m.nickname member_nick, m.manner_score member_manner, m.avatar member_avatar, "
			+ "       a.message, a.status, to_char(a.reg_date, 'yyyy-mm-dd hh24:mi') reg_date, "
			+ "       b.title board_title, e.title event_title, "
			+ "       to_char(b.depart_time, 'yyyy-mm-dd hh24:mi') depart_time, b.status board_status "
			+ "  from bp_apply a "
			+ "  join bp_member m on a.member_no = m.no "
			+ "  join bp_board b on a.board_no = b.no "
			+ "  join bp_event e on b.event_no = e.no ";

	@Override
	public void insert(ApplyVO ap) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "insert into bp_apply(no, board_no, member_no, message) "
					   + " values(seq_bp_apply_no.nextval, ?, ?, ?) ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, ap.getBoardNo());
			pstmt.setInt(2, ap.getMemberNo());
			pstmt.setString(3, ap.getMessage());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	@Override
	public ApplyVO findByNo(int no) {
		List<ApplyVO> list = query(SELECT + " where a.no = ? ", no);
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public List<ApplyVO> findByBoard(int boardNo) {
		return query(SELECT + " where a.board_no = ? "
				+ " order by decode(a.status, 'ACCEPT', 0, 'WAIT', 1, 2), a.no ", boardNo);
	}

	@Override
	public ApplyVO findActive(int boardNo, int memberNo) {
		List<ApplyVO> list = query(SELECT + " where a.board_no = ? and a.member_no = ? "
				+ " and a.status in ('WAIT', 'ACCEPT') ", boardNo, memberNo);
		return list.isEmpty() ? null : list.get(0);
	}

	@Override
	public List<ApplyVO> findByMember(int memberNo) {
		return query(SELECT + " where a.member_no = ? order by a.no desc ", memberNo);
	}

	@Override
	public void updateStatus(int no, String status) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement("update bp_apply set status = ? where no = ? ");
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
	public boolean accept(int applyNo, int boardNo) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			conn.setAutoCommit(false); // 트랜잭션 시작

			// 1) 게시글 행 잠금 (동시에 두 명을 수락해서 정원을 넘는 것 방지)
			pstmt = conn.prepareStatement("select capacity from bp_board where no = ? for update");
			pstmt.setInt(1, boardNo);
			rs = pstmt.executeQuery();
			rs.next();
			int capacity = rs.getInt(1);
			rs.close();
			pstmt.close();

			// 2) 현재 수락 인원
			pstmt = conn.prepareStatement(
					"select count(*) from bp_apply where board_no = ? and status = 'ACCEPT'");
			pstmt.setInt(1, boardNo);
			rs = pstmt.executeQuery();
			rs.next();
			int accepted = rs.getInt(1);
			rs.close();
			pstmt.close();

			if (accepted >= capacity) {
				conn.rollback();
				return false;
			}

			// 3) 수락 처리
			pstmt = conn.prepareStatement(
					"update bp_apply set status = 'ACCEPT' where no = ? and status = 'WAIT'");
			pstmt.setInt(1, applyNo);
			int updated = pstmt.executeUpdate();
			pstmt.close();
			if (updated == 0) {
				conn.rollback();
				return false;
			}

			// 4) 정원 도달 시 자동 마감
			if (accepted + 1 >= capacity) {
				pstmt = conn.prepareStatement(
						"update bp_board set status = 'CLOSED' where no = ? and status = 'OPEN'");
				pstmt.setInt(1, boardNo);
				pstmt.executeUpdate();
			}

			conn.commit();
			return true;
		} catch (SQLException e) {
			JDBCClose.rollback(conn);
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	@Override
	public int countTimeConflict(int memberNo, String departTime, int excludeBoardNo) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "select count(*) from bp_apply a join bp_board b on a.board_no = b.no "
					   + " where a.member_no = ? and a.status = 'ACCEPT' and b.no <> ? "
					   + "   and b.status in ('OPEN', 'CLOSED') "
					   + "   and b.depart_time between to_date(?, 'yyyy-mm-dd hh24:mi') - 2/24 "
					   + "                         and to_date(?, 'yyyy-mm-dd hh24:mi') + 2/24 ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, memberNo);
			pstmt.setInt(2, excludeBoardNo);
			pstmt.setString(3, departTime);
			pstmt.setString(4, departTime);
			rs = pstmt.executeQuery();
			rs.next();
			return rs.getInt(1);
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	private List<ApplyVO> query(String sql, Object... params) {
		List<ApplyVO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(sql);
			for (int i = 0; i < params.length; i++) {
				pstmt.setObject(i + 1, params[i]);
			}
			rs = pstmt.executeQuery();
			while (rs.next()) {
				ApplyVO ap = new ApplyVO();
				ap.setNo(rs.getInt("no"));
				ap.setBoardNo(rs.getInt("board_no"));
				ap.setMemberNo(rs.getInt("member_no"));
				ap.setMemberNick(rs.getString("member_nick"));
				ap.setMemberManner(rs.getDouble("member_manner"));
				ap.setMemberAvatar(rs.getString("member_avatar"));
				ap.setMessage(rs.getString("message"));
				ap.setStatus(rs.getString("status"));
				ap.setRegDate(rs.getString("reg_date"));
				ap.setBoardTitle(rs.getString("board_title"));
				ap.setEventTitle(rs.getString("event_title"));
				ap.setDepartTime(rs.getString("depart_time"));
				ap.setBoardStatus(rs.getString("board_status"));
				list.add(ap);
			}
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
		return list;
	}
}
