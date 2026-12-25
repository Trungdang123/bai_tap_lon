/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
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
                "Sửa",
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
}
