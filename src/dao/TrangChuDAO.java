package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

/**
 * DAO cung cấp dữ liệu thật cho màn hình Trang chủ theo 3 cấp quyền:
 * Ban lãnh đạo (Admin/Giám đốc), Cấp quản lý (Trưởng/Phó phòng, Trưởng nhóm), và Cá nhân.
 */
public class TrangChuDAO {

    // ---- Hàm dùng chung ----
    public int dem(String sql, Object... thamSo) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setObject(i + 1, thamSo[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    private List<Object[]> truyVan(String sql, int soCot, Object... thamSo) throws SQLException {
        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < thamSo.length; i++) {
                ps.setObject(i + 1, thamSo[i]);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Object[] dong = new Object[soCot];
                    for (int i = 0; i < soCot; i++) {
                        String val = rs.getString(i + 1);
                        dong[i] = (val == null || val.isEmpty()) ? "-" : val;
                    }
                    ds.add(dong);
                }
            }
        }
        return ds;
    }

    // ---- Số liệu tóm tắt cho Banner ----
    public int demNhanVienDangLam(String maPhong) throws SQLException {
        if (maPhong == null) {
            return dem("SELECT COUNT(*) FROM nhanvien WHERE trangthai <> 'Đã nghỉ việc' OR trangthai IS NULL");
        }
        return dem("SELECT COUNT(*) FROM nhanvien WHERE maphong = ? AND (trangthai <> 'Đã nghỉ việc' OR trangthai IS NULL)", maPhong);
    }

    public int demTinDangTuyen() throws SQLException {
        return dem("SELECT COUNT(*) FROM tuyendung WHERE trangthai = 'Đang tuyển'");
    }

    public int demUngVienChoPV() throws SQLException {
        return dem("SELECT COUNT(*) FROM phongvan WHERE ketqua = 'Chưa phỏng vấn'");
    }

    public int demUngVienChuaXepLich() throws SQLException {
        return dem("SELECT COUNT(*) FROM ungvien WHERE mauv NOT IN (SELECT mauv FROM phongvan)");
    }

    public int demTinSapHetHan() throws SQLException {
        return dem("SELECT COUNT(*) FROM tuyendung WHERE trangthai = 'Đang tuyển' "
                + "AND ngayketthuc BETWEEN CURDATE() AND DATE_ADD(CURDATE(), INTERVAL 7 DAY)");
    }

    public int demChamCongHomNay(String maPhong) throws SQLException {
        if (maPhong == null) {
            return dem("SELECT COUNT(*) FROM chamcong WHERE ngay = CURDATE()");
        }
        return dem("SELECT COUNT(*) FROM chamcong c JOIN nhanvien n ON c.manv = n.manv "
                + "WHERE c.ngay = CURDATE() AND n.maphong = ?", maPhong);
    }

    public int demNgayCongThang(String maNV) throws SQLException {
        return dem("SELECT COUNT(*) FROM chamcong WHERE manv = ? "
                + "AND MONTH(ngay) = MONTH(CURDATE()) AND YEAR(ngay) = YEAR(CURDATE())", maNV);
    }

    public int demKhenThuongThang(String maNV) throws SQLException {
        return dem("SELECT COUNT(*) FROM khenthuong_kyluat WHERE manv = ? AND loai = 'Khen thưởng' "
                + "AND MONTH(ngayquyetdinh) = MONTH(CURDATE()) AND YEAR(ngayquyetdinh) = YEAR(CURDATE())", maNV);
    }

    public String trangThaiChamCongHomNay(String maNV) throws SQLException {
        String sql = "SELECT giovao, trangthai FROM chamcong WHERE manv = ? AND ngay = CURDATE() LIMIT 1";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maNV);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return "Chưa chấm công hôm nay";
                String gio = rs.getString("giovao");
                String tt = rs.getString("trangthai");
                return "Đã chấm công lúc " + (gio == null ? "--:--" : gio) + (tt == null ? "" : " (" + tt + ")");
            }
        }
    }

    // ---- Bảng chính (trái trên) ----
    public List<Object[]> lichPhongVanHomNay() throws SQLException {
        String sql = "SELECT DATE_FORMAT(pv.ngayphongvan, '%H:%i'), u.hoten, t.tenvitri, pv.ketqua "
                + "FROM phongvan pv "
                + "JOIN ungvien u ON pv.mauv = u.mauv "
                + "LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "WHERE DATE(pv.ngayphongvan) = CURDATE() "
                + "ORDER BY pv.ngayphongvan LIMIT 8";
        return truyVan(sql, 4);
    }

    public List<Object[]> chamCongPhongHomNay(String maPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, c.tenchucvu, cc.giovao, COALESCE(cc.trangthai, 'Chưa chấm công') "
                + "FROM nhanvien n "
                + "LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                + "LEFT JOIN chamcong cc ON n.manv = cc.manv AND cc.ngay = CURDATE() "
                + "WHERE n.maphong = ? AND (n.trangthai <> 'Đã nghỉ việc' OR n.trangthai IS NULL) "
                + "ORDER BY n.manv LIMIT 10";
        return truyVan(sql, 5, maPhong);
    }

    public List<Object[]> chamCongCaNhanGanDay(String maNV) throws SQLException {
        String sql = "SELECT DATE_FORMAT(ngay, '%d/%m/%Y'), giovao, giora, trangthai "
                + "FROM chamcong WHERE manv = ? ORDER BY ngay DESC LIMIT 7";
        return truyVan(sql, 4, maNV);
    }

    // ---- Bảng phụ (trái dưới) ----
    public List<Object[]> ungVienMoiNop() throws SQLException {
        String sql = "SELECT u.hoten, t.tenvitri, DATE_FORMAT(u.ngaynophoso, '%d/%m/%Y') "
                + "FROM ungvien u LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "ORDER BY u.ngaynophoso DESC, u.mauv DESC LIMIT 6";
        return truyVan(sql, 3);
    }

    public List<Object[]> nhanVienPhongBan(String maPhong) throws SQLException {
        String sql = "SELECT CONCAT(n.manv, ' - ', n.hoten), c.tenchucvu, "
                + "DATE_FORMAT(n.ngayvaolam, '%d/%m/%Y') "
                + "FROM nhanvien n LEFT JOIN chucvu c ON n.machucvu = c.machucvu "
                + "WHERE n.maphong = ? AND (n.trangthai <> 'Đã nghỉ việc' OR n.trangthai IS NULL) "
                + "ORDER BY n.ngayvaolam DESC, n.manv DESC LIMIT 6";
        return truyVan(sql, 3, maPhong);
    }

    // ---- Danh sách phải trên ----
    public List<Object[]> tinTuyenDungDangMo() throws SQLException {
        String sql = "SELECT t.tenvitri, p.tenphong, t.soluong, "
                + "DATE_FORMAT(t.ngayketthuc, '%d/%m/%Y') "
                + "FROM tuyendung t LEFT JOIN phongban p ON t.maphong = p.maphong "
                + "WHERE t.trangthai = 'Đang tuyển' "
                + "ORDER BY t.ngayketthuc ASC LIMIT 5";
        return truyVan(sql, 4);
    }

    public List<Object[]> khenThuongPhongBan(String maPhong) throws SQLException {
        String sql = "SELECT n.manv, n.hoten, k.loai, k.lydo, k.sotien "
                + "FROM khenthuong_kyluat k JOIN nhanvien n ON k.manv = n.manv "
                + "WHERE n.maphong = ? ORDER BY k.ngayquyetdinh DESC, k.id DESC LIMIT 5";
        return truyVan(sql, 5, maPhong);
    }

    public List<Object[]> khenThuongCaNhan(String maNV) throws SQLException {
        String sql = "SELECT loai, lydo, sotien, DATE_FORMAT(ngayquyetdinh, '%d/%m/%Y') "
                + "FROM khenthuong_kyluat WHERE manv = ? "
                + "ORDER BY ngayquyetdinh DESC, id DESC LIMIT 5";
        return truyVan(sql, 4, maNV);
    }
}
