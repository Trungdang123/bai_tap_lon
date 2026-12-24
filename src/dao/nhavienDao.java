/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import util.DBConnection;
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
    

    
    
}
