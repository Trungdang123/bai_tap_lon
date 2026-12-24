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
public class PhongbanDAO {
    public void laydanhsach(DefaultTableModel model) throws SQLException{
        String sql = "SELECT pb.maphong,  "
               + "pb.tenphong, tp.hoten AS tentruongphong, "
               + " pb.mota "
               + "FROM nhanvien nv "
               + "LEFT JOIN phongban pb ON nv.maphong = pb.maphong "
               + "LEFT JOIN chucvu cv ON nv.machucvu = cv.machucvu "
               + "LEFT JOIN (nhanvien tp "
               + "    JOIN chucvu cvtp ON tp.machucvu = cvtp.machucvu "
               + "        AND cvtp.tenchucvu = 'Trưởng phòng') "
               + "ON tp.maphong = nv.maphong "
               + "ORDER BY nv.manv";
        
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
}
