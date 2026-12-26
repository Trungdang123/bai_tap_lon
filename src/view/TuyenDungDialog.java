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
 * Dialog Thêm / Sửa Tin tuyển dụng (có .form kéo-thả NetBeans).
 */
public class TuyenDungDialog extends javax.swing.JDialog {

    private final TuyenDungDAO dao = new TuyenDungDAO();
    private final boolean cheDoSua;
    private final Runnable onSuccess;
    private List<String[]> dsPhongBan;

    public TuyenDungDialog(Frame parent, String maTD, Runnable onSuccess) {
        super(parent, true);
        this.cheDoSua = (maTD != null);
        this.onSuccess = onSuccess;
        initComponents();
        cauHinhGiaoDien();
        napPhongBan();

        if (cheDoSua) {
            lblTieuDe.setText("CẬP NHẬT TIN TUYỂN DỤNG");
            txtMaTD.setEditable(false);
            napDuLieuSua(maTD);
        } else {
            txtNgayBD.setText(LocalDate.now().toString());
            txtNgayKT.setText(LocalDate.now().plusMonths(1).toString());
        }
    }

    private void cauHinhGiaoDien() {
        UIHelper.boTronText(8, txtMaTD, txtTenViTri, txtSoLuong, txtNgayBD, txtNgayKT, txtMoTa);
        UIHelper.boTronO(8, cboPhongBan, cboTrangThai);
        UIHelper.nutChinh(btnLuu);
        UIHelper.nutVien(btnHuy, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnLuu, btnHuy);
    }

    private void napPhongBan() {
        cboPhongBan.removeAllItems();
        try {
            dsPhongBan = dao.layDsPhongBan();
            for (String[] pb : dsPhongBan) {
                cboPhongBan.addItem(pb[0] + " - " + pb[1]);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải phòng ban: " + e.getMessage());
        }
    }

    private void napDuLieuSua(String maTD) {
        try {
            Object[] row = dao.layTinTheoMa(maTD);
            if (row == null) {
                return;
            }
            txtMaTD.setText(row[0].toString());
            txtTenViTri.setText(row[1].toString());
            String maPhong = row[2] == null ? "" : row[2].toString();
            for (int i = 0; i < dsPhongBan.size(); i++) {
                if (dsPhongBan.get(i)[0].equals(maPhong)) {
                    cboPhongBan.setSelectedIndex(i);
                    break;
                }
            }
            txtSoLuong.setText(row[3].toString());
            txtNgayBD.setText(row[4] == null ? "" : row[4].toString());
            txtNgayKT.setText(row[5] == null ? "" : row[5].toString());
            txtMoTa.setText(row[6] == null ? "" : row[6].toString());
            cboTrangThai.setSelectedItem(row[7].toString());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải tin tuyển dụng: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieuDe = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        txtMaTD = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtTenViTri = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        cboPhongBan = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        txtSoLuong = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtNgayBD = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        txtNgayKT = new javax.swing.JTextField();
        jLabel7 = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        jLabel8 = new javax.swing.JLabel();
        txtMoTa = new javax.swing.JTextField();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Tin tuyển dụng");
        setModal(true);
        setResizable(false);

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDe.setText("THÊM TIN TUYỂN DỤNG");

        jLabel1.setText("Mã tuyển dụng:");
        jLabel2.setText("Tên vị trí:");
        jLabel3.setText("Phòng ban:");
        jLabel4.setText("Số lượng:");
        txtSoLuong.setText("1");
        jLabel5.setText("Ngày bắt đầu:");
        txtNgayBD.setToolTipText("yyyy-MM-dd");
        jLabel6.setText("Ngày kết thúc:");
        txtNgayKT.setToolTipText("yyyy-MM-dd");
        jLabel7.setText("Trạng thái:");
        cboTrangThai.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Đang tuyển", "Đã đóng" }));
        jLabel8.setText("Mô tả:");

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
                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(txtMaTD, javax.swing.GroupLayout.DEFAULT_SIZE, 270, Short.MAX_VALUE)
                            .addComponent(txtTenViTri)
                            .addComponent(cboPhongBan, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtSoLuong)
                            .addComponent(txtNgayBD)
                            .addComponent(txtNgayKT)
                            .addComponent(cboTrangThai, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtMoTa))))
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
                    .addComponent(txtMaTD, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtTenViTri, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(cboPhongBan, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtSoLuong, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(txtNgayBD, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtNgayKT, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel7)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel8)
                    .addComponent(txtMoTa, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        String maTD = txtMaTD.getText().trim();
        String tenViTri = txtTenViTri.getText().trim();
        if (maTD.isEmpty() || tenViTri.isEmpty() || cboPhongBan.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập Mã tuyển dụng, Tên vị trí và chọn Phòng ban!");
            return;
        }
        int soLuong;
        try {
            soLuong = Integer.parseInt(txtSoLuong.getText().trim());
            if (soLuong <= 0) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Số lượng phải là số nguyên dương!");
            return;
        }

        Date ngayBD, ngayKT;
        try {
            ngayBD = Date.valueOf(txtNgayBD.getText().trim());
            ngayKT = Date.valueOf(txtNgayKT.getText().trim());
            if (ngayKT.before(ngayBD)) {
                JOptionPane.showMessageDialog(this, "Ngày kết thúc phải lớn hơn hoặc bằng Ngày bắt đầu!");
                return;
            }
        } catch (IllegalArgumentException e) {
            JOptionPane.showMessageDialog(this, "Ngày phải theo định dạng yyyy-MM-dd (ví dụ: 2026-12-31)!");
            return;
        }

        String maPhong = dsPhongBan.get(cboPhongBan.getSelectedIndex())[0];
        String trangThai = cboTrangThai.getSelectedItem().toString();
        String moTa = txtMoTa.getText().trim();

        try {
            boolean ok = cheDoSua
                    ? dao.suaTin(maTD, tenViTri, maPhong, soLuong, ngayBD, ngayKT, moTa, trangThai)
                    : dao.themTin(maTD, tenViTri, maPhong, soLuong, ngayBD, ngayKT, moTa, trangThai);
            if (ok) {
                JOptionPane.showMessageDialog(this, cheDoSua ? "Cập nhật thành công!" : "Thêm tin thành công!");
                if (onSuccess != null) {
                    onSuccess.run();
                }
                dispose();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu dữ liệu: " + e.getMessage());
        }
    }

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboPhongBan;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JTextField txtMaTD;
    private javax.swing.JTextField txtMoTa;
    private javax.swing.JTextField txtNgayBD;
    private javax.swing.JTextField txtNgayKT;
    private javax.swing.JTextField txtSoLuong;
    private javax.swing.JTextField txtTenViTri;
    // End of variables declaration//GEN-END:variables
}
