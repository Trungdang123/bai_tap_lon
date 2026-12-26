/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package dao;

import java.sql.*;
import javax.swing.table.DefaultTableModel;
import model.chucvu;
import util.DBConnection;

/**
 *
 * @author LENOVO
 */
public class ChucvuDAO {

    public void laydanhsach(DefaultTableModel model) throws SQLException {
        String sql = "SELECT * FROM chucvu ORDER BY machucvu";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getObject(1),
                    rs.getObject(2),
                    rs.getObject(3),
                    rs.getObject(4)
                });
            }
        }
    }

    public void them(chucvu cv) throws SQLException {
        String sql = "INSERT INTO chucvu VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cv.machucvu);
            ps.setString(2, cv.tenchucvu);
            ps.setString(3, cv.phucapchucvu);
            ps.setString(4, cv.mota);
            ps.executeUpdate();
        }
    }

    public void sua(chucvu cv) throws SQLException {
        String sql = "UPDATE chucvu SET tenchucvu = ?, phucapchucvu = ?, mota = ? WHERE machucvu = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, cv.tenchucvu);
            ps.setString(2, cv.phucapchucvu);
            ps.setString(3, cv.mota);
            ps.setString(4, cv.machucvu);
            ps.executeUpdate();
        }
    }

    public void xoa(String machucvu) throws SQLException {
        String sql = "DELETE FROM chucvu WHERE machucvu = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, machucvu);
            ps.executeUpdate();
        }
    }

    public void timkiem(String tukhoa, DefaultTableModel model) throws SQLException {
        String sql = "SELECT * FROM chucvu "
                + "WHERE machucvu LIKE ? OR tenchucvu LIKE ? OR phucapchucvu LIKE ? OR mota LIKE ? "
                + "ORDER BY machucvu";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            String key = "%" + tukhoa + "%";
            for (int i = 1; i <= 4; i++) {
                ps.setString(i, key);
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                        rs.getObject(1),
                        rs.getObject(2),
                        rs.getObject(3),
                        rs.getObject(4)
                    });
                }
            }
        }
    }
}
