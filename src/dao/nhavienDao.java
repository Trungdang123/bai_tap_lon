/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import javax.swing.JOptionPane;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;
import model.nhanvien;
/**
 *
 * @author LENOVO
 */
public class nhavienDao {
    
    public void laydanhsach(DefaultTableModel model) throws SQLException {
        String sql = "SELECT nhanvien.manv, nhanvien.hoten, nhanvien.gioitinh, nhanvien.ngaysinh, "
                + "phongban.tenphong, chucvu.tenchucvu, nhanvien.trangthai "
                + "FROM nhanvien "
                + "LEFT JOIN phongban ON nhanvien.maphong = phongban.maphong "
                + "LEFT JOIN chucvu ON nhanvien.machucvu = chucvu.machucvu";
        
        Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        
        while(rs.next()) {
            model.addRow(new Object[]{
                rs.getObject(1),
                rs.getObject(2),
                rs.getObject(3),
                rs.getObject(4),
                rs.getObject(5),
                rs.getObject(6),
                rs.getObject(7),
                "Xem",
                "Sửa",
                "Xóa"
            });
        }
            rs.close();
            ps.close();
            conn.close();
    }
    

    public void them(nhanvien nv) throws SQLException{
            String sql = "INSERT INTO nhanvien (manv, hoten, gioitinh, ngaysinh, diachi, sdt, "
               + "email, cccd, ngayvaolam, luongcoban, trangthai, maphong, machucvu) "
               + "VALUES (?,?,?,?,?,?,?,?,?,?,?, "
               + "(SELECT maphong FROM phongban WHERE tenphong = ?), "
               + "(SELECT machucvu FROM chucvu WHERE tenchucvu = ?))";
            
            //dung try va connect, ps
            
            try(Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql)){
                ps.setString(1, nv.manv);
                ps.setString(2, nv.hoten);
                ps.setString(3, nv.gioitinh);
                ps.setString(4, nv.ngaysinh);
                ps.setString(5, nv.diachi);
                ps.setString(6, nv.sdt);
                ps.setString(7, nv.email);
                ps.setString(8, nv.cccd);
                ps.setString(9, nv.ngayvaolam);
                ps.setString(10, nv.luongcoban);
                ps.setString(11, nv.trangthai);
                ps.setString(12, nv.phong);
                ps.setString(13, nv.chucvu);
                
                ps.executeUpdate();
            }
    }

    public nhanvien layTheoMa(String manv) throws SQLException {
        String sql = "SELECT nv.manv, nv.hoten, nv.gioitinh, nv.ngaysinh, nv.diachi, nv.sdt, "
                   + "nv.email, nv.cccd, nv.ngayvaolam, nv.luongcoban, nv.trangthai, "
                   + "pb.tenphong, cv.tenchucvu "
                   + "FROM nhanvien nv "
                   + "LEFT JOIN phongban pb ON nv.maphong = pb.maphong "
                   + "LEFT JOIN chucvu cv ON nv.machucvu = cv.machucvu "
                   + "WHERE nv.manv = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, manv);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) return null;
                nhanvien nv = new nhanvien();
                nv.manv = rs.getString(1);
                nv.hoten = rs.getString(2);
                nv.gioitinh = rs.getString(3);
                nv.ngaysinh = rs.getString(4);
                nv.diachi = rs.getString(5);
                nv.sdt = rs.getString(6);
                nv.email = rs.getString(7);
                nv.cccd = rs.getString(8);
                nv.ngayvaolam = rs.getString(9);
                nv.luongcoban = rs.getString(10);
                nv.trangthai = rs.getString(11);
                nv.phong = rs.getString(12);
                nv.chucvu = rs.getString(13);
                return nv;
            }
        }
    }

    public void sua(nhanvien nv) throws SQLException {
        String sql = "UPDATE nhanvien SET hoten=?, gioitinh=?, ngaysinh=?, diachi=?, sdt=?, "
                   + "email=?, cccd=?, ngayvaolam=?, luongcoban=?, trangthai=?, "
                   + "maphong=(SELECT maphong FROM phongban WHERE tenphong=?), "
                   + "machucvu=(SELECT machucvu FROM chucvu WHERE tenchucvu=?) "
                   + "WHERE manv=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nv.hoten);
            ps.setString(2, nv.gioitinh);
            ps.setString(3, nv.ngaysinh);
            ps.setString(4, nv.diachi);
            ps.setString(5, nv.sdt);
            ps.setString(6, nv.email);
            ps.setString(7, nv.cccd);
            ps.setString(8, nv.ngayvaolam);
            ps.setString(9, nv.luongcoban);
            ps.setString(10, nv.trangthai);
            ps.setString(11, nv.phong);
            ps.setString(12, nv.chucvu);
            ps.setString(13, nv.manv);
            ps.executeUpdate();
            ps.close();
        }
    }
    
    public void xoa(String masv) throws SQLException{
        String sql = "delete from nhanvien where manv = ?";
        try(Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);){
            ps.setString(1,masv);
            ps.executeUpdate();
            ps.close();
        }
    }

    public void timkiem(String tukhoa, DefaultTableModel model) throws SQLException {
        String sql = "SELECT nhanvien.manv, nhanvien.hoten, nhanvien.gioitinh, nhanvien.ngaysinh, "
                + "phongban.tenphong, chucvu.tenchucvu, nhanvien.trangthai "
                + "FROM nhanvien "
                + "LEFT JOIN phongban ON nhanvien.maphong = phongban.maphong "
                + "LEFT JOIN chucvu ON nhanvien.machucvu = chucvu.machucvu "
                + "WHERE nhanvien.manv LIKE ? OR nhanvien.hoten LIKE ? "
                + "ORDER BY nhanvien.manv";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + tukhoa + "%";
            for (int i = 1; i <= 2; i++) {
                ps.setString(i, key);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getObject(1),
                        rs.getObject(2),
                        rs.getObject(3),
                        rs.getObject(4),
                        rs.getObject(5),
                        rs.getObject(6),
                        rs.getObject(7),
                        "Xem",
                        "Sửa",
                        "Xóa"
                    });
                }
            }
        }
    }
    
}
