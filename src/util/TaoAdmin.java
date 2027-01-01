package util;

public class TaoAdmin {
    public static void main(String[] args) throws Exception {
        new dao.TaiKhoanDAO().them("admin", "1", "Quản trị viên", null, "Hoạt động");
        System.out.println("Đã tạo admin / 1");
    }
}
