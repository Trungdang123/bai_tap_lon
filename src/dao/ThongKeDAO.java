/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.*;
import util.DBConnection;

public class ThongKeDAO {

    // Lấy 4 con số tổng quan
    public int demTongNhanVien() throws SQLException {
        return dem("SELECT COUNT(*) FROM nhanvien");
    }

    public int demNhanVienDangLam() throws SQLException {
        return dem("SELECT COUNT(*) FROM nhanvien WHERE trangthai <> 'Đã nghỉ việc' OR trangthai IS NULL");
    }

    public int demNhanVienDaNghi() throws SQLException {
        return dem("SELECT COUNT(*) FROM nhanvien WHERE trangthai = 'Đã nghỉ việc'");
    }

    public int demTongTaiKhoan() throws SQLException {
        return dem("SELECT COUNT(*) FROM taikhoan");
    }

    public double tongQuyLuongThang(int thang, int nam) throws SQLException {
        String sql = "SELECT COALESCE(SUM(tongluong), 0) FROM bangluong WHERE thang = ? AND nam = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    public double tongTienKhenThuong(int thang, int nam) throws SQLException {
        String sql = "SELECT COALESCE(SUM(sotien), 0) FROM khenthuong_kyluat "
                   + "WHERE loai = 'Khen thưởng' AND MONTH(ngayquyetdinh) = ? AND YEAR(ngayquyetdinh) = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getDouble(1) : 0;
            }
        }
    }

    public int demUngVien() throws SQLException {
        return dem("SELECT COUNT(*) FROM ungvien");
    }

    public int demTinDangTuyen() throws SQLException {
        return dem("SELECT COUNT(*) FROM tuyendung WHERE trangthai = 'Đang tuyển'");
    }

    // ---- Dữ liệu 3 biểu đồ ----
    public Map<String, Integer> nhanSuTheoPhongBan() throws SQLException {
        String sql = "SELECT p.tenphong, COUNT(n.manv) "
                   + "FROM phongban p LEFT JOIN nhanvien n ON p.maphong = n.maphong "
                   + "GROUP BY p.maphong, p.tenphong";
        return layMapInt(sql);
    }

    public Map<String, Integer> tyLeGioiTinh() throws SQLException {
        return layMapInt("SELECT gioitinh, COUNT(*) FROM nhanvien GROUP BY gioitinh");
    }

    public Map<String, Double> thongKeKhenThuongKyLuat(int thang, int nam) throws SQLException {
        String sql = "SELECT loai, COALESCE(SUM(sotien), 0) FROM khenthuong_kyluat "
                   + "WHERE MONTH(ngayquyetdinh) = ? AND YEAR(ngayquyetdinh) = ? "
                   + "GROUP BY loai";
        Map<String, Double> map = new LinkedHashMap<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    map.put(rs.getString(1), rs.getDouble(2));
                }
            }
        }
        return map;
    }

    // ---- Danh sách phòng ban cho combobox ----
    public List<String> layTenPhongBan() throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT tenphong FROM phongban ORDER BY maphong");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) ds.add(rs.getString(1));
        }
        return ds;
    }

    // ---- Dữ liệu 4 bảng báo cáo ----
    public List<Object[]> bangNhanSu(String tenPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, n.gioitinh, p.tenphong, c.tenchucvu, n.trangthai "
                   + "FROM nhanvien n "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                   + (tenPhong == null ? "" : "WHERE p.tenphong = ? ")
                   + "ORDER BY n.manv";
        return layBang(sql, tenPhong == null ? new Object[0] : new Object[]{tenPhong});
    }

    public List<Object[]> bangLuong(int thang, int nam, String tenPhong) throws SQLException {
        String sql = "SELECT b.manv, n.hoten, b.songaycong, b.luongcoban, b.phucap, b.thuong, b.khautru, b.tongluong "
                   + "FROM bangluong b "
                   + "JOIN nhanvien n ON b.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE b.thang = ? AND b.nam = ? "
                   + (tenPhong == null ? "" : "AND p.tenphong = ? ")
                   + "ORDER BY b.manv";
        return layBang(sql, tenPhong == null ? new Object[]{thang, nam} : new Object[]{thang, nam, tenPhong});
    }

    public List<Object[]> bangChamCong(int thang, int nam, String tenPhong) throws SQLException {
        String sql = "SELECT c.manv, n.hoten, c.ngay, c.giovao, c.giora, c.trangthai "
                   + "FROM chamcong c "
                   + "JOIN nhanvien n ON c.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE MONTH(c.ngay) = ? AND YEAR(c.ngay) = ? "
                   + (tenPhong == null ? "" : "AND p.tenphong = ? ")
                   + "ORDER BY c.ngay, c.manv";
        return layBang(sql, tenPhong == null ? new Object[]{thang, nam} : new Object[]{thang, nam, tenPhong});
    }

    public List<Object[]> bangKTKL(int thang, int nam, String tenPhong) throws SQLException {
        String sql = "SELECT k.manv, n.hoten, k.loai, k.ngayquyetdinh, k.hinhthuc, k.sotien "
                   + "FROM khenthuong_kyluat k "
                   + "JOIN nhanvien n ON k.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE MONTH(k.ngayquyetdinh) = ? AND YEAR(k.ngayquyetdinh) = ? "
                   + (tenPhong == null ? "" : "AND p.tenphong = ? ")
                   + "ORDER BY k.ngayquyetdinh DESC";
        return layBang(sql, tenPhong == null ? new Object[]{thang, nam} : new Object[]{thang, nam, tenPhong});
    }
    // Thống kê số lượng nhân viên theo trạng thái (cho biểu đồ tròn)
    public Map<String, Integer> thongKeNhanVienTheoTrangThai() throws SQLException {
        String sql = "SELECT COALESCE(trangthai, 'Chưa rõ'), COUNT(*) FROM nhanvien GROUP BY trangthai";
        return layMap(sql);
    }

    // Thống kê số lượng tài khoản theo quyền (cho biểu đồ cột)
    public Map<String, Integer> thongKeTaiKhoanTheoQuyen() throws SQLException {
        String sql = "SELECT quyen, COUNT(*) FROM taikhoan GROUP BY quyen";
        return layMap(sql);
    }

    private int dem(String sql) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    private Map<String, Integer> layMap(String sql) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                map.put(rs.getString(1), rs.getInt(2));
            }
        }
        return map;
    }
    private List<Object[]> layBang(String sql, Object... thamSo) throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) ps.setObject(i + 1, thamSo[i]);
            try (ResultSet rs = ps.executeQuery()) {
                int soCot = rs.getMetaData().getColumnCount();
                while (rs.next()) {
                    Object[] dong = new Object[soCot];
                    for (int i = 0; i < soCot; i++) dong[i] = rs.getObject(i + 1);
                    ds.add(dong);
                }
            }
        }
        return ds;
    }
    private Map<String, Integer> layMapInt(String sql) throws SQLException {
        Map<String, Integer> map = new LinkedHashMap<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) map.put(rs.getString(1), rs.getInt(2));
        }
        return map;
    }
}
