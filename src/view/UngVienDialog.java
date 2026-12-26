package view;

import dao.TuyenDungDAO;
import java.awt.Frame;
import java.sql.Date;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JOptionPane;
import util.UIHelper;

/**
 * Dialog Thêm / Sửa Hồ sơ ứng viên (có .form kéo-thả NetBeans).
 */
public class UngVienDialog extends javax.swing.JDialog {

    private final TuyenDungDAO dao = new TuyenDungDAO();
    private final boolean cheDoSua;
    private final Runnable onSuccess;
    private List<String[]> dsTinTD;

    public UngVienDialog(Frame parent, String maUV, Runnable onSuccess) {
        super(parent, true);
        this.cheDoSua = (maUV != null);
        this.onSuccess = onSuccess;
        initComponents();
        cauHinhGiaoDien();
        napTinTuyenDung();

        if (cheDoSua) {
            lblTieuDe.setText("CẬP NHẬT HỒ SƠ ỨNG VIÊN");
            txtMaUV.setEditable(false);
            napDuLieuSua(maUV);
        } else {
            txtNgayNop.setText(LocalDate.now().toString());
        }
    }

    private void cauHinhGiaoDien() {
        UIHelper.boTronText(8, txtMaUV, txtHoTen, txtNgaySinh, txtSDT, txtEmail, txtDiaChi, txtNgayNop, txtGhiChu);
        UIHelper.boTronO(8, cboTinTD, cboGioiTinh);
        UIHelper.nutChinh(btnLuu);
        UIHelper.nutVien(btnHuy, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnLuu, btnHuy);
    }

    private void napTinTuyenDung() {
        cboTinTD.removeAllItems();
        try {
            dsTinTD = dao.layDsTinTuyenDungCombo();
            for (String[] tin : dsTinTD) {
                cboTinTD.addItem(tin[0] + " - " + tin[1]);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách tin tuyển dụng: " + e.getMessage());
        }
    }

    private void napDuLieuSua(String maUV) {
        try {
            Object[] row = dao.layUngVienTheoMa(maUV);
            if (row == null) {
                return;
            }
            txtMaUV.setText(row[0].toString());
            String maTD = row[1].toString();
            for (int i = 0; i < dsTinTD.size(); i++) {
                if (dsTinTD.get(i)[0].equals(maTD)) {
                    cboTinTD.setSelectedIndex(i);
                    break;
                }
            }
            txtHoTen.setText(row[2].toString());
            cboGioiTinh.setSelectedItem(row[3].toString());
            txtNgaySinh.setText(row[4] == null ? "" : row[4].toString());
            txtSDT.setText(row[5] == null ? "" : row[5].toString());
            txtEmail.setText(row[6] == null ? "" : row[6].toString());
            txtDiaChi.setText(row[7] == null ? "" : row[7].toString());
            txtNgayNop.setText(row[8] == null ? "" : row[8].toString());
            txtGhiChu.setText(row[9] == null ? "" : row[9].toString());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải hồ sơ ứng viên: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieuDe = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        txtMaUV = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        cboTinTD = new javax.swing.JComboBox<>();
        jLabel3 = new javax.swing.JLabel();
        txtHoTen = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        cboGioiTinh = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        txtNgaySinh = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtSDT = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        txtEmail = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        txtDiaChi = new javax.swing.JTextField();
        jLabel9 = new javax.swing.JLabel();
        txtNgayNop = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        txtGhiChu = new javax.swing.JTextField();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Hồ sơ ứng viên");
        setModal(true);
        setResizable(false);

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDe.setText("THÊM HỒ SƠ ỨNG VIÊN");

        jLabel1.setText("Mã ứng viên:");
        jLabel2.setText("Vị trí ứng tuyển:");
        jLabel3.setText("Họ tên:");
        jLabel4.setText("Giới tính:");
        cboGioiTinh.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Nam", "Nữ", "Khác" }));
        jLabel5.setText("Ngày sinh:");
        txtNgaySinh.setToolTipText("yyyy-MM-dd");
        jLabel6.setText("Số điện thoại:");
        jLabel7.setText("Email:");
        jLabel8.setText("Địa chỉ:");
        jLabel9.setText("Ngày nộp hồ sơ:");
        txtNgayNop.setToolTipText("yyyy-MM-dd");
        jLabel10.setText("Ghi chú:");

        btnLuu.setBackground(new java.awt.Color(37, 99, 235));
        btnLuu.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        btnLuu.setForeground(new java.awt.Color(255, 255, 255));
        btnLuu.setText("Lưu");
        btnLuu.addActionListener(this::btnLuuActionPerformed);

        btnHuy.setText("Hủy");
        btnHuy.addActionListener(this::btnHuyActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(20, 20, 20)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(lblTieuDe, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                    .addGroup(javax.swing.GroupLayout.Alignment.TRAILING, layout.createSequentialGroup()
                        .addGap(0, 0, Short.MAX_VALUE)
                        .addComponent(btnLuu, javax.swing.GroupLayout.PREFERRED_SIZE, 100, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                        .addComponent(btnHuy, javax.swing.GroupLayout.PREFERRED_SIZE, 90, javax.swing.GroupLayout.PREFERRED_SIZE))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel10, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtMaUV, javax.swing.GroupLayout.DEFAULT_SIZE, 280, Short.MAX_VALUE)
                            .addComponent(cboTinTD, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtHoTen)
                            .addComponent(cboGioiTinh, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNgaySinh)
                            .addComponent(txtSDT)
                            .addComponent(txtEmail)
                            .addComponent(txtDiaChi)
                            .addComponent(txtNgayNop)
                            .addComponent(txtGhiChu))))
                .addGap(20, 20, 20))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblTieuDe, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(txtMaUV, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(cboTinTD, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtHoTen, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(cboGioiTinh, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtNgaySinh, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtSDT, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(txtEmail, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtDiaChi, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel9)
                    .addComponent(txtNgayNop, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(8, 8, 8)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel10)
                    .addComponent(txtGhiChu, javax.swing.GroupLayout.PREFERRED_SIZE, 28, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnHuy, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLuu, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addContainerGap(16, Short.MAX_VALUE))
        );

        pack();
        setLocationRelativeTo(null);
    }// </editor-fold>//GEN-END:initComponents

    private void btnLuuActionPerformed(java.awt.event.ActionEvent evt) {
        String maUV = txtMaUV.getText().trim();
        String hoTen = txtHoTen.getText().trim();
        if (maUV.isEmpty() || hoTen.isEmpty() || cboTinTD.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã ứng viên, Họ tên và chọn Vị trí ứng tuyển!");
            return;
        }

        Date ngaySinh = null;
        Date ngayNop = null;
        try {
            if (!txtNgaySinh.getText().trim().isEmpty()) {
                ngaySinh = Date.valueOf(txtNgaySinh.getText().trim());
            }
            if (!txtNgayNop.getText().trim().isEmpty()) {
                ngayNop = Date.valueOf(txtNgayNop.getText().trim());
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày phải theo định dạng yyyy-MM-dd (ví dụ: 2000-05-20)!");
            return;
        }

        String maTD = dsTinTD.get(cboTinTD.getSelectedIndex())[0];
        String gioiTinh = cboGioiTinh.getSelectedItem().toString();
        String sdt = txtSDT.getText().trim();
        String email = txtEmail.getText().trim();
        String diaChi = txtDiaChi.getText().trim();
        String ghiChu = txtGhiChu.getText().trim();

        try {
            boolean ok = cheDoSua
                    ? dao.suaUngVien(maUV, maTD, hoTen, gioiTinh, ngaySinh, sdt, email, diaChi, ngayNop, ghiChu)
                    : dao.themUngVien(maUV, maTD, hoTen, gioiTinh, ngaySinh, sdt, email, diaChi, ngayNop, ghiChu);
            if (ok) {
                JOptionPane.showMessageDialog(this, cheDoSua ? "Cập nhật ứng viên thành công!" : "Thêm ứng viên thành công!");
                if (onSuccess != null) {
                    onSuccess.run();
                }
                dispose();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu ứng viên: " + e.getMessage());
        }
    }

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboGioiTinh;
    private javax.swing.JComboBox<String> cboTinTD;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JTextField txtDiaChi;
    private javax.swing.JTextField txtEmail;
    private javax.swing.JTextField txtGhiChu;
    private javax.swing.JTextField txtHoTen;
    private javax.swing.JTextField txtMaUV;
    private javax.swing.JTextField txtNgayNop;
    private javax.swing.JTextField txtNgaySinh;
    private javax.swing.JTextField txtSDT;
    // End of variables declaration//GEN-END:variables
}
