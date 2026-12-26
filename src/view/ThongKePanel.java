/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import util.UIHelper;
import com.formdev.flatlaf.FlatLightLaf;
import dao.ThongKeDAO;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.Map;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import util.BaoCaoHelper;
import util.BieuDoHelper;

/**
 * Bản sao từ ThongKePanel.form (giữ nguyên kéo-thả NetBeans) nhưng dùng FlatLaf + BieuDoHelper.
 * Có thể mở tab Design trong NetBeans và chạy trực tiếp (Shift+F6) để so sánh.
 */
public class ThongKePanel extends javax.swing.JPanel {

    private static final Map<String, String> VIET_TAT_PHONG = Map.of(
            "Phòng Nhân sự", "NS",
            "Phòng Kế toán", "KT",
            "Phòng Kỹ thuật", "KTH",
            "Phòng Kinh doanh", "KD",
            "Phòng Marketing", "MKT"
    );

    private final ThongKeDAO dao = new ThongKeDAO();
    private String cardDangChon = "cardNhanSu";

    public ThongKePanel() {
        initComponents();

        trangTriGiaoDien();
        napBoLoc();
        chonTab(btnTabNhanSu, "cardNhanSu");
        taiTatCaThongKe();
        UIHelper.nutChinh(btnXem);
        UIHelper.nutVien(btnXuatExcel, UIHelper.MAU_THANH_CONG);
        UIHelper.nutVien(btnIn, UIHelper.MAU_CHINH);

        UIHelper.dinhDangBang(cardNhanSu, tblNhanSu);
        UIHelper.dinhDangBang(cardLuong, tblLuong);
        UIHelper.dinhDangBang(cardChamCong, tblChamCong);
        UIHelper.dinhDangBang(cardKTKL, tblKTKL);
    }

    private void chonTab(JButton btnChon, String tenCard) {
    JButton[] dsTab = {btnTabNhanSu, btnTabLuong, btnTabChamCong, btnTabKTKL};
    Color mauXanh = new Color(37, 99, 235);     // #2563EB
    Color mauXam = new Color(100, 116, 139);    // #64748B

    // Reset tất cả nút về chữ xám, không gạch chân
    for (JButton btn : dsTab) {
        btn.setForeground(mauXam);
        btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
    }

    // Gạch chân xanh dương 2px dưới nút đang chọn
    btnChon.setForeground(mauXanh);
    btnChon.setBorder(BorderFactory.createCompoundBorder(
        BorderFactory.createMatteBorder(0, 0, 2, 0, mauXanh),
        BorderFactory.createEmptyBorder(10, 5, 8, 5)
    ));

    // Chuyển bảng tương ứng trong CardLayout
    this.cardDangChon = tenCard;
    CardLayout cl = (CardLayout) pnlNoiDungTab.getLayout();
    cl.show(pnlNoiDungTab, tenCard);
    }
    private void napBoLoc() {
        cboPhongBan.removeAllItems();
        cboPhongBan.addItem("Tất cả phòng ban");
        try {
            for (String ten : dao.layTenPhongBan()) {
                cboPhongBan.addItem(ten);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải phòng ban: " + e.getMessage());
        }

        cboThang.removeAllItems();
        for (int i = 1; i <= 12; i++) {
            cboThang.addItem("Tháng " + i);
        }
        cboThang.setSelectedIndex(LocalDate.now().getMonthValue() - 1);

        int namHienTai = LocalDate.now().getYear();
        cboNam.removeAllItems();
        for (int y = namHienTai - 2; y <= namHienTai + 1; y++) {
            cboNam.addItem(String.valueOf(y));
        }
        cboNam.setSelectedItem(String.valueOf(namHienTai));
    }

    private void taiTatCaThongKe() {
        int thang = cboThang.getSelectedIndex() + 1;
        int nam = Integer.parseInt(cboNam.getSelectedItem().toString());
        String phong = cboPhongBan.getSelectedIndex() <= 0 ? null : cboPhongBan.getSelectedItem().toString();
        java.text.DecimalFormat df = new java.text.DecimalFormat("#,###");

        try {
            // 1. 4 thẻ KPI
            lblSo.setText(String.valueOf(dao.demTongNhanVien()));
            lblChuThich.setText("Đang làm: " + dao.demNhanVienDangLam() + " | Đã nghỉ: " + dao.demNhanVienDaNghi());

            lblSo1.setText(df.format(dao.tongQuyLuongThang(thang, nam)) + " đ");
            lblChuThich1.setText("Tháng " + thang + "/" + nam);

            lblSo2.setText(df.format(dao.tongTienKhenThuong(thang, nam)) + " đ");
            lblChuThich2.setText("Tháng " + thang + "/" + nam);

            lblSo3.setText(dao.demUngVien() + " ứng viên");
            lblChuThich3.setText(dao.demTinDangTuyen() + " vị trí đang tuyển");

            // 2. 3 biểu đồ (gọi dùng chung từ BieuDoHelper)
            BieuDoHelper.veBieuDoCot(jPanel1, dao.nhanSuTheoPhongBan(), "Người",
                    ten -> VIET_TAT_PHONG.getOrDefault(ten, ten), 400, 135);
            BieuDoHelper.veBieuDoTron(jPanel2, dao.tyLeGioiTinh(),
                    Map.of("Nam", new Color(37, 99, 235), "Nữ", new Color(147, 197, 253)), 400, 115);
            BieuDoHelper.veBieuDoCot(jPanel3, dao.thongKeKhenThuongKyLuat(thang, nam), "VNĐ",
                    null, 400, 125);

            // 3. 4 bảng báo cáo
            doBang(tblNhanSu, new String[]{"Mã NV", "Họ tên", "Giới tính", "Phòng ban", "Chức vụ", "Trạng thái"},
                   dao.bangNhanSu(phong));
            doBang(tblLuong, new String[]{"Mã NV", "Họ tên", "Ngày công", "Lương CB", "Phụ cấp", "Thưởng", "Khấu trừ", "Tổng lương"},
                   dao.bangLuong(thang, nam, phong));
            doBang(tblChamCong, new String[]{"Mã NV", "Họ tên", "Ngày", "Giờ vào", "Giờ ra", "Trạng thái"},
                   dao.bangChamCong(thang, nam, phong));
            doBang(tblKTKL, new String[]{"Mã NV", "Họ tên", "Loại", "Ngày QĐ", "Hình thức", "Số tiền"},
                   dao.bangKTKL(thang, nam, phong));

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải thống kê: " + e.getMessage());
        }
    }

    private void doBang(JTable tbl, String[] cot, java.util.List<Object[]> ds) {
        javax.swing.table.DefaultTableModel m = new javax.swing.table.DefaultTableModel(cot, 0) {
            public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Object[] dong : ds) m.addRow(dong);
        tbl.setModel(m);
    }

    private void trangTriGiaoDien() {
        Color vienNhat = new Color(226, 232, 240); // #E2E8F0

        // FlatLaf đã tự làm phẳng JButton và JComboBox, chỉ cần chỉnh thêm con trỏ & font chữ nút
        for (JButton btn : new JButton[]{btnXem, btnXuatExcel, btnIn}) {
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        }
        btnIn.addActionListener(e -> BaoCaoHelper.xuatPDF(
                this, bangDangChon(), tieuDeBaoCao(), thongTinBoLoc(), tenFileMacDinh()));

        // Chỉnh khoảng dòng & đường kẻ cho 4 bảng (FlatLaf tự làm phẳng header)
        for (JScrollPane sp : new JScrollPane[]{cardNhanSu, cardLuong, cardChamCong, cardKTKL}) {
            sp.getViewport().setBackground(Color.WHITE);
            sp.setBorder(BorderFactory.createLineBorder(vienNhat));
        }
        for (JTable tbl : new JTable[]{tblNhanSu, tblLuong, tblChamCong, tblKTKL}) {
            tbl.setRowHeight(32);
            tbl.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            tbl.setGridColor(vienNhat);
            tbl.setShowVerticalLines(false);
            tbl.setSelectionBackground(new Color(219, 234, 254));
            tbl.setSelectionForeground(new Color(15, 23, 42));
            tbl.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
            tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
        }
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        pnlHeader1 = new javax.swing.JPanel();
        jLabel2 = new javax.swing.JLabel();
        cboPhongBan = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        cboThang = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cboNam = new javax.swing.JComboBox<>();
        btnXem = new javax.swing.JButton();
        btnXuatExcel = new javax.swing.JButton();
        btnIn = new javax.swing.JButton();
        pnlKPI = new javax.swing.JPanel();
        pnlTongNV = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        lblSo = new javax.swing.JLabel();
        lblChuThich = new javax.swing.JLabel();
        pnlQuyLuong = new javax.swing.JPanel();
        lblTieuDe1 = new javax.swing.JLabel();
        lblSo1 = new javax.swing.JLabel();
        lblChuThich1 = new javax.swing.JLabel();
        pnlKhenThuong = new javax.swing.JPanel();
        lblTieuDe2 = new javax.swing.JLabel();
        lblSo2 = new javax.swing.JLabel();
        lblChuThich2 = new javax.swing.JLabel();
        pnlTuyenDung = new javax.swing.JPanel();
        lblTieuDe3 = new javax.swing.JLabel();
        lblSo3 = new javax.swing.JLabel();
        lblChuThich3 = new javax.swing.JLabel();
        jPanel1 = new javax.swing.JPanel();
        jPanel2 = new javax.swing.JPanel();
        jPanel3 = new javax.swing.JPanel();
        pnlBaoCao = new javax.swing.JPanel();
        pnlTabBar = new javax.swing.JPanel();
        btnTabNhanSu = new javax.swing.JButton();
        btnTabLuong = new javax.swing.JButton();
        btnTabChamCong = new javax.swing.JButton();
        btnTabKTKL = new javax.swing.JButton();
        pnlNoiDungTab = new javax.swing.JPanel();
        cardNhanSu = new javax.swing.JScrollPane();
        tblNhanSu = new javax.swing.JTable();
        cardLuong = new javax.swing.JScrollPane();
        tblLuong = new javax.swing.JTable();
        cardChamCong = new javax.swing.JScrollPane();
        tblChamCong = new javax.swing.JTable();
        cardKTKL = new javax.swing.JScrollPane();
        tblKTKL = new javax.swing.JTable();

        setBackground(new java.awt.Color(241, 245, 249));
        setPreferredSize(new java.awt.Dimension(1100, 720));

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        jLabel1.setForeground(new java.awt.Color(15, 23, 42));
        jLabel1.setText("THỐNG KÊ & BÁO CÁO");

        pnlHeader1.setBackground(new java.awt.Color(255, 255, 255));
        pnlHeader1.setBorder(javax.swing.BorderFactory.createMatteBorder(1, 0, 0, 0, new java.awt.Color(241, 245, 249)));

        jLabel2.setText("Phòng ban:");

        cboPhongBan.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel3.setText("Tháng:");

        cboThang.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));

        jLabel4.setText("Năm:");

        cboNam.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboNam.addActionListener(this::cboNamActionPerformed);

        btnXem.setBackground(new java.awt.Color(37, 99, 235));
        btnXem.setForeground(new java.awt.Color(255, 255, 255));
        btnXem.setText("Xem Thống Kê");
        btnXem.addActionListener(this::btnXemActionPerformed);

        btnXuatExcel.setForeground(new java.awt.Color(22, 163, 74));
        btnXuatExcel.setText("Xuất Excel");
        btnXuatExcel.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(22, 163, 74)));
        btnXuatExcel.addActionListener(this::btnXuatExcelActionPerformed);

        btnIn.setForeground(new java.awt.Color(37, 99, 235));
        btnIn.setText("In Báo Cáo");
        btnIn.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(37, 99, 235)));

        javax.swing.GroupLayout pnlHeader1Layout = new javax.swing.GroupLayout(pnlHeader1);
        pnlHeader1.setLayout(pnlHeader1Layout);
        pnlHeader1Layout.setHorizontalGroup(
            pnlHeader1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeader1Layout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addComponent(jLabel2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 140, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(30, 30, 30)
                .addComponent(jLabel3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboThang, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addComponent(jLabel4)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(cboNam, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(38, 38, 38)
                .addComponent(btnXem, javax.swing.GroupLayout.PREFERRED_SIZE, 138, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(btnXuatExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 86, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addComponent(btnIn, javax.swing.GroupLayout.PREFERRED_SIZE, 72, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(27, 27, 27))
        );

        pnlHeader1Layout.linkSize(javax.swing.SwingConstants.HORIZONTAL, new java.awt.Component[] {btnIn, btnXem, btnXuatExcel});

        pnlHeader1Layout.setVerticalGroup(
            pnlHeader1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeader1Layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(pnlHeader1Layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cboPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4)
                    .addComponent(cboNam, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboThang, javax.swing.GroupLayout.PREFERRED_SIZE, 37, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3)
                    .addComponent(btnXuatExcel, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnIn, javax.swing.GroupLayout.PREFERRED_SIZE, 23, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlHeader1Layout.linkSize(javax.swing.SwingConstants.VERTICAL, new java.awt.Component[] {btnIn, btnXem, btnXuatExcel, cboNam});

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addComponent(jLabel1)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlHeaderLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 38, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(pnlHeader1, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18))
        );

        pnlKPI.setBackground(new java.awt.Color(241, 245, 249));
        pnlKPI.setLayout(new java.awt.GridLayout(1, 4, 15, 0));

        pnlTongNV.setBackground(new java.awt.Color(255, 255, 255));
        pnlTongNV.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDe.setText("Tổng số nhân sự");

        lblSo.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSo.setForeground(new java.awt.Color(15, 23, 42));
        lblSo.setText("jLabel6");

        lblChuThich.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThich.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThich.setText("jLabel7");

        javax.swing.GroupLayout pnlTongNVLayout = new javax.swing.GroupLayout(pnlTongNV);
        pnlTongNV.setLayout(pnlTongNVLayout);
        pnlTongNVLayout.setHorizontalGroup(
            pnlTongNVLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTongNVLayout.createSequentialGroup()
                .addGap(21, 21, 21)
                .addGroup(pnlTongNVLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDe)
                    .addComponent(lblChuThich)
                    .addComponent(lblSo))
                .addContainerGap(135, Short.MAX_VALUE))
        );
        pnlTongNVLayout.setVerticalGroup(
            pnlTongNVLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTongNVLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTieuDe)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSo)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblChuThich)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlKPI.add(pnlTongNV);

        pnlQuyLuong.setBackground(new java.awt.Color(255, 255, 255));
        pnlQuyLuong.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblTieuDe1.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDe1.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDe1.setText("Quỹ lương tháng");

        lblSo1.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSo1.setForeground(new java.awt.Color(15, 23, 42));
        lblSo1.setText("jLabel6");

        lblChuThich1.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThich1.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThich1.setText("jLabel7");

        javax.swing.GroupLayout pnlQuyLuongLayout = new javax.swing.GroupLayout(pnlQuyLuong);
        pnlQuyLuong.setLayout(pnlQuyLuongLayout);
        pnlQuyLuongLayout.setHorizontalGroup(
            pnlQuyLuongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlQuyLuongLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlQuyLuongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDe1)
                    .addComponent(lblChuThich1)
                    .addComponent(lblSo1))
                .addContainerGap(134, Short.MAX_VALUE))
        );
        pnlQuyLuongLayout.setVerticalGroup(
            pnlQuyLuongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlQuyLuongLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTieuDe1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSo1)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblChuThich1)
                .addGap(17, 17, 17))
        );

        pnlKPI.add(pnlQuyLuong);

        pnlKhenThuong.setBackground(new java.awt.Color(255, 255, 255));
        pnlKhenThuong.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblTieuDe2.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDe2.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDe2.setText("Khen thưởng (Tháng)");

        lblSo2.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSo2.setForeground(new java.awt.Color(15, 23, 42));
        lblSo2.setText("jLabel6");

        lblChuThich2.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThich2.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThich2.setText("jLabel7");

        javax.swing.GroupLayout pnlKhenThuongLayout = new javax.swing.GroupLayout(pnlKhenThuong);
        pnlKhenThuong.setLayout(pnlKhenThuongLayout);
        pnlKhenThuongLayout.setHorizontalGroup(
            pnlKhenThuongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlKhenThuongLayout.createSequentialGroup()
                .addGap(24, 24, 24)
                .addGroup(pnlKhenThuongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDe2)
                    .addComponent(lblChuThich2)
                    .addComponent(lblSo2))
                .addContainerGap(107, Short.MAX_VALUE))
        );
        pnlKhenThuongLayout.setVerticalGroup(
            pnlKhenThuongLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, pnlKhenThuongLayout.createSequentialGroup()
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addComponent(lblTieuDe2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSo2)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblChuThich2)
                .addGap(16, 16, 16))
        );

        pnlKPI.add(pnlKhenThuong);

        pnlTuyenDung.setBackground(new java.awt.Color(255, 255, 255));
        pnlTuyenDung.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblTieuDe3.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDe3.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDe3.setText("Tuyển dụng & Ứng viên");

        lblSo3.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSo3.setForeground(new java.awt.Color(15, 23, 42));
        lblSo3.setText("jLabel6");

        lblChuThich3.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThich3.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThich3.setText("jLabel7");

        javax.swing.GroupLayout pnlTuyenDungLayout = new javax.swing.GroupLayout(pnlTuyenDung);
        pnlTuyenDung.setLayout(pnlTuyenDungLayout);
        pnlTuyenDungLayout.setHorizontalGroup(
            pnlTuyenDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTuyenDungLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlTuyenDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDe3)
                    .addComponent(lblChuThich3)
                    .addComponent(lblSo3))
                .addContainerGap(97, Short.MAX_VALUE))
        );
        pnlTuyenDungLayout.setVerticalGroup(
            pnlTuyenDungLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlTuyenDungLayout.createSequentialGroup()
                .addContainerGap()
                .addComponent(lblTieuDe3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addComponent(lblSo3)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(lblChuThich3)
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pnlKPI.add(pnlTuyenDung);

        jPanel1.setBackground(new java.awt.Color(255, 255, 255));
        jPanel1.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "CƠ CẤU NHÂN SỰ THEO PHÒNG BAN", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        jPanel1.setMaximumSize(new java.awt.Dimension(350, 180));
        jPanel1.setMinimumSize(new java.awt.Dimension(350, 180));
        jPanel1.setPreferredSize(new java.awt.Dimension(350, 180));
        jPanel1.setLayout(new java.awt.BorderLayout());

        jPanel2.setBackground(new java.awt.Color(255, 255, 255));
        jPanel2.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "TỶ LỆ GIỚI TÍNH", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        jPanel2.setMaximumSize(new java.awt.Dimension(350, 150));
        jPanel2.setMinimumSize(new java.awt.Dimension(350, 150));
        jPanel2.setPreferredSize(new java.awt.Dimension(350, 150));
        jPanel2.setLayout(new java.awt.BorderLayout());

        jPanel3.setBackground(new java.awt.Color(255, 255, 255));
        jPanel3.setBorder(javax.swing.BorderFactory.createTitledBorder(null, "THỐNG KÊ KHEN THƯỞNG", javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", 1, 14))); // NOI18N
        jPanel3.setMaximumSize(new java.awt.Dimension(350, 150));
        jPanel3.setMinimumSize(new java.awt.Dimension(350, 150));
        jPanel3.setPreferredSize(new java.awt.Dimension(350, 150));
        jPanel3.setLayout(new java.awt.BorderLayout());

        pnlBaoCao.setBackground(new java.awt.Color(255, 255, 255));
        pnlBaoCao.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        pnlTabBar.setBackground(new java.awt.Color(255, 255, 255));
        pnlTabBar.setBorder(javax.swing.BorderFactory.createMatteBorder(0, 0, 0, 1, new java.awt.Color(226, 232, 240)));
        pnlTabBar.setLayout(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 15, 0));

        btnTabNhanSu.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        btnTabNhanSu.setText("Báo cáo Tổng hợp Nhân sự");
        btnTabNhanSu.setContentAreaFilled(false);
        btnTabNhanSu.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTabNhanSu.setFocusPainted(false);
        btnTabNhanSu.setMaximumSize(new java.awt.Dimension(160, 42));
        btnTabNhanSu.setMinimumSize(new java.awt.Dimension(160, 42));
        btnTabNhanSu.setPreferredSize(new java.awt.Dimension(160, 42));
        btnTabNhanSu.addActionListener(this::btnTabNhanSuActionPerformed);
        pnlTabBar.add(btnTabNhanSu);

        btnTabLuong.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        btnTabLuong.setText("Thống kê Lương");
        btnTabLuong.setContentAreaFilled(false);
        btnTabLuong.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTabLuong.setFocusPainted(false);
        btnTabLuong.setMaximumSize(new java.awt.Dimension(120, 42));
        btnTabLuong.setMinimumSize(new java.awt.Dimension(120, 42));
        btnTabLuong.setPreferredSize(new java.awt.Dimension(120, 42));
        btnTabLuong.addActionListener(this::btnTabLuongActionPerformed);
        pnlTabBar.add(btnTabLuong);

        btnTabChamCong.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        btnTabChamCong.setText("Thống kê Chấm công");
        btnTabChamCong.setContentAreaFilled(false);
        btnTabChamCong.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTabChamCong.setFocusPainted(false);
        btnTabChamCong.setMaximumSize(new java.awt.Dimension(130, 42));
        btnTabChamCong.setMinimumSize(new java.awt.Dimension(130, 42));
        btnTabChamCong.setPreferredSize(new java.awt.Dimension(130, 42));
        btnTabChamCong.addActionListener(this::btnTabChamCongActionPerformed);
        pnlTabBar.add(btnTabChamCong);

        btnTabKTKL.setFont(new java.awt.Font("Segoe UI", 1, 10)); // NOI18N
        btnTabKTKL.setText("Khen thưởng & Kỷ luật");
        btnTabKTKL.setContentAreaFilled(false);
        btnTabKTKL.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
        btnTabKTKL.setFocusPainted(false);
        btnTabKTKL.setMaximumSize(new java.awt.Dimension(150, 42));
        btnTabKTKL.setMinimumSize(new java.awt.Dimension(150, 42));
        btnTabKTKL.setPreferredSize(new java.awt.Dimension(150, 42));
        btnTabKTKL.addActionListener(this::btnTabKTKLActionPerformed);
        pnlTabBar.add(btnTabKTKL);

        pnlNoiDungTab.setBackground(new java.awt.Color(255, 255, 255));
        pnlNoiDungTab.setLayout(new java.awt.CardLayout());

        tblNhanSu.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        cardNhanSu.setViewportView(tblNhanSu);

        pnlNoiDungTab.add(cardNhanSu, "cardNhanSu");

        tblLuong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        cardLuong.setViewportView(tblLuong);

        pnlNoiDungTab.add(cardLuong, "cardLuong");

        tblChamCong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        cardChamCong.setViewportView(tblChamCong);

        pnlNoiDungTab.add(cardChamCong, "cardChamCong");

        tblKTKL.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Title 1", "Title 2", "Title 3", "Title 4"
            }
        ));
        cardKTKL.setViewportView(tblKTKL);

        pnlNoiDungTab.add(cardKTKL, "cardKTKL");

        javax.swing.GroupLayout pnlBaoCaoLayout = new javax.swing.GroupLayout(pnlBaoCao);
        pnlBaoCao.setLayout(pnlBaoCaoLayout);
        pnlBaoCaoLayout.setHorizontalGroup(
            pnlBaoCaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlNoiDungTab, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlTabBar, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        pnlBaoCaoLayout.setVerticalGroup(
            pnlBaoCaoLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBaoCaoLayout.createSequentialGroup()
                .addComponent(pnlTabBar, javax.swing.GroupLayout.PREFERRED_SIZE, 42, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlNoiDungTab, javax.swing.GroupLayout.DEFAULT_SIZE, 448, Short.MAX_VALUE))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(pnlKPI, javax.swing.GroupLayout.PREFERRED_SIZE, 1070, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(jPanel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(pnlBaoCao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                .addContainerGap(16, Short.MAX_VALUE))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addComponent(pnlKPI, javax.swing.GroupLayout.PREFERRED_SIZE, 94, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(jPanel1, javax.swing.GroupLayout.PREFERRED_SIZE, 165, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel2, javax.swing.GroupLayout.PREFERRED_SIZE, 145, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(jPanel3, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addComponent(pnlBaoCao, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cboNamActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboNamActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboNamActionPerformed

    private JTable bangDangChon() {
        switch (cardDangChon) {
            case "cardLuong":    return tblLuong;
            case "cardChamCong": return tblChamCong;
            case "cardKTKL":     return tblKTKL;
            default:             return tblNhanSu;
        }
    }

    private String tieuDeBaoCao() {
        String thoiGian = cboThang.getSelectedItem() + "/" + cboNam.getSelectedItem();
        switch (cardDangChon) {
            case "cardLuong":    return "Thống kê Lương - " + thoiGian;
            case "cardChamCong": return "Thống kê Chấm công - " + thoiGian;
            case "cardKTKL":     return "Khen thưởng & Kỷ luật - " + thoiGian;
            default:             return "Báo cáo Tổng hợp Nhân sự";
        }
    }

    private String thongTinBoLoc() {
        return "Phòng ban: " + cboPhongBan.getSelectedItem()
                + "   |   Thời gian: " + cboThang.getSelectedItem() + "/" + cboNam.getSelectedItem();
    }

    private String tenFileMacDinh() {
        String tg = "T" + (cboThang.getSelectedIndex() + 1) + "_" + cboNam.getSelectedItem();
        switch (cardDangChon) {
            case "cardLuong":    return "Thong_ke_luong_" + tg;
            case "cardChamCong": return "Thong_ke_cham_cong_" + tg;
            case "cardKTKL":     return "Khen_thuong_ky_luat_" + tg;
            default:             return "Bao_cao_nhan_su";
        }
    }

    private void btnXuatExcelActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXuatExcelActionPerformed
        BaoCaoHelper.xuatExcelCSV(this, bangDangChon(), tenFileMacDinh());
    }//GEN-LAST:event_btnXuatExcelActionPerformed

    private void btnTabNhanSuActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabNhanSuActionPerformed
        chonTab(btnTabNhanSu, "cardNhanSu");
    }//GEN-LAST:event_btnTabNhanSuActionPerformed

    private void btnTabLuongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabLuongActionPerformed
        chonTab(btnTabLuong, "cardLuong");
    }//GEN-LAST:event_btnTabLuongActionPerformed

    private void btnTabChamCongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabChamCongActionPerformed
        chonTab(btnTabChamCong, "cardChamCong");
    }//GEN-LAST:event_btnTabChamCongActionPerformed

    private void btnTabKTKLActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTabKTKLActionPerformed
        chonTab(btnTabKTKL, "cardKTKL");
    }//GEN-LAST:event_btnTabKTKLActionPerformed

    private void btnXemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXemActionPerformed
        taiTatCaThongKe();
    }//GEN-LAST:event_btnXemActionPerformed

    public static void main(String[] args) {
        
    }


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnIn;
    private javax.swing.JButton btnTabChamCong;
    private javax.swing.JButton btnTabKTKL;
    private javax.swing.JButton btnTabLuong;
    private javax.swing.JButton btnTabNhanSu;
    private javax.swing.JButton btnXem;
    private javax.swing.JButton btnXuatExcel;
    private javax.swing.JScrollPane cardChamCong;
    private javax.swing.JScrollPane cardKTKL;
    private javax.swing.JScrollPane cardLuong;
    private javax.swing.JScrollPane cardNhanSu;
    private javax.swing.JComboBox<String> cboNam;
    private javax.swing.JComboBox<String> cboPhongBan;
    private javax.swing.JComboBox<String> cboThang;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JPanel jPanel1;
    private javax.swing.JPanel jPanel2;
    private javax.swing.JPanel jPanel3;
    private javax.swing.JLabel lblChuThich;
    private javax.swing.JLabel lblChuThich1;
    private javax.swing.JLabel lblChuThich2;
    private javax.swing.JLabel lblChuThich3;
    private javax.swing.JLabel lblSo;
    private javax.swing.JLabel lblSo1;
    private javax.swing.JLabel lblSo2;
    private javax.swing.JLabel lblSo3;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTieuDe1;
    private javax.swing.JLabel lblTieuDe2;
    private javax.swing.JLabel lblTieuDe3;
    private javax.swing.JPanel pnlBaoCao;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlHeader1;
    private javax.swing.JPanel pnlKPI;
    private javax.swing.JPanel pnlKhenThuong;
    private javax.swing.JPanel pnlNoiDungTab;
    private javax.swing.JPanel pnlQuyLuong;
    private javax.swing.JPanel pnlTabBar;
    private javax.swing.JPanel pnlTongNV;
    private javax.swing.JPanel pnlTuyenDung;
    private javax.swing.JTable tblChamCong;
    private javax.swing.JTable tblKTKL;
    private javax.swing.JTable tblLuong;
    private javax.swing.JTable tblNhanSu;
    // End of variables declaration//GEN-END:variables
}
