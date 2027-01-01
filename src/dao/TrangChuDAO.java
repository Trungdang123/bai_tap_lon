package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

public class TrangChuDAO {

    public int demNhanVienDangLam(String maPhong) throws SQLException {
        String sql = maPhong == null
                ? "SELECT COUNT(*) FROM nhanvien WHERE trangthai <> 'Đã nghỉ việc' OR trangthai IS NULL"
                : "SELECT COUNT(*) FROM nhanvien WHERE maphong = ? AND (trangthai <> 'Đã nghỉ việc' OR trangthai IS NULL)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (maPhong != null) {
                ps.setString(1, maPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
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

    public int demUngVienChoPV() throws SQLException {
        String sql = "SELECT COUNT(*) FROM phongvan WHERE ketqua = 'Chưa phỏng vấn'";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demUngVienChuaXepLich() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ungvien WHERE mauv NOT IN (SELECT mauv FROM phongvan)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demTinSapHetHan() throws SQLException {
        String sql = "SELECT COUNT(*) FROM tuyendung WHERE trangthai = 'Đang tuyển' "
                + "AND ngayketthuc BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demChamCongHomNay(String maPhong) throws SQLException {
        String sql = maPhong == null
                ? "SELECT COUNT(*) FROM chamcong WHERE ngay = CURDATE()"
                : "SELECT COUNT(*) FROM chamcong c JOIN nhanvien n ON c.manv = n.manv "
                + "WHERE c.ngay = CURDATE() AND n.maphong = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (maPhong != null) {
                ps.setString(1, maPhong);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int demNgayCongThang(String maNV) throws SQLException {
        String sql = "SELECT COUNT(*) FROM chamcong WHERE manv = ? "
                + "AND MONTH(ngay) = MONTH(CURDATE()) AND YEAR(ngay) = YEAR(CURDATE())";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int demKhenThuongThang(String maNV) throws SQLException {
        String sql = "SELECT COUNT(*) FROM khenthuong_kyluat WHERE manv = ? AND loai = 'Khen thưởng' "
                + "AND MONTH(ngayquyetdinh) = MONTH(CURDATE()) AND YEAR(ngayquyetdinh) = YEAR(CURDATE())";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public String[] chamCongHomNayCuaNV(String maNV) throws SQLException {
        String sql = "SELECT giovao, trangthai FROM chamcong WHERE manv = ? AND ngay = CURDATE() LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new String[]{rs.getString("giovao"), rs.getString("trangthai")};
                }
            }
        }
        return null;
    }

    public List<Object[]> lichPhongVanHomNay() throws SQLException {
        String sql = "SELECT pv.ngayphongvan, u.hoten, t.tenvitri, pv.ketqua "
                + "FROM phongvan pv "
                + "JOIN ungvien u ON pv.mauv = u.mauv "
                + "LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "WHERE DATE(pv.ngayphongvan) = CURDATE() "
                + "ORDER BY pv.ngayphongvan LIMIT 8";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new Object[]{rs.getObject(1), rs.getString(2), rs.getString(3), rs.getString(4)});
            }
        }
        return ds;
    }

    public List<Object[]> chamCongPhongHomNay(String maPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, c.tenchucvu, cc.giovao, cc.trangthai "
                + "FROM nhanvien n "
                + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                + "LEFT JOIN chamcong cc ON n.manv = cc.manv AND cc.ngay = CURDATE() "
                + "WHERE n.maphong = ? AND (n.trangthai <> 'Đã nghỉ việc' OR n.trangthai IS NULL) "
                + "ORDER BY n.manv LIMIT 10";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> chamCongCaNhanGanDay(String maNV) throws SQLException {
        String sql = "SELECT ngay, giovao, giora, trangthai "
                + "FROM chamcong WHERE manv = ? ORDER BY ngay DESC LIMIT 7";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getString(2), rs.getString(3), rs.getString(4)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> ungVienMoiNop() throws SQLException {
        String sql = "SELECT u.hoten, t.tenvitri, u.ngaynophoso "
                + "FROM ungvien u LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "ORDER BY u.ngaynophoso DESC, u.mauv DESC LIMIT 6";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new Object[]{rs.getString(1), rs.getString(2), rs.getObject(3)});
            }
        }
        return ds;
    }

    public List<Object[]> nhanVienPhongBan(String maPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, c.tenchucvu, n.ngayvaolam "
                + "FROM nhanvien n LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                + "WHERE n.maphong = ? AND (n.trangthai <> 'Đã nghỉ việc' OR n.trangthai IS NULL) "
                + "ORDER BY n.ngayvaolam DESC, n.manv DESC LIMIT 6";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3), rs.getObject(4)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> tinTuyenDungDangMo() throws SQLException {
        String sql = "SELECT t.tenvitri, p.tenphong, t.soluong, t.ngayketthuc "
                + "FROM tuyendung t LEFT JOIN phongban p ON t.maphong = p.maphong "
                + "WHERE t.trangthai = 'Đang tuyển' "
                + "ORDER BY t.ngayketthuc ASC LIMIT 5";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new Object[]{
                    rs.getString(1), rs.getString(2), rs.getInt(3), rs.getObject(4)
                });
            }
        }
        return ds;
    }

    public List<Object[]> khenThuongPhongBan(String maPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, k.loai, k.lydo, k.sotien "
                + "FROM khenthuong_kyluat k JOIN nhanvien n ON k.manv = n.manv "
                + "WHERE n.maphong = ? ORDER BY k.ngayquyetdinh DESC, k.id DESC LIMIT 5";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maPhong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3),
                        rs.getString(4), rs.getString(5)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> khenThuongCaNhan(String maNV) throws SQLException {
        String sql = "SELECT loai, lydo, sotien, ngayquyetdinh "
                + "FROM khenthuong_kyluat WHERE manv = ? "
                + "ORDER BY ngayquyetdinh DESC, id DESC LIMIT 5";
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getString(1), rs.getString(2), rs.getString(3), rs.getObject(4)
                    });
                }
            }
        }
        return ds;
    }
}
