package dao;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import util.DBConnection;

public class TuyenDungDAO {

    

    public int demTinTuyenDung(String trangThai) throws SQLException {
        String sql = trangThai == null
                ? "SELECT COUNT(*) FROM tuyendung"
                : "SELECT COUNT(*) FROM tuyendung WHERE trangthai = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            if (trangThai != null) {
                ps.setString(1, trangThai);
            }
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int demTongUngVien() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ungvien";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demUngVienTrongThang() throws SQLException {
        String sql = "SELECT COUNT(*) FROM ungvien "
                + "WHERE MONTH(ngaynophoso) = MONTH(CURDATE()) AND YEAR(ngaynophoso) = YEAR(CURDATE())";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int demKetQuaPhongVan(String ketQua) throws SQLException {
        String sql = "SELECT COUNT(*) FROM phongvan WHERE ketqua = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, ketQua);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public int demTongPhongVan() throws SQLException {
        String sql = "SELECT COUNT(*) FROM phongvan";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    

    public List<String[]> layDsPhongBan() throws SQLException {
        List<String[]> ds = new ArrayList<>();
        String sql = "SELECT maphong, tenphong FROM phongban ORDER BY maphong";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new String[]{rs.getString("maphong"), rs.getString("tenphong")});
            }
        }
        return ds;
    }

    public List<String[]> layDsTinTuyenDungCombo() throws SQLException {
        List<String[]> ds = new ArrayList<>();
        String sql = "SELECT matuyendung, tenvitri FROM tuyendung ORDER BY matuyendung";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new String[]{rs.getString("matuyendung"), rs.getString("tenvitri")});
            }
        }
        return ds;
    }

    public List<String[]> layDsUngVienCombo() throws SQLException {
        List<String[]> ds = new ArrayList<>();
        String sql = "SELECT mauv, hoten FROM ungvien ORDER BY mauv";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new String[]{rs.getString("mauv"), rs.getString("hoten")});
            }
        }
        return ds;
    }

    public List<Object[]> bangTuyenDung(String tenPhong, String trangThai, String tuKhoa) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT t.matuyendung, t.tenvitri, p.tenphong, t.soluong, "
                + "t.ngaybatdau, t.ngayketthuc, t.trangthai, COUNT(u.mauv) AS souv "
                + "FROM tuyendung t "
                + "LEFT JOIN phongban p ON t.maphong = p.maphong "
                + "LEFT JOIN ungvien u ON t.matuyendung = u.matuyendung "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tenPhong != null) {
            sql.append("AND p.tenphong = ? ");
            params.add(tenPhong);
        }
        if (trangThai != null) {
            sql.append("AND t.trangthai = ? ");
            params.add(trangThai);
        }
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append("AND (t.matuyendung LIKE ? OR t.tenvitri LIKE ?) ");
            String kw = "%" + tuKhoa.trim() + "%";
            params.add(kw);
            params.add(kw);
        }
        sql.append("GROUP BY t.matuyendung, t.tenvitri, p.tenphong, t.soluong, "
                + "t.ngaybatdau, t.ngayketthuc, t.trangthai "
                + "ORDER BY t.matuyendung");

        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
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

    public List<Object[]> bangUngVien(String tenPhong, String tuKhoa) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT u.mauv, u.hoten, u.gioitinh, u.sdt, u.email, t.tenvitri, u.ngaynophoso "
                + "FROM ungvien u "
                + "LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "LEFT JOIN phongban p ON t.maphong = p.maphong "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tenPhong != null) {
            sql.append("AND p.tenphong = ? ");
            params.add(tenPhong);
        }
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append("AND (u.mauv LIKE ? OR u.hoten LIKE ? OR t.tenvitri LIKE ?) ");
            String kw = "%" + tuKhoa.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        sql.append("ORDER BY u.mauv");

        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3), rs.getObject(4),
                        rs.getObject(5), rs.getObject(6), rs.getObject(7)
                    });
                }
            }
        }
        return ds;
    }

    public List<Object[]> bangLichPV(String tenPhong, String tuKhoa) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT pv.id, pv.mauv, u.hoten, t.tenvitri, pv.ngayphongvan, "
                + "pv.diadiem, pv.nguoiphongvan, pv.ketqua "
                + "FROM phongvan pv "
                + "JOIN ungvien u ON pv.mauv = u.mauv "
                + "LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "LEFT JOIN phongban p ON t.maphong = p.maphong "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tenPhong != null) {
            sql.append("AND p.tenphong = ? ");
            params.add(tenPhong);
        }
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append("AND (pv.mauv LIKE ? OR u.hoten LIKE ? OR t.tenvitri LIKE ?) ");
            String kw = "%" + tuKhoa.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        sql.append("ORDER BY pv.ngayphongvan DESC");

        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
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

    public List<Object[]> bangKetQuaPV(String tenPhong, String tuKhoa) throws SQLException {
        StringBuilder sql = new StringBuilder(
                "SELECT pv.id, pv.mauv, u.hoten, t.tenvitri, pv.ngayphongvan, pv.ketqua, pv.nhanxet "
                + "FROM phongvan pv "
                + "JOIN ungvien u ON pv.mauv = u.mauv "
                + "LEFT JOIN tuyendung t ON u.matuyendung = t.matuyendung "
                + "LEFT JOIN phongban p ON t.maphong = p.maphong "
                + "WHERE 1=1 ");
        List<Object> params = new ArrayList<>();

        if (tenPhong != null) {
            sql.append("AND p.tenphong = ? ");
            params.add(tenPhong);
        }
        if (tuKhoa != null && !tuKhoa.trim().isEmpty()) {
            sql.append("AND (pv.mauv LIKE ? OR u.hoten LIKE ? OR t.tenvitri LIKE ?) ");
            String kw = "%" + tuKhoa.trim() + "%";
            params.add(kw);
            params.add(kw);
            params.add(kw);
        }
        sql.append("ORDER BY pv.ngayphongvan DESC");

        List<Object[]> ds = new ArrayList<>();
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    ds.add(new Object[]{
                        rs.getObject(1), rs.getObject(2), rs.getObject(3), rs.getObject(4),
                        rs.getObject(5), rs.getObject(6), rs.getObject(7)
                    });
                }
            }
        }
        return ds;
    }

    

    public Object[] layTinTheoMa(String maTD) throws SQLException {
        String sql = "SELECT matuyendung, tenvitri, maphong, soluong, ngaybatdau, ngayketthuc, mota, trangthai "
                + "FROM tuyendung WHERE matuyendung = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maTD);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Object[]{
                    rs.getString("matuyendung"), rs.getString("tenvitri"),
                    rs.getString("maphong"), rs.getInt("soluong"),
                    rs.getDate("ngaybatdau"), rs.getDate("ngayketthuc"),
                    rs.getString("mota"), rs.getString("trangthai")
                };
            }
        }
    }

    public boolean themTin(String maTD, String tenViTri, String maPhong, int soLuong,
            Date ngayBD, Date ngayKT, String moTa, String trangThai) throws SQLException {
        String sql = "INSERT INTO tuyendung (matuyendung, tenvitri, maphong, soluong, "
                + "ngaybatdau, ngayketthuc, mota, trangthai) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maTD);
            ps.setString(2, tenViTri);
            ps.setString(3, maPhong);
            ps.setInt(4, soLuong);
            ps.setDate(5, ngayBD);
            ps.setDate(6, ngayKT);
            ps.setString(7, moTa);
            ps.setString(8, trangThai);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean suaTin(String maTD, String tenViTri, String maPhong, int soLuong,
            Date ngayBD, Date ngayKT, String moTa, String trangThai) throws SQLException {
        String sql = "UPDATE tuyendung SET tenvitri=?, maphong=?, soluong=?, ngaybatdau=?, "
                + "ngayketthuc=?, mota=?, trangthai=? WHERE matuyendung=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, tenViTri);
            ps.setString(2, maPhong);
            ps.setInt(3, soLuong);
            ps.setDate(4, ngayBD);
            ps.setDate(5, ngayKT);
            ps.setString(6, moTa);
            ps.setString(7, trangThai);
            ps.setString(8, maTD);
            return ps.executeUpdate() > 0;
        }
    }

    public int demUngVienTheoTin(String maTD) throws SQLException {
        String sql = "SELECT COUNT(*) FROM ungvien WHERE matuyendung = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maTD);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public boolean xoaTin(String maTD) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM tuyendung WHERE matuyendung = ?")) {
            ps.setString(1, maTD);
            return ps.executeUpdate() > 0;
        }
    }

    

    public Object[] layUngVienTheoMa(String maUV) throws SQLException {
        String sql = "SELECT mauv, matuyendung, hoten, gioitinh, ngaysinh, sdt, email, diachi, ngaynophoso, ghichu "
                + "FROM ungvien WHERE mauv = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maUV);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Object[]{
                    rs.getString("mauv"), rs.getString("matuyendung"), rs.getString("hoten"),
                    rs.getString("gioitinh"), rs.getDate("ngaysinh"), rs.getString("sdt"),
                    rs.getString("email"), rs.getString("diachi"), rs.getDate("ngaynophoso"),
                    rs.getString("ghichu")
                };
            }
        }
    }

    public boolean themUngVien(String maUV, String maTD, String hoTen, String gioiTinh, Date ngaySinh,
            String sdt, String email, String diaChi, Date ngayNop, String ghiChu) throws SQLException {
        String sql = "INSERT INTO ungvien (mauv, matuyendung, hoten, gioitinh, ngaysinh, sdt, "
                + "email, diachi, ngaynophoso, ghichu) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maUV);
            ps.setString(2, maTD);
            ps.setString(3, hoTen);
            ps.setString(4, gioiTinh);
            ps.setDate(5, ngaySinh);
            ps.setString(6, sdt);
            ps.setString(7, email);
            ps.setString(8, diaChi);
            ps.setDate(9, ngayNop);
            ps.setString(10, ghiChu);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean suaUngVien(String maUV, String maTD, String hoTen, String gioiTinh, Date ngaySinh,
            String sdt, String email, String diaChi, Date ngayNop, String ghiChu) throws SQLException {
        String sql = "UPDATE ungvien SET matuyendung=?, hoten=?, gioitinh=?, ngaysinh=?, sdt=?, "
                + "email=?, diachi=?, ngaynophoso=?, ghichu=? WHERE mauv=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maTD);
            ps.setString(2, hoTen);
            ps.setString(3, gioiTinh);
            ps.setDate(4, ngaySinh);
            ps.setString(5, sdt);
            ps.setString(6, email);
            ps.setString(7, diaChi);
            ps.setDate(8, ngayNop);
            ps.setString(9, ghiChu);
            ps.setString(10, maUV);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoaUngVien(String maUV) throws SQLException {
        try (Connection c = DBConnection.getConnection()) {
            try (PreparedStatement ps1 = c.prepareStatement("DELETE FROM phongvan WHERE mauv = ?")) {
                ps1.setString(1, maUV);
                ps1.executeUpdate();
            }
            try (PreparedStatement ps2 = c.prepareStatement("DELETE FROM ungvien WHERE mauv = ?")) {
                ps2.setString(1, maUV);
                return ps2.executeUpdate() > 0;
            }
        }
    }

    

    public Object[] layPhongVanTheoId(int id) throws SQLException {
        String sql = "SELECT id, mauv, ngayphongvan, diadiem, nguoiphongvan, ketqua, nhanxet "
                + "FROM phongvan WHERE id = ?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return new Object[]{
                    rs.getInt("id"), rs.getString("mauv"), rs.getTimestamp("ngayphongvan"),
                    rs.getString("diadiem"), rs.getString("nguoiphongvan"),
                    rs.getString("ketqua"), rs.getString("nhanxet")
                };
            }
        }
    }

    public boolean themPhongVan(String maUV, Timestamp ngayPV, String diaDiem,
            String nguoiPV, String ketQua, String nhanXet) throws SQLException {
        String sql = "INSERT INTO phongvan (mauv, ngayphongvan, diadiem, nguoiphongvan, ketqua, nhanxet) "
                + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maUV);
            ps.setTimestamp(2, ngayPV);
            ps.setString(3, diaDiem);
            ps.setString(4, nguoiPV);
            ps.setString(5, ketQua);
            ps.setString(6, nhanXet);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean suaPhongVan(int id, String maUV, Timestamp ngayPV, String diaDiem,
            String nguoiPV, String ketQua, String nhanXet) throws SQLException {
        String sql = "UPDATE phongvan SET mauv=?, ngayphongvan=?, diadiem=?, nguoiphongvan=?, "
                + "ketqua=?, nhanxet=? WHERE id=?";
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maUV);
            ps.setTimestamp(2, ngayPV);
            ps.setString(3, diaDiem);
            ps.setString(4, nguoiPV);
            ps.setString(5, ketQua);
            ps.setString(6, nhanXet);
            ps.setInt(7, id);
            return ps.executeUpdate() > 0;
        }
    }

    public boolean xoaPhongVan(int id) throws SQLException {
        try (Connection c = DBConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM phongvan WHERE id = ?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }
}
