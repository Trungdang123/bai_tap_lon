package dao;

import java.sql.*;
import java.util.*;
import util.*;


public class TaiKhoanDAO {

    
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

    public List<String[]> layDanhSachNhanVien() throws SQLException {
        List<String[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                 "SELECT manv, hoten FROM nhanvien ORDER BY manv");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new String[]{rs.getString("manv"), rs.getString("hoten")});
            }
        }
        return ds;
    }

    public List<String[]> layDanhSachNhanVienChuaCoTK() throws SQLException {
        String sql = "SELECT manv, hoten FROM nhanvien "
                   + "WHERE manv NOT IN (SELECT manv FROM taikhoan WHERE manv IS NOT NULL) "
                   + "ORDER BY manv";
        List<String[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new String[]{rs.getString("manv"), rs.getString("hoten")});
            }
        }
        return ds;
    }

    public void them(String ten, String mk, String quyen, String manv, String tt) throws SQLException {
        String sql = "INSERT INTO taikhoan(tendangnhap, matkhau, quyen, manv, trangthai) VALUES(?,?,?,?,?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.setString(2, mk);
            ps.setString(3, quyen);
            ps.setString(4, manv);
            ps.setString(5, tt);
            ps.executeUpdate();
        }
    }

    public void sua(String ten, String quyen, String manv, String tt) throws SQLException {
        String sql = "UPDATE taikhoan SET quyen=?, manv=?, trangthai=? WHERE tendangnhap=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, quyen);
            ps.setString(2, manv);
            ps.setString(3, tt);
            ps.setString(4, ten);
            ps.executeUpdate();
        }
    }

    public void doiMatKhau(String ten, String mkMoi) throws SQLException {
        String sql = "UPDATE taikhoan SET matkhau=? WHERE tendangnhap=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mkMoi);
            ps.setString(2, ten);
            ps.executeUpdate();
        }
    }

    public void xoa(String ten) throws SQLException {
        String sql = "DELETE FROM taikhoan WHERE tendangnhap=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            ps.executeUpdate();
        }
    }

    public String[] layThongTinChiTiet(String ten) throws SQLException {
        String sql = "SELECT t.tendangnhap, t.quyen, t.trangthai, t.manv, "
                   + "n.hoten, p.tenphong, c.tenchucvu, n.sdt, n.email "
                   + "FROM taikhoan t "
                   + "LEFT JOIN nhanvien n ON t.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                   + "WHERE t.tendangnhap = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ten);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{
                        rs.getString("tendangnhap"),
                        rs.getString("quyen"),
                        rs.getString("trangthai"),
                        rs.getString("manv"),
                        rs.getString("hoten"),
                        rs.getString("tenphong"),
                        rs.getString("tenchucvu"),
                        rs.getString("sdt"),
                        rs.getString("email")
                    };
                }
            }
        }
        return null;
    }
}
