package dao;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;

public class ChamcongDAO {

    // maNV = null thì lấy tất cả
    public void laydanhsach(DefaultTableModel model, String maNV) throws SQLException {
        String sql = "SELECT c.id, c.manv, n.hoten, c.ngay, c.giovao, c.giora, "
                + "c.trangthai, c.ghichu FROM chamcong c "
                + "LEFT JOIN nhanvien n ON c.manv = n.manv "
                + (maNV == null ? "" : "WHERE c.manv = ? ")
                + "ORDER BY c.id";
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            if (maNV != null) ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] dong = new Object[8];
                    for (int i = 0; i < 8; i++) dong[i] = rs.getString(i + 1);
                    model.addRow(dong);
                }
            }
        }
    }

    // d: manv, ngay, giovao, giora, trangthai, ghichu (giờ có thể null)
    public int them(String[] d, String hoTen) throws SQLException {
        try (Connection con = DBConnection.getConnection()) {
            con.setAutoCommit(false);
            try {
                boolean daCo;
                try (PreparedStatement ps = con.prepareStatement(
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
                    try (PreparedStatement ps = con.prepareStatement(
                            "INSERT INTO nhanvien(manv,hoten) VALUES(?,?)")) {
                        ps.setString(1, d[0]);
                        ps.setString(2, hoTen);
                        ps.executeUpdate();
                    }
                }
                int kq;
                try (PreparedStatement ps = con.prepareStatement(
                        "INSERT INTO chamcong(manv,ngay,giovao,giora,trangthai,ghichu) "
                        + "VALUES(?,?,?,?,?,?)")) {
                    ganThamSo(ps, d);
                    kq = ps.executeUpdate();
                }
                con.commit();
                return kq;
            } catch (SQLException e) {
                con.rollback();
                throw e;
            } finally {
                con.setAutoCommit(true);
            }
        }
    }

    public int sua(String id, String[] d) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(
                     "UPDATE chamcong SET manv=?,ngay=?,giovao=?,giora=?,trangthai=?,"
                     + "ghichu=? WHERE id=?")) {
            ganThamSo(ps, d);
            ps.setInt(7, Integer.parseInt(id));
            return ps.executeUpdate();
        }
    }

    public int xoa(String id) throws SQLException {
        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement("DELETE FROM chamcong WHERE id=?")) {
            ps.setInt(1, Integer.parseInt(id));
            return ps.executeUpdate();
        }
    }

    private void ganThamSo(PreparedStatement ps, String[] d) throws SQLException {
        for (int i = 0; i < 6; i++) ps.setString(i + 1, d[i]);
    }
}