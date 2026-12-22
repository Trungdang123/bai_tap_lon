package dao;

import java.sql.*;
import java.util.*;
import util.*;

// DAO: nơi DUY NHẤT viết SQL. Dấu ? giúp chống SQL Injection.
public class TaiKhoanDAO {

    // Trả về null nếu thành công (đã ghi Session), ngược lại trả câu báo lỗi
    public String dangNhap(String ten, String mk) throws SQLException {
        String sql = "SELECT t.*, n.trangthai AS ttnv FROM taikhoan t "
                   + "LEFT JOIN nhanvien n ON t.manv = n.manv WHERE t.tendangnhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !MatKhau.kiemTra(mk, rs.getString("matkhau")))
                    return "Sai tên đăng nhập hoặc mật khẩu";
                if ("Khóa".equals(rs.getString("trangthai")))
                    return "Tài khoản đã bị khóa";
                if ("Đã nghỉ việc".equals(rs.getString("ttnv"))
                        || ("Nhân viên".equals(rs.getString("quyen")) && rs.getString("manv") == null))
                    return "Tài khoản không còn hiệu lực";
                Session.tenDangNhap = rs.getString("tendangnhap");
                Session.quyen = rs.getString("quyen");
                return null;
            }
        }
    }

    public List<Object[]> layDanhSach() throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT tendangnhap, quyen, manv, trangthai FROM taikhoan");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                ds.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        }
        return ds;
    }

    public List<String> layMaNhanVien() throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT manv FROM nhanvien ORDER BY manv");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(rs.getString(1));
        }
        return ds;
    }

    public void them(String ten, String mk, String quyen, String manv, String tt) throws SQLException {
        chay("INSERT INTO taikhoan(tendangnhap, matkhau, quyen, manv, trangthai) VALUES(?,?,?,?,?)",
             ten, MatKhau.bam(mk), quyen, manv, tt);
    }

    public void sua(String ten, String quyen, String manv, String tt) throws SQLException {
        chay("UPDATE taikhoan SET quyen=?, manv=?, trangthai=? WHERE tendangnhap=?",
             quyen, manv, tt, ten);
    }

    public void doiMatKhau(String ten, String mkMoi) throws SQLException {
        chay("UPDATE taikhoan SET matkhau=? WHERE tendangnhap=?", MatKhau.bam(mkMoi), ten);
    }

    public void xoa(String ten) throws SQLException {
        chay("DELETE FROM taikhoan WHERE tendangnhap=?", ten);
    }

    // Hàm dùng chung cho INSERT, UPDATE, DELETE
    private void chay(String sql, String... thamSo) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) ps.setString(i + 1, thamSo[i]);
            ps.executeUpdate();
        }
    }
    public String layThongTin(String ten) throws SQLException {
        String sql = "SELECT t.quyen, n.hoten, n.email, n.sdt FROM taikhoan t "
                   + "LEFT JOIN nhanvien n ON t.manv = n.manv WHERE t.tendangnhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "Không tìm thấy tài khoản";
                return "<html>Tên đăng nhập: " + ten
                     + "<br>Quyền: " + rs.getString("quyen")
                     + "<br>Họ tên: " + Objects.toString(rs.getString("hoten"), "-")
                     + "<br>Email: " + Objects.toString(rs.getString("email"), "-")
                     + "<br>SĐT: " + Objects.toString(rs.getString("sdt"), "-") + "</html>";
            }
            }
    }
}
