package util;

import java.sql.*;

public class DBConnection {
    // XAMPP mặc định: cổng 3306, user root, mật khẩu rỗng
    private static final String URL =
        "jdbc:mysql://localhost:3306/quanlynhansu?useUnicode=true&characterEncoding=UTF-8";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, "root", "");
    }
    
    Connection conn;
}
