package view;

import dao.TrangChuDAO;
import java.awt.Color;
import java.awt.Frame;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import util.Session;
import util.UIHelper;

public class TrangChuPanel extends javax.swing.JPanel {

    private final TrangChuDAO dao = new TrangChuDAO();
    private final Consumer<String> dieuHuong;

    public TrangChuPanel() {
        this(null);
    }

    public TrangChuPanel(Consumer<String> dieuHuong) {
        this.dieuHuong = dieuHuong;
        initComponents();
        cauHinhGiaoDien();
        ganSuKienNutNhanh();
        taiDuLieu();
    }

    private void cauHinhGiaoDien() {
        UIHelper.boTronNut(8, btnLamMoi, btnQ1, btnQ2, btnQ3, btnQ4, btnQ5, btnQ6);
        UIHelper.dinhDangBang(spBang1, tblBang1);
        UIHelper.dinhDangBang(spBang2, tblBang2);
        spPhai1.getViewport().setBackground(Color.WHITE);
    }

    private String tenHienThi() {
        if (Session.hoTen != null && !Session.hoTen.trim().isEmpty()) {
            return Session.hoTen;
        }
        return Session.tenDangNhap == null ? "Bạn" : Session.tenDangNhap;
    }

    private void chuyenTrang(String ten) {
        if (dieuHuong != null) {
            dieuHuong.accept(ten);
        }
    }

    private void moDoiMatKhau() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        new DoiMatKhauDialog(parent, true).setVisible(true);
    }

    private void ganSuKienNutNhanh() {
        if (Session.laBanLanhDao()) {
            setNut(btnQ1, "Thêm nhân viên mới", () -> {
                Frame p = (Frame) SwingUtilities.getWindowAncestor(this);
                new frm_themnhanvien(new frmnhanvien()).setVisible(true);
            });
            setNut(btnQ2, "Ghi nhận chấm công", () -> chuyenTrang("CHAMCONG"));
            setNut(btnQ3, "Đăng tin tuyển dụng", () -> {
                Frame p = (Frame) SwingUtilities.getWindowAncestor(this);
                new TuyenDungDialog(p, null, this::taiDuLieu).setVisible(true);
            });
            setNut(btnQ4, "Thêm ứng viên mới", () -> {
                Frame p = (Frame) SwingUtilities.getWindowAncestor(this);
                new UngVienDialog(p, null, this::taiDuLieu).setVisible(true);
            });
            setNut(btnQ5, "Khen thưởng & Kỷ luật", () -> chuyenTrang("KTKL"));
            setNut(btnQ6, "Đổi mật khẩu", this::moDoiMatKhau);
        } else if (Session.laTruongPhongNhanSu()) {
            setNut(btnQ1, "Chấm công phòng ban", () -> chuyenTrang("CHAMCONG"));
            setNut(btnQ2, "Khen thưởng & Kỷ luật", () -> chuyenTrang("KTKL"));
            setNut(btnQ3, "Nhân sự phòng mình", () -> chuyenTrang("NHANVIEN"));
            setNut(btnQ4, "Đăng tin tuyển dụng", () -> {
                Frame p = (Frame) SwingUtilities.getWindowAncestor(this);
                new TuyenDungDialog(p, null, this::taiDuLieu).setVisible(true);
            });
            setNut(btnQ5, "Thêm ứng viên mới", () -> {
                Frame p = (Frame) SwingUtilities.getWindowAncestor(this);
                new UngVienDialog(p, null, this::taiDuLieu).setVisible(true);
            });
            setNut(btnQ6, "Đổi mật khẩu", this::moDoiMatKhau);
        } else if (Session.laCapQuanLy()) {
            setNut(btnQ1, "Chấm công phòng ban", () -> chuyenTrang("CHAMCONG"));
            setNut(btnQ2, "Khen thưởng & Kỷ luật", () -> chuyenTrang("KTKL"));
            setNut(btnQ3, "Xem nhân sự phòng mình", () -> chuyenTrang("NHANVIEN"));
            setNut(btnQ4, "Đổi mật khẩu", this::moDoiMatKhau);
            btnQ5.setVisible(false);
            btnQ6.setVisible(false);
        } else {
            setNut(btnQ1, "Thông tin của tôi", () -> chuyenTrang("TAIKHOAN"));
            setNut(btnQ2, "Đổi mật khẩu", this::moDoiMatKhau);
            setNut(btnQ3, "Xem chấm công", () -> chuyenTrang("CHAMCONG"));
            setNut(btnQ4, "Xem bảng lương", () -> chuyenTrang("LUONG"));
            btnQ5.setVisible(false);
            btnQ6.setVisible(false);
        }
    }

    private void setNut(JButton btn, String text, Runnable action) {
        btn.setText(text);
        btn.setVisible(true);
        btn.addActionListener(e -> action.run());
    }

    private void taiDuLieu() {
        String now = LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy | HH:mm"));
        lblNgayGio.setText("Hôm nay: " + now);

        try {
            if (Session.laBanLanhDao()) {
                napBanLanhDao();
            } else if (Session.laTruongPhongNhanSu()) {
                napTruongPhongNhanSu();
            } else if (Session.laCapQuanLy()) {
                napQuanLyPhongBan();
            } else {
                napCaNhan();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu trang chủ: " + e.getMessage());
        }
    }

    private void napBanLanhDao() throws SQLException {
        lblBreadcrumb.setText("Hệ thống / Trang chủ");
        lblChao.setText("Chào mừng trở lại, " + tenHienThi() + "!");
        int nv = dao.demNhanVienDangLam(null);
        int tin = dao.demTinDangTuyen();
        int uvCho = dao.demUngVienChoPV();
        lblTomTat.setText(nv + " nhân viên đang làm việc  •  " + tin + " vị trí đang tuyển  •  " + uvCho + " ứng viên chờ phỏng vấn");

        lblBang1.setText("LỊCH PHỎNG VẤN HÔM NAY");
        napBangPhongVanHomNay(tblBang1);

        pnlBang2.setVisible(true);
        lblBang2.setText("DANH SÁCH ỨNG VIÊN MỚI NỘP HỒ SƠ");
        List<Object[]> uvRows = new java.util.ArrayList<>();
        for (Object[] r : dao.ungVienMoiNop()) {
            uvRows.add(new Object[]{chu(r[0]), chu(r[1]), dinhDangNgay(r[2])});
        }
        doBang(tblBang2, new String[]{"Họ tên", "Vị trí ứng tuyển", "Ngày nộp"}, uvRows);

        lblPhai1.setText("TIN ĐĂNG TUYỂN DỤNG ĐANG MỞ (" + tin + ")");
        List<String> dsTin = new java.util.ArrayList<>();
        for (Object[] r : dao.tinTuyenDungDangMo()) {
            dsTin.add(chu(r[0]) + " (" + chu(r[1]) + ") - SL: " + r[2] + " • Hạn: " + dinhDangNgay(r[3]));
        }
        doDanhSach(dsTin, "Chưa có tin tuyển dụng đang mở");

        lblPhai2.setText("NHẮC NHỞ CÔNG VIỆC NHÂN SỰ");
        int chuaXep = dao.demUngVienChuaXepLich();
        int sapHetHan = dao.demTinSapHetHan();
        int ccHomNay = dao.demChamCongHomNay(null);
        lblNhacNho.setText("<html>• Có <b>" + chuaXep + "</b> ứng viên chưa xếp lịch phỏng vấn"
                + "<br><br>• <b>" + sapHetHan + "</b> tin đăng tuyển sắp hết hạn (7 ngày tới)"
                + "<br><br>• Hôm nay đã ghi nhận <b>" + ccHomNay + "</b> lượt chấm công</html>");
    }

    private void napTruongPhongNhanSu() throws SQLException {
        String maPhong = Session.maPhong;
        String tenPhong = Session.phongBan == null ? "Phòng Nhân sự" : Session.phongBan;
        lblBreadcrumb.setText("Hệ thống / Trang chủ (Cấp quản lý)");
        lblChao.setText("Chào mừng trở lại, " + tenHienThi() + "! (" + tenPhong + ")");
        int nv = dao.demNhanVienDangLam(maPhong);
        int cc = dao.demChamCongHomNay(maPhong);
        int tin = dao.demTinDangTuyen();
        int uvCho = dao.demUngVienChoPV();
        lblTomTat.setText(tenPhong + ": " + nv + " nhân sự  •  Chấm công hôm nay: " + cc + "/" + nv
                + "  •  " + tin + " tin đang mở  •  " + uvCho + " ứng viên chờ PV");

        lblBang1.setText("NHÂN SỰ " + tenPhong.toUpperCase() + " HÔM NAY (" + cc + "/" + nv + ")");
        napBangChamCongPhong(maPhong);

        pnlBang2.setVisible(true);
        lblBang2.setText("LỊCH PHỎNG VẤN HÔM NAY");
        napBangPhongVanHomNay(tblBang2);

        lblPhai1.setText("TIN ĐĂNG TUYỂN DỤNG ĐANG MỞ (" + tin + ")");
        List<String> dsTin = new java.util.ArrayList<>();
        for (Object[] r : dao.tinTuyenDungDangMo()) {
            dsTin.add(chu(r[0]) + " - SL: " + r[2] + " • Hạn: " + dinhDangNgay(r[3]));
        }
        doDanhSach(dsTin, "Chưa có tin tuyển dụng đang mở");

        lblPhai2.setText("NHẮC NHỞ CÔNG VIỆC PHÒNG BAN");
        int chuaXep = dao.demUngVienChuaXepLich();
        int chuaCC = Math.max(0, nv - cc);
        lblNhacNho.setText("<html>• <b>" + chuaCC + "</b> nhân sự phòng chưa chấm công hôm nay"
                + "<br><br>• <b>" + chuaXep + "</b> ứng viên mới chưa xếp lịch phỏng vấn"
                + "<br><br>• <b>" + dao.demTinSapHetHan() + "</b> tin tuyển dụng sắp hết hạn</html>");
    }

    private void napQuanLyPhongBan() throws SQLException {
        String maPhong = Session.maPhong;
        String tenPhong = Session.phongBan == null ? "Phòng ban" : Session.phongBan;
        String chucVu = Session.chucVu == null ? "Quản lý" : Session.chucVu;
        lblBreadcrumb.setText("Hệ thống / Trang chủ (" + chucVu + ")");
        lblChao.setText("Chào mừng trở lại, " + tenHienThi() + "! (" + chucVu + " - " + tenPhong + ")");
        int nv = dao.demNhanVienDangLam(maPhong);
        int cc = dao.demChamCongHomNay(maPhong);
        int chuaCC = Math.max(0, nv - cc);
        lblTomTat.setText(tenPhong + ": " + nv + " nhân sự  •  Hôm nay: " + cc + " đã chấm công  •  " + chuaCC + " chưa chấm công");

        lblBang1.setText("TÌNH TRẠNG CHẤM CÔNG " + tenPhong.toUpperCase() + " HÔM NAY (" + cc + "/" + nv + ")");
        napBangChamCongPhong(maPhong);

        pnlBang2.setVisible(true);
        lblBang2.setText("DANH SÁCH NHÂN SỰ " + tenPhong.toUpperCase());
        List<Object[]> nvRows = new java.util.ArrayList<>();
        for (Object[] r : dao.nhanVienPhongBan(maPhong)) {
            nvRows.add(new Object[]{chu(r[0]) + " - " + chu(r[1]), chu(r[2]), dinhDangNgay(r[3])});
        }
        doBang(tblBang2, new String[]{"Mã NV - Họ tên", "Chức vụ", "Ngày vào làm"}, nvRows);

        lblPhai1.setText("KHEN THƯỞNG & KỶ LUẬT GẦN ĐÂY");
        List<String> dsKT = new java.util.ArrayList<>();
        for (Object[] r : dao.khenThuongPhongBan(maPhong)) {
            dsKT.add(chu(r[0]) + " - " + chu(r[1]) + " (" + chu(r[2]) + "): " + chu(r[3]) + " (" + chu(r[4]) + "đ)");
        }
        doDanhSach(dsKT, "Chưa có quyết định gần đây");

        lblPhai2.setText("NHẮC NHỞ CÔNG VIỆC PHÒNG BAN");
        lblNhacNho.setText("<html>• <b>" + chuaCC + "</b> nhân viên chưa chấm công hôm nay"
                + "<br><br>• Đã ghi nhận chấm công cho <b>" + cc + "/" + nv + "</b> nhân sự phòng</html>");
    }

    private void napCaNhan() throws SQLException {
        String maNV = Session.maNV == null ? "" : Session.maNV;
        String chucVu = Session.chucVu == null ? "Nhân viên" : Session.chucVu;
        String tenPhong = Session.phongBan == null ? "-" : Session.phongBan;
        lblBreadcrumb.setText("Hệ thống / Trang chủ (Cá nhân)");
        lblChao.setText("Xin chào, " + tenHienThi() + "! (" + chucVu + " - " + tenPhong + ")");

        int ngayCong = dao.demNgayCongThang(maNV);
        String[] ccHomNay = dao.chamCongHomNayCuaNV(maNV);
        String ttHomNay = ccHomNay == null
                ? "Chưa chấm công hôm nay"
                : "Đã chấm công lúc " + (ccHomNay[0] == null ? "--:--" : ccHomNay[0])
                + (ccHomNay[1] == null ? "" : " (" + ccHomNay[1] + ")");
        int kt = dao.demKhenThuongThang(maNV);
        lblTomTat.setText("Tháng này: " + ngayCong + " ngày công  •  " + ttHomNay + "  •  " + kt + " khen thưởng tháng này");

        lblBang1.setText("LỊCH SỬ CHẤM CÔNG GẦN ĐÂY (7 NGÀY QUA)");
        List<Object[]> ccCaNhan = new java.util.ArrayList<>();
        for (Object[] r : dao.chamCongCaNhanGanDay(maNV)) {
            ccCaNhan.add(new Object[]{dinhDangNgay(r[0]), chu(r[1]), chu(r[2]), chu(r[3])});
        }
        doBang(tblBang1, new String[]{"Ngày", "Giờ vào", "Giờ ra", "Trạng thái"}, ccCaNhan);

        pnlBang2.setVisible(false);

        lblPhai1.setText("KHEN THƯỞNG & KỶ LUẬT CỦA TÔI");
        List<String> dsKT = new java.util.ArrayList<>();
        for (Object[] r : dao.khenThuongCaNhan(maNV)) {
            dsKT.add(chu(r[0]) + " (" + dinhDangNgay(r[3]) + "): " + chu(r[1]) + " (" + chu(r[2]) + "đ)");
        }
        doDanhSach(dsKT, "Chưa có quyết định khen thưởng / kỷ luật");

        lblPhai2.setText("THÔNG BÁO & NHẮC NHỞ CÁ NHÂN");
        lblNhacNho.setText("<html>• Trạng thái hôm nay: <b>" + ttHomNay + "</b>"
                + "<br><br>• Tổng số ngày công tháng này: <b>" + ngayCong + "</b> ngày"
                + "<br><br>• Khen thưởng trong tháng: <b>" + kt + "</b> quyết định</html>");
    }

    private String chu(Object o) {
        if (o == null) return "-";
        String s = o.toString().trim();
        return s.isEmpty() ? "-" : s;
    }

    private String dinhDangNgay(Object o) {
        if (o == null) return "-";
        String s = o.toString();
        if (s.length() >= 10 && s.charAt(4) == '-' && s.charAt(7) == '-') {
            return s.substring(8, 10) + "/" + s.substring(5, 7) + "/" + s.substring(0, 4);
        }
        return s;
    }

    private String dinhDangGio(Object o) {
        if (o == null) return "-";
        String s = o.toString();
        if (s.length() >= 16) {
            return s.substring(11, 16);
        }
        return s;
    }

    private void doDanhSach(List<String> ds, String khiTrong) {
        DefaultListModel<String> lm = new DefaultListModel<>();
        for (String s : ds) {
            lm.addElement(s);
        }
        if (lm.isEmpty()) {
            lm.addElement(khiTrong);
        }
        lstPhai1.setModel(lm);
    }

    private void napBangPhongVanHomNay(javax.swing.JTable tbl) throws SQLException {
        List<Object[]> rows = new java.util.ArrayList<>();
        for (Object[] r : dao.lichPhongVanHomNay()) {
            rows.add(new Object[]{dinhDangGio(r[0]), chu(r[1]), chu(r[2]), chu(r[3])});
        }
        doBang(tbl, new String[]{"Giờ", "Ứng viên", "Vị trí tuyển", "Trạng thái"}, rows);
    }

    private void napBangChamCongPhong(String maPhong) throws SQLException {
        List<Object[]> rows = new java.util.ArrayList<>();
        for (Object[] r : dao.chamCongPhongHomNay(maPhong)) {
            rows.add(new Object[]{chu(r[0]), chu(r[1]), chu(r[2]), chu(r[3]), r[4] == null ? "Chưa chấm công" : r[4]});
        }
        doBang(tblBang1, new String[]{"Mã NV", "Họ và tên", "Chức vụ", "Giờ vào", "Trạng thái"}, rows);
    }

    private void doBang(javax.swing.JTable tbl, String[] cot, List<Object[]> ds) {
        DefaultTableModel m = new DefaultTableModel(cot, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        for (Object[] dong : ds) {
            m.addRow(dong);
        }
        tbl.setModel(m);
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblBreadcrumb = new javax.swing.JLabel();
        pnlBanner = new javax.swing.JPanel();
        lblChao = new javax.swing.JLabel();
        lblTomTat = new javax.swing.JLabel();
        lblNgayGio = new javax.swing.JLabel();
        btnLamMoi = new javax.swing.JButton();
        lblQuickTitle = new javax.swing.JLabel();
        pnlQuick = new javax.swing.JPanel();
        btnQ1 = new javax.swing.JButton();
        btnQ2 = new javax.swing.JButton();
        btnQ3 = new javax.swing.JButton();
        btnQ4 = new javax.swing.JButton();
        btnQ5 = new javax.swing.JButton();
        btnQ6 = new javax.swing.JButton();
        pnlCotTrai = new javax.swing.JPanel();
        pnlBang1 = new javax.swing.JPanel();
        lblBang1 = new javax.swing.JLabel();
        spBang1 = new javax.swing.JScrollPane();
        tblBang1 = new javax.swing.JTable();
        pnlBang2 = new javax.swing.JPanel();
        lblBang2 = new javax.swing.JLabel();
        spBang2 = new javax.swing.JScrollPane();
        tblBang2 = new javax.swing.JTable();
        pnlCotPhai = new javax.swing.JPanel();
        pnlPhai1 = new javax.swing.JPanel();
        lblPhai1 = new javax.swing.JLabel();
        spPhai1 = new javax.swing.JScrollPane();
        lstPhai1 = new javax.swing.JList<>();
        pnlPhai2 = new javax.swing.JPanel();
        lblPhai2 = new javax.swing.JLabel();
        lblNhacNho = new javax.swing.JLabel();

        setBackground(new java.awt.Color(241, 245, 249));
        setMinimumSize(new java.awt.Dimension(1060, 680));
        setPreferredSize(new java.awt.Dimension(1100, 700));

        lblBreadcrumb.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblBreadcrumb.setForeground(new java.awt.Color(100, 116, 139));
        lblBreadcrumb.setText("Hệ thống / Trang chủ");

        pnlBanner.setBackground(new java.awt.Color(37, 99, 235));

        lblChao.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblChao.setForeground(new java.awt.Color(255, 255, 255));
        lblChao.setText("Xin chào!");

        lblTomTat.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTomTat.setForeground(new java.awt.Color(219, 234, 254));
        lblTomTat.setText("Đang tải dữ liệu tổng quan...");

        lblNgayGio.setFont(new java.awt.Font("Segoe UI", 0, 12)); // NOI18N
        lblNgayGio.setForeground(new java.awt.Color(255, 255, 255));
        lblNgayGio.setText("Hôm nay");

        btnLamMoi.setBackground(new java.awt.Color(255, 255, 255));
        btnLamMoi.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLamMoi.setForeground(new java.awt.Color(37, 99, 235));
        btnLamMoi.setText("Làm mới");
        btnLamMoi.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnLamMoi.addActionListener(this::btnLamMoiActionPerformed);

        javax.swing.GroupLayout pnlBannerLayout = new javax.swing.GroupLayout(pnlBanner);
        pnlBanner.setLayout(pnlBannerLayout);
        pnlBannerLayout.setHorizontalGroup(
            pnlBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBannerLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblChao)
                    .addComponent(lblTomTat))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblNgayGio)
                .addGap(12, 12, 12)
                .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 105, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(20, 20, 20))
        );
        pnlBannerLayout.setVerticalGroup(
            pnlBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBannerLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlBannerLayout.createSequentialGroup()
                        .addComponent(lblChao)
                        .addGap(6, 6, 6)
                        .addComponent(lblTomTat))
                    .addGroup(pnlBannerLayout.createSequentialGroup()
                        .addGap(8, 8, 8)
                        .addGroup(pnlBannerLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                            .addComponent(lblNgayGio)
                            .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))))
                .addGap(18, 18, 18))
        );

        lblQuickTitle.setFont(new java.awt.Font("Segoe UI", 1, 12)); // NOI18N
        lblQuickTitle.setForeground(new java.awt.Color(15, 23, 42));
        lblQuickTitle.setText("TRUY CẬP NHANH / TÁC VỤ");

        pnlQuick.setOpaque(false);
        pnlQuick.setLayout(new java.awt.GridLayout(1, 6, 10, 0));

        btnQ1.setBackground(new java.awt.Color(255, 255, 255));
        btnQ1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnQ1.setForeground(new java.awt.Color(15, 23, 42));
        btnQ1.setText("Thêm nhân viên mới");
        btnQ1.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlQuick.add(btnQ1);

        btnQ2.setBackground(new java.awt.Color(255, 255, 255));
        btnQ2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnQ2.setForeground(new java.awt.Color(15, 23, 42));
        btnQ2.setText("Ghi nhận chấm công");
        btnQ2.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlQuick.add(btnQ2);

        btnQ3.setBackground(new java.awt.Color(255, 255, 255));
        btnQ3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnQ3.setForeground(new java.awt.Color(15, 23, 42));
        btnQ3.setText("Đăng tin tuyển dụng");
        btnQ3.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlQuick.add(btnQ3);

        btnQ4.setBackground(new java.awt.Color(255, 255, 255));
        btnQ4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnQ4.setForeground(new java.awt.Color(15, 23, 42));
        btnQ4.setText("Thêm ứng viên mới");
        btnQ4.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlQuick.add(btnQ4);

        btnQ5.setBackground(new java.awt.Color(255, 255, 255));
        btnQ5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnQ5.setForeground(new java.awt.Color(15, 23, 42));
        btnQ5.setText("Khen thưởng & Kỷ luật");
        btnQ5.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlQuick.add(btnQ5);

        btnQ6.setBackground(new java.awt.Color(255, 255, 255));
        btnQ6.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnQ6.setForeground(new java.awt.Color(15, 23, 42));
        btnQ6.setText("Đổi mật khẩu");
        btnQ6.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        pnlQuick.add(btnQ6);

        pnlCotTrai.setOpaque(false);
        pnlCotTrai.setLayout(new java.awt.GridLayout(2, 1, 0, 14));

        pnlBang1.setBackground(new java.awt.Color(255, 255, 255));
        pnlBang1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlBang1.setLayout(new java.awt.BorderLayout());

        lblBang1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBang1.setForeground(new java.awt.Color(15, 23, 42));
        lblBang1.setText("LỊCH PHỎNG VẤN HÔM NAY");
        lblBang1.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 8, 14));
        pnlBang1.add(lblBang1, java.awt.BorderLayout.NORTH);

        spBang1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblBang1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblBang1.setForeground(new java.awt.Color(15, 23, 42));
        tblBang1.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cột 1", "Cột 2", "Cột 3", "Cột 4"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBang1.setGridColor(new java.awt.Color(226, 232, 240));
        tblBang1.setRowHeight(32);
        tblBang1.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblBang1.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblBang1.setShowVerticalLines(false);
        spBang1.setViewportView(tblBang1);

        pnlBang1.add(spBang1, java.awt.BorderLayout.CENTER);

        pnlCotTrai.add(pnlBang1);

        pnlBang2.setBackground(new java.awt.Color(255, 255, 255));
        pnlBang2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlBang2.setLayout(new java.awt.BorderLayout());

        lblBang2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblBang2.setForeground(new java.awt.Color(15, 23, 42));
        lblBang2.setText("DANH SÁCH ỨNG VIÊN MỚI NỘP HỒ SƠ");
        lblBang2.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 8, 14));
        pnlBang2.add(lblBang2, java.awt.BorderLayout.NORTH);

        spBang2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblBang2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblBang2.setForeground(new java.awt.Color(15, 23, 42));
        tblBang2.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Cột 1", "Cột 2", "Cột 3"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblBang2.setGridColor(new java.awt.Color(226, 232, 240));
        tblBang2.setRowHeight(32);
        tblBang2.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblBang2.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblBang2.setShowVerticalLines(false);
        spBang2.setViewportView(tblBang2);

        pnlBang2.add(spBang2, java.awt.BorderLayout.CENTER);

        pnlCotTrai.add(pnlBang2);

        pnlCotPhai.setOpaque(false);
        pnlCotPhai.setLayout(new java.awt.GridLayout(2, 1, 0, 14));

        pnlPhai1.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhai1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPhai1.setLayout(new java.awt.BorderLayout());

        lblPhai1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPhai1.setForeground(new java.awt.Color(15, 23, 42));
        lblPhai1.setText("TIN ĐĂNG TUYỂN DỤNG ĐANG MỞ");
        lblPhai1.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 8, 14));
        pnlPhai1.add(lblPhai1, java.awt.BorderLayout.NORTH);

        spPhai1.setBorder(javax.swing.BorderFactory.createEmptyBorder(0, 0, 0, 0));

        lstPhai1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lstPhai1.setFixedCellHeight(34);
        spPhai1.setViewportView(lstPhai1);

        pnlPhai1.add(spPhai1, java.awt.BorderLayout.CENTER);

        pnlCotPhai.add(pnlPhai1);

        pnlPhai2.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhai2.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlPhai2.setLayout(new java.awt.BorderLayout());

        lblPhai2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblPhai2.setForeground(new java.awt.Color(15, 23, 42));
        lblPhai2.setText("NHẮC NHỞ CÔNG VIỆC");
        lblPhai2.setBorder(javax.swing.BorderFactory.createEmptyBorder(12, 14, 8, 14));
        pnlPhai2.add(lblPhai2, java.awt.BorderLayout.NORTH);

        lblNhacNho.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblNhacNho.setForeground(new java.awt.Color(15, 23, 42));
        lblNhacNho.setText("-");
        lblNhacNho.setVerticalAlignment(javax.swing.SwingConstants.TOP);
        lblNhacNho.setBorder(javax.swing.BorderFactory.createEmptyBorder(4, 14, 12, 14));
        pnlPhai2.add(lblNhacNho, java.awt.BorderLayout.CENTER);

        pnlCotPhai.add(pnlPhai2);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlBanner, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlQuick, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblBreadcrumb)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(lblQuickTitle)
                        .addGap(0, 0, Short.MAX_VALUE))
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlCotTrai, javax.swing.GroupLayout.PREFERRED_SIZE, 660, Short.MAX_VALUE)
                        .addGap(16, 16, 16)
                        .addComponent(pnlCotPhai, javax.swing.GroupLayout.PREFERRED_SIZE, 384, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblBreadcrumb)
                .addGap(10, 10, 10)
                .addComponent(pnlBanner, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(14, 14, 14)
                .addComponent(lblQuickTitle)
                .addGap(8, 8, 8)
                .addComponent(pnlQuick, javax.swing.GroupLayout.PREFERRED_SIZE, 44, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlCotTrai, javax.swing.GroupLayout.DEFAULT_SIZE, 440, Short.MAX_VALUE)
                    .addComponent(pnlCotPhai, javax.swing.GroupLayout.DEFAULT_SIZE, 440, Short.MAX_VALUE))
                .addGap(18, 18, 18))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        taiDuLieu();
    }//GEN-LAST:event_btnLamMoiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnQ1;
    private javax.swing.JButton btnQ2;
    private javax.swing.JButton btnQ3;
    private javax.swing.JButton btnQ4;
    private javax.swing.JButton btnQ5;
    private javax.swing.JButton btnQ6;
    private javax.swing.JLabel lblBang1;
    private javax.swing.JLabel lblBang2;
    private javax.swing.JLabel lblBreadcrumb;
    private javax.swing.JLabel lblChao;
    private javax.swing.JLabel lblNgayGio;
    private javax.swing.JLabel lblNhacNho;
    private javax.swing.JLabel lblPhai1;
    private javax.swing.JLabel lblPhai2;
    private javax.swing.JLabel lblQuickTitle;
    private javax.swing.JLabel lblTomTat;
    private javax.swing.JList<String> lstPhai1;
    private javax.swing.JPanel pnlBang1;
    private javax.swing.JPanel pnlBang2;
    private javax.swing.JPanel pnlBanner;
    private javax.swing.JPanel pnlCotPhai;
    private javax.swing.JPanel pnlCotTrai;
    private javax.swing.JPanel pnlPhai1;
    private javax.swing.JPanel pnlPhai2;
    private javax.swing.JPanel pnlQuick;
    private javax.swing.JScrollPane spBang1;
    private javax.swing.JScrollPane spBang2;
    private javax.swing.JScrollPane spPhai1;
    private javax.swing.JTable tblBang1;
    private javax.swing.JTable tblBang2;
    // End of variables declaration//GEN-END:variables
}
