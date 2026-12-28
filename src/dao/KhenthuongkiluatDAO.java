package dao;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.*;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;

public class KhenthuongkiluatDAO {

    // maNV = null thì lấy tất cả
    public void laydanhsach(DefaultTableModel model, String maNV) throws SQLException {
        String sql = "SELECT k.id, k.manv, n.hoten, k.loai, k.ngayquyetdinh, k.lydo, "
                + "k.hinhthuc, k.sotien FROM khenthuong_kyluat k "
                + "LEFT JOIN nhanvien n ON k.manv = n.manv "
                + (maNV == null ? "" : "WHERE k.manv = ? ")
                + "ORDER BY k.id";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (maNV != null) ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] dong = new Object[8];
                    for (int i = 0; i < 7; i++) dong[i] = rs.getString(i + 1);
                    BigDecimal tien = rs.getBigDecimal(8);
                    dong[7] = tien == null ? "0"
                            : tien.setScale(0, RoundingMode.HALF_UP).toPlainString();
                    model.addRow(dong);
                }
            }
        }
    }

    // d: manv, loai, ngayquyetdinh, lydo, hinhthuc, sotien
    public int them(String[] d, String hoTen) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            c.setAutoCommit(false);
            try {
                boolean daCo;
                try (PreparedStatement ps = c.prepareStatement(
                        "SELECT 1 FROM nhanvien WHERE manv=?")) {
                    ps.setString(1, d[0]);
                    try (ResultSet rs = ps.executeQuery()) {
                        daCo = rs.next();
                    }
                }
                if (!daCo) { // nhân viên mới thì tạo trước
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
                try (PreparedStatement ps = c.prepareStatement(
                        "INSERT INTO khenthuong_kyluat(manv,loai,ngayquyetdinh,lydo,"
                        + "hinhthuc,sotien) VALUES(?,?,?,?,?,?)")) {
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
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE khenthuong_kyluat SET manv=?,loai=?,ngayquyetdinh=?,lydo=?,"
                     + "hinhthuc=?,sotien=? WHERE id=?")) {
            ganThamSo(ps, d);
            ps.setInt(7, Integer.parseInt(id));
            return ps.executeUpdate();
        }
    }

    public int xoa(String id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "DELETE FROM khenthuong_kyluat WHERE id=?")) {
            ps.setInt(1, Integer.parseInt(id));
            return ps.executeUpdate();
        }
    }

    private void ganThamSo(PreparedStatement ps, String[] d) throws SQLException {
        for (int i = 0; i < 5; i++) ps.setString(i + 1, d[i]);
        ps.setBigDecimal(6, new BigDecimal(d[5]));
    }
}