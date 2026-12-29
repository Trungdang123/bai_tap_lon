package util;

// Nhớ người đang đăng nhập (static: cả chương trình dùng chung)
public class Session {
    public static String tenDangNhap;
    public static String quyen;
    public static String maNV;
    public static String hoTen;
    public static String maPhong;
    public static String chucVu;
    public static String phongBan;

    public static boolean laQuanTri() {
        return "Quản trị viên".equals(quyen);
    }

    public static boolean laGiamDoc() {
        return chucVu != null && chucVu.toLowerCase().contains("giám đốc");
    }

    public static boolean laTruongPhongNhanSu() {
        return chucVu != null && phongBan != null
                && chucVu.toLowerCase().contains("trưởng phòng")
                && phongBan.toLowerCase().contains("nhân sự");
    }

    public static boolean laCapQuanLy() {
        if (chucVu == null) return false;
        String cv = chucVu.toLowerCase();
        return cv.contains("trưởng phòng") || cv.contains("phó phòng") || cv.contains("trưởng nhóm");
    }

    public static boolean laBanLanhDao() {
        return laQuanTri() || laGiamDoc();
    }

    public static boolean duocXemThongKe() {
        return laQuanTri() || laGiamDoc();
    }

    public static boolean duocQuanLyTuyenDung() {
        return laQuanTri() || laGiamDoc() || laTruongPhongNhanSu();
    }

    public static void xoa() {
        tenDangNhap = null;
        quyen = null;
        maNV = null;
        hoTen = null;
        maPhong = null;
        chucVu = null;
        phongBan = null;
    }
}
