package dao;

import java.sql.*;
import java.util.*;
import util.DBConnection;

public class ThongKeDAO {

    public int demTongNhanVien() throws SQLException {
        String sql = "SELECT COUNT(*) FROM nhanvien";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demNhanVienDangLam() throws SQLException {
        String sql = "SELECT COUNT(*) FROM nhanvien WHERE trangthai <> 'Đã nghỉ việc' OR trangthai IS NULL";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demNhanVienDaNghi() throws SQLException {
        String sql = "SELECT COUNT(*) FROM nhanvien WHERE trangthai = 'Đã nghỉ việc'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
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
        String sql = "SELECT COUNT(*) FROM ungvien";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demTinDangTuyen() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tuyendung WHERE trangthai = 'Đang tuyển'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public List<String> layTenPhongBan() throws SQLException {
        List<String> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT tenphong FROM phongban ORDER BY maphong");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(rs.getString(1));
            }
        }
        return ds;
    }

    public List<Object[]> bangNhanSu(String tenPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, n.gioitinh, p.tenphong, c.tenchucvu, n.trangthai "
                   + "FROM nhanvien n "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                   + (tenPhong == null ? "" : "WHERE p.tenphong = ? ")
                   + "ORDER BY n.manv";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (tenPhong != null) {
                ps.setString(1, tenPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3),
                        rs.getObject(4), rs.getObject(5), rs.getObject(6)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> bangLuong(int thang, int nam, String tenPhong) throws SQLException {
        String sql = "SELECT b.manv, n.hoten, b.songaycong, b.luongcoban, b.phucap, b.thuong, b.khautru, b.tongluong "
                   + "FROM bangluong b "
                   + "JOIN nhanvien n ON b.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE b.thang = ? AND b.nam = ? "
                   + (tenPhong == null ? "" : "AND p.tenphong = ? ")
                   + "ORDER BY b.manv";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            if (tenPhong != null) {
                ps.setString(3, tenPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3), rs.getObject(4),
                        rs.getObject(5), rs.getObject(6), rs.getObject(7), rs.getObject(8)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> bangChamCong(int thang, int nam, String tenPhong) throws SQLException {
        String sql = "SELECT cc.manv, n.hoten, cc.ngay, cc.giovao, cc.giora, cc.trangthai "
                   + "FROM chamcong cc "
                   + "JOIN nhanvien n ON cc.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE MONTH(cc.ngay) = ? AND YEAR(cc.ngay) = ? "
                   + (tenPhong == null ? "" : "AND p.tenphong = ? ")
                   + "ORDER BY cc.ngay DESC, cc.manv";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            if (tenPhong != null) {
                ps.setString(3, tenPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3),
                        rs.getObject(4), rs.getObject(5), rs.getObject(6)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> bangKTKL(int thang, int nam, String tenPhong) throws SQLException {
        String sql = "SELECT k.manv, n.hoten, k.loai, k.ngayquyetdinh, k.hinhthuc, k.sotien "
                   + "FROM khenthuong_kyluat k "
                   + "JOIN nhanvien n ON k.manv = n.manv "
                   + "LEFT JOIN phongban p ON n.maphong = p.maphong "
                   + "WHERE MONTH(k.ngayquyetdinh) = ? AND YEAR(k.ngayquyetdinh) = ? "
                   + (tenPhong == null ? "" : "AND p.tenphong = ? ")
                   + "ORDER BY k.ngayquyetdinh DESC";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, thang);
            ps.setInt(2, nam);
            if (tenPhong != null) {
                ps.setString(3, tenPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3),
                        rs.getObject(4), rs.getObject(5), rs.getObject(6)
                    });
                }
            }
        }
        return ds;
    }
}
