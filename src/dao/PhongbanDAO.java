/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;
import model.phongban;
/**
 *
 * @author LENOVO
 */
public class PhongbanDAO {
    public void laydanhsach(DefaultTableModel model) throws SQLException{
        String sql = "SELECT pb.maphong, pb.tenphong, tp.hoten AS tentruongphong, pb.mota "
        + "FROM phongban pb "
        + "LEFT JOIN (nhanvien tp "
        + "    JOIN chucvu cv ON tp.machucvu = cv.machucvu "
        + "        AND cv.tenchucvu = 'Trưởng phòng') "
        + "ON tp.maphong = pb.maphong "
        + "ORDER BY pb.maphong";
        
        Connection conn = DBConnection.getConnection();
        PreparedStatement ps = conn.prepareStatement(sql);
        ResultSet rs = ps.executeQuery();
        while (rs.next()){
            model.addRow(new Object[]{
                rs.getObject(1),
                rs.getObject(2),
                rs.getObject(3),
                rs.getObject(4),
                "Xem",
                "Xóa"
            });
        }
        rs.close();
        ps.close();
        conn.close();
    }
    
    public void xoa(String maphong) throws SQLException{
        String sql = "delete from phongban where maphong = ?";
        try(Connection conn = DBConnection.getConnection();
               PreparedStatement ps = conn.prepareStatement(sql); ){
            ps.setString(1, maphong);
            ps.executeUpdate();
            ps.close();
        }
    }
    
    public void them(phongban pb) throws SQLException{
        String sql = "INSERT INTO phongban (maphong,tenphong,mota) "
                + "VALUES (?,?,?) ";
        try(Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);){
            ps.setString(1, pb.maphong);
            ps.setString(2,pb.tenphong);
            ps.setString(3, pb.mota);
            ps.executeUpdate();
        }
    }
    
    public void Laytheoma(String maphong) throws SQLException{
        String sql = "select maphong, tenphong, mota "
                + "from phongban "
                + "where maphong = ?";
        
        try(Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);){
            ps.setString(1, maphong);
            try(ResultSet rs = ps.executeQuery();){
                if(!rs.next()) return;
                phongban pb = new phongban();
                pb.maphong = rs.getString(1);
                pb.tenphong = rs.getString(2);
                pb.mota = rs.getString(3);
                
            }
        }
    }

    public void layNhanVienTheoPhong(String tenphong, DefaultTableModel model) throws SQLException {
        String sql = "SELECT nv.manv, nv.hoten, nv.gioitinh, nv.ngaysinh, pb.tenphong, cv.tenchucvu, nv.trangthai "
                + "FROM nhanvien nv "
                + "LEFT JOIN phongban pb ON nv.maphong = pb.maphong "
                + "LEFT JOIN chucvu cv ON nv.machucvu = cv.machucvu "
                + "WHERE pb.tenphong= ? "
                + "ORDER BY nv.manv";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, tenphong);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getObject(1),
                        rs.getObject(2),
                        rs.getObject(3),
                        rs.getObject(4),
                        rs.getObject(5),
                        rs.getObject(6),
                        rs.getString(7),
                        "Xem",
                        "Sửa",
                        "Xóa"
                    });
                }
            }
        }
    }

    public void timkiem(String tukhoa, DefaultTableModel model) throws SQLException {
        String sql = "SELECT pb.maphong, pb.tenphong, tp.hoten AS tentruongphong, pb.mota "
                + "FROM phongban pb "
                + "LEFT JOIN (nhanvien tp "
                + "    JOIN chucvu cv ON tp.machucvu = cv.machucvu "
                + "        AND cv.tenchucvu = 'Trưởng phòng') "
                + "ON tp.maphong = pb.maphong "
                + "WHERE pb.maphong LIKE ? OR tp.hoten LIKE ? "
                + "ORDER BY pb.maphong";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + tukhoa + "%";
            ps.setString(1, key);
            ps.setString(2, key);
            ps.setString(3, key);
            ps.setString(4, key);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getObject(1),
                        rs.getObject(2),
                        rs.getObject(3),
                        rs.getObject(4),
                        "Xem",
                        "Xóa"
                    });
                }
            }
        }
    }
    
    public List<String> timkiemphongban () throws SQLException{
        //tao arrylist
        List<String> ds = new ArrayList<>();
        String sql = "select tenphong from phongban";
        try(Connection conn = DBConnection.getConnection();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()){
            while (rs.next()){
                ds.add(rs.getString(1));
            }
            return ds;
        }
    }
    

}
