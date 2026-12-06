package com.buddypot.member.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Set;

import com.buddypot.member.vo.MemberVO;
import com.buddypot.util.ConnectionFactory;
import com.buddypot.util.JDBCClose;

public class MemberDAOImpl implements MemberDAO {

	private static final String SELECT =
			"select no, id, password, nickname, email, gender, intro, fav_artist, manner_score, "
			+ " role, status, avatar, to_char(reg_date, 'yyyy-mm-dd') reg_date from bp_member ";

	// exists() 에 들어올 수 있는 컬럼 (SQL 인젝션 방지용 화이트리스트)
	private static final Set<String> CHECK_COLUMNS = Set.of("id", "nickname", "email");

	@Override
	public void insert(MemberVO m) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "insert into bp_member(no, id, password, nickname, email, gender, intro, fav_artist, avatar) "
					   + " values(seq_bp_member_no.nextval, ?, ?, ?, ?, ?, ?, ?, ?) ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, m.getId());
			pstmt.setString(2, m.getPassword());
			pstmt.setString(3, m.getNickname());
			pstmt.setString(4, m.getEmail());
			pstmt.setString(5, m.getGender());
			pstmt.setString(6, m.getIntro());
			pstmt.setString(7, m.getFavArtist());
			pstmt.setString(8, m.getAvatar());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	@Override
	public MemberVO findById(String id) {
		return findOne(SELECT + " where id = ? ", id);
	}

	@Override
	public MemberVO findByNo(int no) {
		return findOne(SELECT + " where no = ? ", no);
	}

	private MemberVO findOne(String sql, Object param) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(sql);
			pstmt.setObject(1, param);
			rs = pstmt.executeQuery();
			if (rs.next()) {
				return toVO(rs);
			}
			return null;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	@Override
	public boolean exists(String column, String value) {
		if (!CHECK_COLUMNS.contains(column)) {
			throw new IllegalArgumentException(column);
		}
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement("select count(*) from bp_member where " + column + " = ? ");
			pstmt.setString(1, value);
			rs = pstmt.executeQuery();
			rs.next();
			return rs.getInt(1) > 0;
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt, rs);
		}
	}

	@Override
	public void update(MemberVO m) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "update bp_member set nickname = ?, intro = ?, fav_artist = ?, password = ?, avatar = ? "
					   + " where no = ? ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, m.getNickname());
			pstmt.setString(2, m.getIntro());
			pstmt.setString(3, m.getFavArtist());
			pstmt.setString(4, m.getPassword());
			pstmt.setString(5, m.getAvatar());
			pstmt.setInt(6, m.getNo());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	@Override
	public void addMannerScore(int memberNo, double delta) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "update bp_member set manner_score = greatest(0, least(99.9, manner_score + ?)) "
					   + " where no = ? ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setDouble(1, delta);
			pstmt.setInt(2, memberNo);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	private MemberVO toVO(ResultSet rs) throws SQLException {
		MemberVO m = new MemberVO();
		m.setNo(rs.getInt("no"));
		m.setId(rs.getString("id"));
		m.setPassword(rs.getString("password"));
		m.setNickname(rs.getString("nickname"));
		m.setEmail(rs.getString("email"));
		m.setGender(rs.getString("gender"));
		m.setIntro(rs.getString("intro"));
		m.setFavArtist(rs.getString("fav_artist"));
		m.setMannerScore(rs.getDouble("manner_score"));
		m.setRole(rs.getString("role"));
		m.setStatus(rs.getString("status"));
		m.setAvatar(rs.getString("avatar"));
		m.setRegDate(rs.getString("reg_date"));
		return m;
	}
}
