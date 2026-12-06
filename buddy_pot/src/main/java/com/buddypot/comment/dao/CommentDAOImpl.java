package com.buddypot.comment.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.buddypot.comment.vo.CommentVO;
import com.buddypot.util.ConnectionFactory;
import com.buddypot.util.JDBCClose;

public class CommentDAOImpl implements CommentDAO {

	private static final String SELECT =
			"select c.no, c.board_no, c.writer_no, m.nickname writer_nick, m.avatar writer_avatar, c.content, c.deleted, "
			+ "       to_char(c.reg_date, 'yyyy-mm-dd hh24:mi') reg_date "
			+ "  from bp_comment c join bp_member m on c.writer_no = m.no ";

	@Override
	public void insert(CommentVO c) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			String sql = "insert into bp_comment(no, board_no, writer_no, content) "
					   + " values(seq_bp_comment_no.nextval, ?, ?, ?) ";
			pstmt = conn.prepareStatement(sql);
			pstmt.setInt(1, c.getBoardNo());
			pstmt.setInt(2, c.getWriterNo());
			pstmt.setString(3, c.getContent());
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	@Override
	public List<CommentVO> findByBoard(int boardNo) {
		List<CommentVO> list = new ArrayList<>();
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(SELECT + " where c.board_no = ? order by c.no ");
			pstmt.setInt(1, boardNo);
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
	public CommentVO findByNo(int no) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		ResultSet rs = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement(SELECT + " where c.no = ? ");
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
	public void softDelete(int no) {
		Connection conn = null;
		PreparedStatement pstmt = null;
		try {
			conn = new ConnectionFactory().getConnection();
			pstmt = conn.prepareStatement("update bp_comment set deleted = 'Y' where no = ? ");
			pstmt.setInt(1, no);
			pstmt.executeUpdate();
		} catch (SQLException e) {
			throw new RuntimeException(e);
		} finally {
			JDBCClose.close(conn, pstmt);
		}
	}

	private CommentVO toVO(ResultSet rs) throws SQLException {
		CommentVO c = new CommentVO();
		c.setNo(rs.getInt("no"));
		c.setBoardNo(rs.getInt("board_no"));
		c.setWriterNo(rs.getInt("writer_no"));
		c.setWriterNick(rs.getString("writer_nick"));
		c.setWriterAvatar(rs.getString("writer_avatar"));
		c.setContent(rs.getString("content"));
		c.setDeleted(rs.getString("deleted"));
		c.setRegDate(rs.getString("reg_date"));
		return c;
	}
}
