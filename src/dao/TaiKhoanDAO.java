package dao;

import java.sql.*;
import java.util.*;
import util.*;

// DAO: nơi DUY NHẤT viết SQL. Dấu ? giúp chống SQL Injection.
public class TaiKhoanDAO {

    // Trả về null nếu thành công (đã ghi Session), ngược lại trả câu báo lỗi
    public String dangNhap(String ten, String mk) throws SQLException {
        String sql = "SELECT t.*, n.hoten, n.maphong, n.trangthai AS ttnv, c.tenchucvu, p.tenphong "
                   + "FROM taikhoan t "
                   + "LEFT JOIN nhanvien n ON t.manv = n.manv "
                   + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE t.tendangnhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next() || !mk.equals(rs.getString("matkhau")))
                    return "Sai tên đăng nhập hoặc mật khẩu";
                if ("Khóa".equals(rs.getString("trangthai")))
                    return "Tài khoản đã bị khóa";
                if ("Đã nghỉ việc".equals(rs.getString("ttnv"))
                        || ("Nhân viên".equals(rs.getString("quyen")) && rs.getString("manv") == null))
                    return "Tài khoản không còn hiệu lực";
                Session.tenDangNhap = rs.getString("tendangnhap");
                Session.quyen = rs.getString("quyen");
                Session.maNV = rs.getString("manv");
                Session.hoTen = rs.getString("hoten");
                Session.maPhong = rs.getString("maphong");
                Session.chucVu = rs.getString("tenchucvu");
                Session.phongBan = rs.getString("tenphong");
                return null;
            }
        }
    }

    public List<Object[]> layDanhSach() throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT tendangnhap, quyen, manv, trangthai FROM taikhoan ORDER BY tendangnhap");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next())
                ds.add(new Object[]{rs.getString(1), rs.getString(2), rs.getString(3), rs.getString(4)});
        }
        return ds;
    }

    public List<String> layDanhSachNhanVien() throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT manv, hoten FROM nhanvien ORDER BY manv");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String ma = rs.getString("manv");
                String ten = rs.getString("hoten");
                ds.add(ten == null || ten.trim().isEmpty() ? ma : ma + " - " + ten);
            }
        }
        return ds;
    }

    public List<String> layDanhSachNhanVienChuaCoTK() throws SQLException {
        String sql = "SELECT manv, hoten FROM nhanvien "
                   + "WHERE manv NOT IN (SELECT manv FROM taikhoan WHERE manv IS NOT NULL) "
                   + "ORDER BY manv";
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String ma = rs.getString("manv");
                String ten = rs.getString("hoten");
                ds.add(ten == null || ten.trim().isEmpty() ? ma : ma + " - " + ten);
            }
        }
        return ds;
    }

    public void them(String ten, String mk, String quyen, String manv, String tt) throws SQLException {
        chay("INSERT INTO taikhoan(tendangnhap, matkhau, quyen, manv, trangthai) VALUES(?,?,?,?,?)",
             ten,mk, quyen, manv, tt);
    }

    public void sua(String ten, String quyen, String manv, String tt) throws SQLException {
        chay("UPDATE taikhoan SET quyen=?, manv=?, trangthai=? WHERE tendangnhap=?",
             quyen, manv, tt, ten);
    }

    public void doiMatKhau(String ten, String mkMoi) throws SQLException {
        chay("UPDATE taikhoan SET matkhau=? WHERE tendangnhap=?", mkMoi, ten);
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
    public Map<String, String> layThongTinChiTiet(String ten) throws SQLException {
        String sql = "SELECT t.tendangnhap, t.quyen, t.trangthai, t.manv, "
                   + "n.hoten, n.email, n.sdt, p.tenphong, c.tenchucvu "
                   + "FROM taikhoan t "
                   + "LEFT JOIN nhanvien n ON t.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                   + "WHERE t.tendangnhap = ?";
        Map<String, String> map = new LinkedHashMap<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    map.put("tendangnhap", rs.getString("tendangnhap"));
                    map.put("quyen", rs.getString("quyen"));
                    map.put("trangthai", rs.getString("trangthai"));
                    map.put("manv", rs.getString("manv"));
                    map.put("hoten", rs.getString("hoten"));
                    map.put("tenphong", rs.getString("tenphong"));
                    map.put("tenchucvu", rs.getString("tenchucvu"));
                    map.put("sdt", rs.getString("sdt"));
                    map.put("email", rs.getString("email"));
                }
            }
        }
        return map;
    }
}
