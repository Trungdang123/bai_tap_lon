package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;

public class LuongDAO {

    // maNV = null thì lấy tất cả
    public void laydanhsach(DefaultTableModel model, String maNV) throws SQLException {
        String sql = "SELECT b.id, b.manv, n.hoten, b.thang, b.nam, b.luongcoban, b.songaycong, "
                + "b.phucap, b.thuong, b.khautru, b.tongluong "
                + "FROM bangluong b LEFT JOIN nhanvien n ON b.manv = n.manv "
                + (maNV == null ? "" : "WHERE b.manv = ? ")
                + "ORDER BY b.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (maNV != null) ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] dong = new Object[11];
                    for (int i = 0; i < 11; i++) {
                        boolean laTien = i == 5 || i >= 7;
                        if (laTien) {
                            BigDecimal v = rs.getBigDecimal(i + 1);
                            dong[i] = v == null ? "0"
                                    : v.setScale(0, RoundingMode.HALF_UP).toPlainString();
                        } else {
                            dong[i] = rs.getString(i + 1);
                        }
                    }
                    model.addRow(dong);
                }
            }
        }
    }

    // d: manv, thang, nam, luongcoban, songaycong, phucap, thuong, khautru, tongluong
    public int them(String[] d, String hoTen) throws SQLException {
        String sqlLuong = "INSERT INTO bangluong(manv,thang,nam,luongcoban,songaycong,"
                + "phucap,thuong,khautru,tongluong) VALUES(?,?,?,?,?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false); // lưu cả hai bảng, hoặc không lưu gì
            try {
                boolean daCo;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM nhanvien WHERE manv=?")) {
                    ps.setString(1, d[0]);
                    try (ResultSet rs = ps.executeQuery()) {
                        daCo = rs.next();
                    }
                }
                if (!daCo) {
                    if (hoTen.isEmpty()) {
                        throw new SQLException("Nhân viên mới, hãy nhập họ tên.");
                    }
                    try (PreparedStatement ps = c.prepareStatement(
                            "INSERT INTO nhanvien(manv,hoten) VALUES(?,?)")) {
                        ps.setString(1, d[0]);
                        ps.setString(2, hoTen);
                        ps.executeUpdate();
                    }
                }
                int kq;
                try (PreparedStatement ps = c.prepareStatement(sqlLuong)) {
                    ganThamSo(ps, d);
                    kq = ps.executeUpdate();
                }
                c.commit();
                return kq;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            } finally {
                c.setAutoCommit(true);
            }
        }
    }

    public int sua(String id, String[] d) throws SQLException {
        String sql = "UPDATE bangluong SET manv=?,thang=?,nam=?,luongcoban=?,songaycong=?,"
                + "phucap=?,thuong=?,khautru=?,tongluong=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ganThamSo(ps, d);
            ps.setInt(10, Integer.parseInt(id));
            return ps.executeUpdate();
        }
    }

    public int xoa(String id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM bangluong WHERE id=?")) {
            ps.setInt(1, Integer.parseInt(id));
            return ps.executeUpdate();
        }
    }

    private void ganThamSo(PreparedStatement ps, String[] d) throws SQLException {
        ps.setString(1, d[0]);
        for (int i = 1; i < 9; i++) ps.setBigDecimal(i + 1, new BigDecimal(d[i]));
    }
}