package view;

import com.formdev.flatlaf.FlatClientProperties;
import dao.TuyenDungDAO;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Frame;
import java.sql.SQLException;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.UIHelper;

/**
 * Màn hình Quản lý Tuyển dụng & Ứng viên (có .form kéo-thả NetBeans + dùng KpiCardPanel + FlatLaf).
 */
public class TuyenDungPanel extends javax.swing.JPanel {

    private final TuyenDungDAO dao = new TuyenDungDAO();

    // Tái sử dụng 4 thẻ KpiCardPanel
    private final KpiCardPanel cardTinTD    = new KpiCardPanel("Tin tuyển dụng", "0 vị trí", "");
    private final KpiCardPanel cardUngVien  = new KpiCardPanel("Hồ sơ ứng viên", "0 ứng viên", "");
    private final KpiCardPanel cardLichPV   = new KpiCardPanel("Lịch phỏng vấn", "0 ứng viên", "Chờ phỏng vấn");
    private final KpiCardPanel cardKetQua   = new KpiCardPanel("Kết quả đạt", "0 đạt", "Tỷ lệ đạt: 0%");

    public TuyenDungPanel() {
        initComponents();
        cauHinhGiaoDien();
        napBoLoc();
        taiTatCaDuLieu();
    }

    private void cauHinhGiaoDien() {
        pnlKPI.add(cardTinTD);
        pnlKPI.add(cardUngVien);
        pnlKPI.add(cardLichPV);
        pnlKPI.add(cardKetQua);
        UIHelper.boTronPanel(12, cardTinTD, cardUngVien, cardLichPV, cardKetQua);

        UIHelper.placeholder(txtTimKiem, "Tìm kiếm vị trí, mã tin...");
        UIHelper.boTronText(10, txtTimKiem);
        UIHelper.boTronO(10, cboPhongBan, cboTrangThai);
        UIHelper.nutChinh(btnThem);
        UIHelper.nutVien(btnSua, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnXoa, UIHelper.MAU_NGUY_HIEM);
        UIHelper.boTronNut(10, btnThem, btnSua, btnXoa);

        tabChinh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        tabChinh.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE,
                FlatClientProperties.TABBED_PANE_TAB_TYPE_UNDERLINED);
        tabChinh.putClientProperty("JTabbedPane.selectedForeground", UIHelper.MAU_CHINH);
        tabChinh.putClientProperty("JTabbedPane.underlineColor", UIHelper.MAU_CHINH);

        UIHelper.dinhDangBang(spTuyenDung, tblTuyenDung);
        UIHelper.dinhDangBang(spUngVien, tblUngVien);
        UIHelper.dinhDangBang(spLichPV, tblLichPV);
        UIHelper.dinhDangBang(spKetQuaPV, tblKetQuaPV);

        lstUngVienMoi.setFont(UIHelper.FONT_THUONG);
        lstUngVienMoi.setFixedCellHeight(28);

        // Lọc tự động khi đổi combobox hoặc nhấn Enter trong ô tìm kiếm
        cboPhongBan.addActionListener(e -> taiBangTheoBoLoc());
        cboTrangThai.addActionListener(e -> taiBangTheoBoLoc());
        txtTimKiem.addActionListener(e -> taiBangTheoBoLoc());
    }

    private void napBoLoc() {
        cboPhongBan.removeAllItems();
        cboPhongBan.addItem("Tất cả phòng ban");
        try {
            for (String[] pb : dao.layDsPhongBan()) {
                cboPhongBan.addItem(pb[1]);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải phòng ban: " + e.getMessage());
        }
    }

    private void taiTatCaDuLieu() {
        taiKPI();
        taiBangTheoBoLoc();
        taiDanhSachMoiNop();
    }

    private void taiKPI() {
        try {
            int tongTin = dao.demTinTuyenDung(null);
            int dangTuyen = dao.demTinTuyenDung("Đang tuyển");
            int daDong = dao.demTinTuyenDung("Đã đóng");
            cardTinTD.setGiaTri(tongTin + " vị trí", dangTuyen + " đang tuyển | " + daDong + " đã đóng");

            int tongUV = dao.demTongUngVien();
            int trongThang = dao.demUngVienTrongThang();
            cardUngVien.setGiaTri(tongUV + " ứng viên", "Nộp trong tháng: " + trongThang);

            int choPV = dao.demKetQuaPhongVan("Chưa phỏng vấn");
            cardLichPV.setGiaTri(choPV + " ứng viên", "Chờ phỏng vấn");

            int dat = dao.demKetQuaPhongVan("Đạt");
            int tongPV = dao.demTongPhongVan();
            int tyLe = tongPV == 0 ? 0 : (int) Math.round(dat * 100.0 / tongPV);
            cardKetQua.setGiaTri(dat + " đạt", "Tỷ lệ đạt: " + tyLe + "%");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải số liệu KPI: " + e.getMessage());
        }
    }

    private void taiBangTheoBoLoc() {
        String tenPhong = cboPhongBan.getSelectedIndex() <= 0 ? null : cboPhongBan.getSelectedItem().toString();
        String trangThai = cboTrangThai.getSelectedIndex() <= 0 ? null : cboTrangThai.getSelectedItem().toString();
        String tuKhoa = txtTimKiem.getText();

        try {
            doBang(tblTuyenDung,
                    new String[]{"Mã tuyển dụng", "Tên vị trí", "Phòng ban", "Số lượng", "Ngày bắt đầu", "Ngày kết thúc", "Trạng thái", "Số ứng viên"},
                    dao.bangTuyenDung(tenPhong, trangThai, tuKhoa));
            ganMauTrangThai(tblTuyenDung, 6);

            doBang(tblUngVien,
                    new String[]{"Mã UV", "Họ tên", "Giới tính", "SĐT", "Email", "Vị trí ứng tuyển", "Ngày nộp"},
                    dao.bangUngVien(tenPhong, tuKhoa));

            doBang(tblLichPV,
                    new String[]{"ID", "Mã UV", "Họ tên", "Vị trí", "Ngày giờ PV", "Địa điểm", "Người PV", "Trạng thái"},
                    dao.bangLichPV(tenPhong, tuKhoa));
            anCotID(tblLichPV);
            ganMauTrangThai(tblLichPV, 7);

            doBang(tblKetQuaPV,
                    new String[]{"ID", "Mã UV", "Họ tên", "Vị trí", "Ngày PV", "Kết quả", "Nhận xét"},
                    dao.bangKetQuaPV(tenPhong, tuKhoa));
            anCotID(tblKetQuaPV);
            ganMauTrangThai(tblKetQuaPV, 5);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải dữ liệu bảng: " + e.getMessage());
        }
    }

    private void taiDanhSachMoiNop() {
        DefaultListModel<String> model = new DefaultListModel<>();
        try {
            for (String item : dao.dsUngVienMoiNop(8)) {
                model.addElement(item);
            }
            lstUngVienMoi.setModel(model);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải ứng viên mới: " + e.getMessage());
        }
    }

    private void doBang(JTable tbl, String[] cot, List<Object[]> ds) {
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

    private void anCotID(JTable tbl) {
        tbl.getColumnModel().getColumn(0).setMinWidth(0);
        tbl.getColumnModel().getColumn(0).setMaxWidth(0);
        tbl.getColumnModel().getColumn(0).setPreferredWidth(0);
    }

    private void ganMauTrangThai(JTable tbl, int colIndex) {
        tbl.getColumnModel().getColumn(colIndex).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                String text = value == null ? "" : value.toString();
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                if (!isSelected) {
                    if ("Đang tuyển".equals(text) || "Đạt".equals(text)) {
                        lbl.setForeground(new Color(22, 163, 74));
                    } else if ("Không đạt".equals(text)) {
                        lbl.setForeground(new Color(220, 38, 38));
                    } else if ("Chưa phỏng vấn".equals(text)) {
                        lbl.setForeground(new Color(217, 119, 6));
                    } else {
                        lbl.setForeground(new Color(100, 116, 139));
                    }
                }
                return lbl;
            }
        });
    }

    private Frame layFrameCha() {
        return (Frame) SwingUtilities.getWindowAncestor(this);
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlHeader = new javax.swing.JPanel();
        lblTieuDe = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        cboPhongBan = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        txtTimKiem = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        pnlKPI = new javax.swing.JPanel();
        pnlNoiDung = new javax.swing.JPanel();
        tabChinh = new javax.swing.JTabbedPane();
        spTuyenDung = new javax.swing.JScrollPane();
        tblTuyenDung = new javax.swing.JTable();
        spUngVien = new javax.swing.JScrollPane();
        tblUngVien = new javax.swing.JTable();
        spLichPV = new javax.swing.JScrollPane();
        tblLichPV = new javax.swing.JTable();
        spKetQuaPV = new javax.swing.JScrollPane();
        tblKetQuaPV = new javax.swing.JTable();
        pnlPhu = new javax.swing.JPanel();
        lblTieuDePhu = new javax.swing.JLabel();
        spPhu = new javax.swing.JScrollPane();
        lstUngVienMoi = new javax.swing.JList<>();

        setBackground(new java.awt.Color(241, 245, 249));
        setPreferredSize(new java.awt.Dimension(1100, 740));

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDe.setText("QUẢN LÝ TUYỂN DỤNG & ỨNG VIÊN");

        jLabel1.setText("Phòng ban:");

        jLabel2.setText("Trạng thái:");

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đang tuyển", "Đã đóng" }));

        btnThem.setBackground(new java.awt.Color(37, 99, 235));
        btnThem.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnThem.setForeground(new java.awt.Color(255, 255, 255));
        btnThem.setText("+ Thêm mới");
        btnThem.addActionListener(this::btnThemActionPerformed);

        btnSua.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnSua.setForeground(new java.awt.Color(37, 99, 235));
        btnSua.setText("Sửa");
        btnSua.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(37, 99, 235)));
        btnSua.addActionListener(this::btnSuaActionPerformed);

        btnXoa.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnXoa.setForeground(new java.awt.Color(220, 38, 38));
        btnXoa.setText("Xóa");
        btnXoa.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(220, 38, 38)));
        btnXoa.addActionListener(this::btnXoaActionPerformed);

        javax.swing.GroupLayout pnlHeaderLayout = new javax.swing.GroupLayout(pnlHeader);
        pnlHeader.setLayout(pnlHeaderLayout);
        pnlHeaderLayout.setHorizontalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDe)
                    .addGroup(pnlHeaderLayout.createSequentialGroup()
                        .addComponent(jLabel1)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 155, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(jLabel2)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 120, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(14, 14, 14)
                        .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 200, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(8, 8, 8)
                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 80, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(20, 20, 20))
        );
        pnlHeaderLayout.setVerticalGroup(
            pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlHeaderLayout.createSequentialGroup()
                .addGap(14, 14, 14)
                .addComponent(lblTieuDe)
                .addGap(12, 12, 12)
                .addGroup(pnlHeaderLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(cboPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTimKiem, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(14, Short.MAX_VALUE))
        );

        pnlKPI.setBackground(new java.awt.Color(241, 245, 249));
        pnlKPI.setLayout(new java.awt.GridLayout(1, 4, 15, 0));

        pnlNoiDung.setBackground(new java.awt.Color(255, 255, 255));
        pnlNoiDung.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlNoiDung.setLayout(new java.awt.BorderLayout());

        spTuyenDung.setViewportView(tblTuyenDung);
        tabChinh.addTab("Tin tuyển dụng", spTuyenDung);

        spUngVien.setViewportView(tblUngVien);
        tabChinh.addTab("Hồ sơ ứng viên", spUngVien);

        spLichPV.setViewportView(tblLichPV);
        tabChinh.addTab("Lịch phỏng vấn", spLichPV);

        spKetQuaPV.setViewportView(tblKetQuaPV);
        tabChinh.addTab("Kết quả phỏng vấn", spKetQuaPV);

        pnlNoiDung.add(tabChinh, java.awt.BorderLayout.CENTER);

        pnlPhu.setBackground(new java.awt.Color(255, 255, 255));
        pnlPhu.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblTieuDePhu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        lblTieuDePhu.setText("<html>Thông tin nhanh &amp; Ứng<br>viên mới nộp</html>");

        spPhu.setBorder(null);
        spPhu.setViewportView(lstUngVienMoi);

        javax.swing.GroupLayout pnlPhuLayout = new javax.swing.GroupLayout(pnlPhu);
        pnlPhu.setLayout(pnlPhuLayout);
        pnlPhuLayout.setHorizontalGroup(
            pnlPhuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPhuLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addGroup(pnlPhuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDePhu, javax.swing.GroupLayout.DEFAULT_SIZE, 184, Short.MAX_VALUE)
                    .addComponent(spPhu, javax.swing.GroupLayout.PREFERRED_SIZE, 0, Short.MAX_VALUE))
                .addGap(12, 12, 12))
        );
        pnlPhuLayout.setVerticalGroup(
            pnlPhuLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlPhuLayout.createSequentialGroup()
                .addGap(12, 12, 12)
                .addComponent(lblTieuDePhu, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(8, 8, 8)
                .addComponent(spPhu)
                .addGap(12, 12, 12))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlKPI, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(pnlNoiDung, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addGap(12, 12, 12)
                        .addComponent(pnlPhu, javax.swing.GroupLayout.PREFERRED_SIZE, 210, javax.swing.GroupLayout.PREFERRED_SIZE)))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlKPI, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlNoiDung, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlPhu, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(14, 14, 14))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {
        int tab = tabChinh.getSelectedIndex();
        if (tab == 0) {
            new TuyenDungDialog(layFrameCha(), null, this::taiTatCaDuLieu).setVisible(true);
        } else if (tab == 1) {
            new UngVienDialog(layFrameCha(), null, this::taiTatCaDuLieu).setVisible(true);
        } else {
            new PhongVanDialog(layFrameCha(), null, this::taiTatCaDuLieu).setVisible(true);
        }
    }

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {
        int tab = tabChinh.getSelectedIndex();
        if (tab == 0) {
            int row = tblTuyenDung.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 tin tuyển dụng để sửa!");
                return;
            }
            String maTD = tblTuyenDung.getValueAt(row, 0).toString();
            new TuyenDungDialog(layFrameCha(), maTD, this::taiTatCaDuLieu).setVisible(true);
        } else if (tab == 1) {
            int row = tblUngVien.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 ứng viên để sửa!");
                return;
            }
            String maUV = tblUngVien.getValueAt(row, 0).toString();
            new UngVienDialog(layFrameCha(), maUV, this::taiTatCaDuLieu).setVisible(true);
        } else {
            JTable tbl = (tab == 2) ? tblLichPV : tblKetQuaPV;
            int row = tbl.getSelectedRow();
            if (row < 0) {
                JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 lịch phỏng vấn để cập nhật!");
                return;
            }
            int id = Integer.parseInt(tbl.getValueAt(row, 0).toString());
            new PhongVanDialog(layFrameCha(), id, this::taiTatCaDuLieu).setVisible(true);
        }
    }

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {
        int tab = tabChinh.getSelectedIndex();
        try {
            if (tab == 0) {
                int row = tblTuyenDung.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 tin tuyển dụng để xóa!");
                    return;
                }
                String maTD = tblTuyenDung.getValueAt(row, 0).toString();
                if (dao.demUngVienTheoTin(maTD) > 0) {
                    JOptionPane.showMessageDialog(this, "Tin \"" + maTD + "\" đã có ứng viên nộp hồ sơ, không thể xóa!");
                    return;
                }
                if (JOptionPane.showConfirmDialog(this, "Xóa tin tuyển dụng \"" + maTD + "\"?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dao.xoaTin(maTD);
                    taiTatCaDuLieu();
                }
            } else if (tab == 1) {
                int row = tblUngVien.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 ứng viên để xóa!");
                    return;
                }
                String maUV = tblUngVien.getValueAt(row, 0).toString();
                if (JOptionPane.showConfirmDialog(this, "Xóa ứng viên \"" + maUV + "\" (sẽ xóa luôn lịch PV liên quan)?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dao.xoaUngVien(maUV);
                    taiTatCaDuLieu();
                }
            } else {
                JTable tbl = (tab == 2) ? tblLichPV : tblKetQuaPV;
                int row = tbl.getSelectedRow();
                if (row < 0) {
                    JOptionPane.showMessageDialog(this, "Vui lòng chọn 1 lịch phỏng vấn để xóa!");
                    return;
                }
                int id = Integer.parseInt(tbl.getValueAt(row, 0).toString());
                if (JOptionPane.showConfirmDialog(this, "Xóa lịch phỏng vấn đã chọn?", "Xác nhận", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION) {
                    dao.xoaPhongVan(id);
                    taiTatCaDuLieu();
                }
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xóa dữ liệu: " + e.getMessage());
        }
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboPhongBan;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTieuDePhu;
    private javax.swing.JList<String> lstUngVienMoi;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlKPI;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JPanel pnlPhu;
    private javax.swing.JScrollPane spKetQuaPV;
    private javax.swing.JScrollPane spLichPV;
    private javax.swing.JScrollPane spPhu;
    private javax.swing.JScrollPane spTuyenDung;
    private javax.swing.JScrollPane spUngVien;
    private javax.swing.JTabbedPane tabChinh;
    private javax.swing.JTable tblKetQuaPV;
    private javax.swing.JTable tblLichPV;
    private javax.swing.JTable tblTuyenDung;
    private javax.swing.JTable tblUngVien;
    private javax.swing.JTextField txtTimKiem;
    // End of variables declaration//GEN-END:variables
}
