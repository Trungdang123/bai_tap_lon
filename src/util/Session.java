package util;

// Nhớ người đang đăng nhập (static: cả chương trình dùng chung)
public class Session {
    public static String tenDangNhap;
    public static String quyen;

    public static boolean laQuanTri() {
        return "Quản trị viên".equals(quyen);
    }

    public static void xoa() {
        tenDangNhap = null;
        quyen = null;
    }
}
