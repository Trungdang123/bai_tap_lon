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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.UIHelper;

public class TuyenDungPanel extends javax.swing.JPanel {

    private final TuyenDungDAO dao = new TuyenDungDAO();

    public TuyenDungPanel() {
        initComponents();
        cauHinhGiaoDien();
        napBoLoc();
        taiTatCaDuLieu();
    }

    private void cauHinhGiaoDien() {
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
    }

    private void taiKPI() {
        try {
            int tongTin = dao.demTinTuyenDung(null);
            int dangTuyen = dao.demTinTuyenDung("Đang tuyển");
            int daDong = dao.demTinTuyenDung("Đã đóng");
            lblSoTin.setText(tongTin + " vị trí");
            lblChuThichTin.setText(dangTuyen + " đang tuyển | " + daDong + " đã đóng");

            int tongUV = dao.demTongUngVien();
            int trongThang = dao.demUngVienTrongThang();
            lblSoUV.setText(tongUV + " ứng viên");
            lblChuThichUV.setText("Nộp trong tháng: " + trongThang);

            int choPV = dao.demKetQuaPhongVan("Chưa phỏng vấn");
            lblSoPV.setText(choPV + " ứng viên");
            lblChuThichPV.setText("Chờ phỏng vấn");

            int dat = dao.demKetQuaPhongVan("Đạt");
            int tongPV = dao.demTongPhongVan();
            int tyLe = tongPV == 0 ? 0 : (int) Math.round(dat * 100.0 / tongPV);
            lblSoKQ.setText(dat + " đạt");
            lblChuThichKQ.setText("Tỷ lệ đạt: " + tyLe + "%");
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
                        lbl.setForeground(UIHelper.MAU_THANH_CONG);
                    } else if ("Không đạt".equals(text)) {
                        lbl.setForeground(UIHelper.MAU_NGUY_HIEM);
                    } else if ("Chưa phỏng vấn".equals(text)) {
                        lbl.setForeground(UIHelper.MAU_CANH_BAO);
                    } else {
                        lbl.setForeground(UIHelper.MAU_CHU_PHU);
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
        pnlKpiTin = new javax.swing.JPanel();
        lblTieuDeTin = new javax.swing.JLabel();
        lblSoTin = new javax.swing.JLabel();
        lblChuThichTin = new javax.swing.JLabel();
        pnlKpiUV = new javax.swing.JPanel();
        lblTieuDeUV = new javax.swing.JLabel();
        lblSoUV = new javax.swing.JLabel();
        lblChuThichUV = new javax.swing.JLabel();
        pnlKpiPV = new javax.swing.JPanel();
        lblTieuDePV = new javax.swing.JLabel();
        lblSoPV = new javax.swing.JLabel();
        lblChuThichPV = new javax.swing.JLabel();
        pnlKpiKQ = new javax.swing.JPanel();
        lblTieuDeKQ = new javax.swing.JLabel();
        lblSoKQ = new javax.swing.JLabel();
        lblChuThichKQ = new javax.swing.JLabel();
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

        setBackground(new java.awt.Color(241, 245, 249));
        setPreferredSize(new java.awt.Dimension(1100, 740));

        pnlHeader.setBackground(new java.awt.Color(255, 255, 255));

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 20)); // NOI18N
        lblTieuDe.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDe.setText("QUẢN LÝ TUYỂN DỤNG & ỨNG VIÊN");

        jLabel1.setText("Phòng ban:");

        jLabel2.setText("Trạng thái:");

        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Tất cả", "Đang tuyển", "Đã đóng" }));
        cboTrangThai.addActionListener(this::cboTrangThaiActionPerformed);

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

        pnlKpiTin.setBackground(new java.awt.Color(255, 255, 255));
        pnlKpiTin.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(10, 18, 10, 14)));
        pnlKpiTin.setLayout(new java.awt.GridLayout(3, 1, 0, 2));

        lblTieuDeTin.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDeTin.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeTin.setText("Tin tuyển dụng");
        pnlKpiTin.add(lblTieuDeTin);

        lblSoTin.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSoTin.setForeground(new java.awt.Color(15, 23, 42));
        lblSoTin.setText("0 vị trí");
        pnlKpiTin.add(lblSoTin);

        lblChuThichTin.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThichTin.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThichTin.setText("0 đang tuyển | 0 đã đóng");
        pnlKpiTin.add(lblChuThichTin);

        pnlKPI.add(pnlKpiTin);

        pnlKpiUV.setBackground(new java.awt.Color(255, 255, 255));
        pnlKpiUV.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(10, 18, 10, 14)));
        pnlKpiUV.setLayout(new java.awt.GridLayout(3, 1, 0, 2));

        lblTieuDeUV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDeUV.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeUV.setText("Hồ sơ ứng viên");
        pnlKpiUV.add(lblTieuDeUV);

        lblSoUV.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSoUV.setForeground(new java.awt.Color(15, 23, 42));
        lblSoUV.setText("0 ứng viên");
        pnlKpiUV.add(lblSoUV);

        lblChuThichUV.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThichUV.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThichUV.setText("Nộp trong tháng: 0");
        pnlKpiUV.add(lblChuThichUV);

        pnlKPI.add(pnlKpiUV);

        pnlKpiPV.setBackground(new java.awt.Color(255, 255, 255));
        pnlKpiPV.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(10, 18, 10, 14)));
        pnlKpiPV.setLayout(new java.awt.GridLayout(3, 1, 0, 2));

        lblTieuDePV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDePV.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDePV.setText("Lịch phỏng vấn");
        pnlKpiPV.add(lblTieuDePV);

        lblSoPV.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSoPV.setForeground(new java.awt.Color(15, 23, 42));
        lblSoPV.setText("0 ứng viên");
        pnlKpiPV.add(lblSoPV);

        lblChuThichPV.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThichPV.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThichPV.setText("Chờ phỏng vấn");
        pnlKpiPV.add(lblChuThichPV);

        pnlKPI.add(pnlKpiPV);

        pnlKpiKQ.setBackground(new java.awt.Color(255, 255, 255));
        pnlKpiKQ.setBorder(javax.swing.BorderFactory.createCompoundBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)), javax.swing.BorderFactory.createEmptyBorder(10, 18, 10, 14)));
        pnlKpiKQ.setLayout(new java.awt.GridLayout(3, 1, 0, 2));

        lblTieuDeKQ.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        lblTieuDeKQ.setForeground(new java.awt.Color(15, 23, 42));
        lblTieuDeKQ.setText("Kết quả đạt");
        pnlKpiKQ.add(lblTieuDeKQ);

        lblSoKQ.setFont(new java.awt.Font("Segoe UI", 1, 22)); // NOI18N
        lblSoKQ.setForeground(new java.awt.Color(15, 23, 42));
        lblSoKQ.setText("0 đạt");
        pnlKpiKQ.add(lblSoKQ);

        lblChuThichKQ.setFont(new java.awt.Font("Segoe UI", 0, 11)); // NOI18N
        lblChuThichKQ.setForeground(new java.awt.Color(100, 116, 139));
        lblChuThichKQ.setText("Tỷ lệ đạt: 0%");
        pnlKpiKQ.add(lblChuThichKQ);

        pnlKPI.add(pnlKpiKQ);

        pnlNoiDung.setBackground(new java.awt.Color(255, 255, 255));
        pnlNoiDung.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));
        pnlNoiDung.setLayout(new java.awt.BorderLayout());

        spTuyenDung.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblTuyenDung.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblTuyenDung.setForeground(new java.awt.Color(15, 23, 42));
        tblTuyenDung.setGridColor(new java.awt.Color(226, 232, 240));
        tblTuyenDung.setRowHeight(32);
        tblTuyenDung.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblTuyenDung.setSelectionForeground(new java.awt.Color(15, 23, 42));
        spTuyenDung.setViewportView(tblTuyenDung);

        tabChinh.addTab("Tin tuyển dụng", spTuyenDung);

        spUngVien.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblUngVien.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblUngVien.setForeground(new java.awt.Color(15, 23, 42));
        tblUngVien.setGridColor(new java.awt.Color(226, 232, 240));
        tblUngVien.setRowHeight(32);
        tblUngVien.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblUngVien.setSelectionForeground(new java.awt.Color(15, 23, 42));
        spUngVien.setViewportView(tblUngVien);

        tabChinh.addTab("Hồ sơ ứng viên", spUngVien);

        spLichPV.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblLichPV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblLichPV.setForeground(new java.awt.Color(15, 23, 42));
        tblLichPV.setGridColor(new java.awt.Color(226, 232, 240));
        tblLichPV.setRowHeight(32);
        tblLichPV.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblLichPV.setSelectionForeground(new java.awt.Color(15, 23, 42));
        spLichPV.setViewportView(tblLichPV);

        tabChinh.addTab("Lịch phỏng vấn", spLichPV);

        spKetQuaPV.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblKetQuaPV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblKetQuaPV.setForeground(new java.awt.Color(15, 23, 42));
        tblKetQuaPV.setGridColor(new java.awt.Color(226, 232, 240));
        tblKetQuaPV.setRowHeight(32);
        tblKetQuaPV.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblKetQuaPV.setSelectionForeground(new java.awt.Color(15, 23, 42));
        spKetQuaPV.setViewportView(tblKetQuaPV);

        tabChinh.addTab("Kết quả phỏng vấn", spKetQuaPV);

        pnlNoiDung.add(tabChinh, java.awt.BorderLayout.CENTER);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlHeader, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(pnlKPI, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addComponent(pnlNoiDung, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addGap(16, 16, 16))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlHeader, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlKPI, javax.swing.GroupLayout.PREFERRED_SIZE, 96, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(12, 12, 12)
                .addComponent(pnlNoiDung, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                .addGap(14, 14, 14))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void cboTrangThaiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboTrangThaiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboTrangThaiActionPerformed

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
    private javax.swing.JLabel lblChuThichKQ;
    private javax.swing.JLabel lblChuThichPV;
    private javax.swing.JLabel lblChuThichTin;
    private javax.swing.JLabel lblChuThichUV;
    private javax.swing.JLabel lblSoKQ;
    private javax.swing.JLabel lblSoPV;
    private javax.swing.JLabel lblSoTin;
    private javax.swing.JLabel lblSoUV;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JLabel lblTieuDeKQ;
    private javax.swing.JLabel lblTieuDePV;
    private javax.swing.JLabel lblTieuDeTin;
    private javax.swing.JLabel lblTieuDeUV;
    private javax.swing.JPanel pnlHeader;
    private javax.swing.JPanel pnlKPI;
    private javax.swing.JPanel pnlKpiKQ;
    private javax.swing.JPanel pnlKpiPV;
    private javax.swing.JPanel pnlKpiTin;
    private javax.swing.JPanel pnlKpiUV;
    private javax.swing.JPanel pnlNoiDung;
    private javax.swing.JScrollPane spKetQuaPV;
    private javax.swing.JScrollPane spLichPV;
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
