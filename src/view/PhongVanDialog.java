package view;

import dao.TuyenDungDAO;
import java.awt.Frame;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;
import javax.swing.JOptionPane;
import util.UIHelper;

/**
 * Dialog Lên lịch & Cập nhật kết quả phỏng vấn (có .form kéo-thả NetBeans).
 */
public class PhongVanDialog extends javax.swing.JDialog {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    private final TuyenDungDAO dao = new TuyenDungDAO();
    private final Integer idSua;
    private final Runnable onSuccess;
    private List<String[]> dsUngVien;

    public PhongVanDialog(Frame parent, Integer idSua, Runnable onSuccess) {
        super(parent, true);
        this.idSua = idSua;
        this.onSuccess = onSuccess;
        initComponents();
        cauHinhGiaoDien();
        napUngVien();

        if (idSua != null) {
            lblTieuDe.setText("CẬP NHẬT LỊCH & KẾT QUẢ PV");
            napDuLieuSua(idSua);
        } else {
            txtNgayPV.setText(LocalDateTime.now().plusDays(1).withHour(9).withMinute(0).format(FMT));
        }
    }

    private void cauHinhGiaoDien() {
        UIHelper.boTronText(8, txtNgayPV, txtDiaDiem, txtNguoiPV, txtNhanXet);
        UIHelper.boTronO(8, cboUngVien, cboKetQua);
        UIHelper.nutChinh(btnLuu);
        UIHelper.nutVien(btnHuy, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnLuu, btnHuy);
    }

    private void napUngVien() {
        cboUngVien.removeAllItems();
        try {
            dsUngVien = dao.layDsUngVienCombo();
            for (String[] uv : dsUngVien) {
                cboUngVien.addItem(uv[0] + " - " + uv[1]);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải danh sách ứng viên: " + e.getMessage());
        }
    }

    private void napDuLieuSua(int id) {
        try {
            Object[] row = dao.layPhongVanTheoId(id);
            if (row == null) {
                return;
            }
            String maUV = row[1].toString();
            for (int i = 0; i < dsUngVien.size(); i++) {
                if (dsUngVien.get(i)[0].equals(maUV)) {
                    cboUngVien.setSelectedIndex(i);
                    break;
                }
            }
            Timestamp ts = (Timestamp) row[2];
            txtNgayPV.setText(ts == null ? "" : ts.toLocalDateTime().format(FMT));
            txtDiaDiem.setText(row[3] == null ? "" : row[3].toString());
            txtNguoiPV.setText(row[4] == null ? "" : row[4].toString());
            cboKetQua.setSelectedItem(row[5].toString());
            txtNhanXet.setText(row[6] == null ? "" : row[6].toString());
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi tải thông tin phỏng vấn: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        lblTieuDe = new javax.swing.JLabel();
        jLabel1 = new javax.swing.JLabel();
        cboUngVien = new javax.swing.JComboBox<>();
        jLabel2 = new javax.swing.JLabel();
        txtNgayPV = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtDiaDiem = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        txtNguoiPV = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        cboKetQua = new javax.swing.JComboBox<>();
        jLabel6 = new javax.swing.JLabel();
        txtNhanXet = new javax.swing.JTextField();
        btnLuu = new javax.swing.JButton();
        btnHuy = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.DISPOSE_ON_CLOSE);
        setTitle("Lịch & Kết quả phỏng vấn");
        setModal(true);
        setResizable(false);

        lblTieuDe.setFont(new java.awt.Font("Segoe UI", 1, 18)); // NOI18N
        lblTieuDe.setText("LÊN LỊCH PHỎNG VẤN");

        jLabel1.setText("Ứng viên:");
        jLabel2.setText("Ngày giờ PV:");
        txtNgayPV.setToolTipText("yyyy-MM-dd HH:mm");
        jLabel3.setText("Địa điểm:");
        jLabel4.setText("Người phỏng vấn:");
        jLabel5.setText("Kết quả:");
        cboKetQua.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Chưa phỏng vấn", "Đạt", "Không đạt" }));
        jLabel6.setText("Nhận xét:");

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
                            .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 115, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(cboUngVien, 0, 275, Short.MAX_VALUE)
                            .addComponent(txtNgayPV)
                            .addComponent(txtDiaDiem)
                            .addComponent(txtNguoiPV)
                            .addComponent(cboKetQua, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                            .addComponent(txtNhanXet))))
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
                    .addComponent(cboUngVien, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(txtNgayPV, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel3)
                    .addComponent(txtDiaDiem, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel4)
                    .addComponent(txtNguoiPV, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5)
                    .addComponent(cboKetQua, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6)
                    .addComponent(txtNhanXet, javax.swing.GroupLayout.PREFERRED_SIZE, 30, javax.swing.GroupLayout.PREFERRED_SIZE))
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
        if (cboUngVien.getSelectedIndex() < 0) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Ứng viên!");
            return;
        }
        Timestamp ngayPV;
        try {
            ngayPV = Timestamp.valueOf(LocalDateTime.parse(txtNgayPV.getText().trim(), FMT));
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Ngày giờ PV phải theo định dạng yyyy-MM-dd HH:mm (ví dụ: 2026-12-25 09:00)!");
            return;
        }

        String maUV = dsUngVien.get(cboUngVien.getSelectedIndex())[0];
        String diaDiem = txtDiaDiem.getText().trim();
        String nguoiPV = txtNguoiPV.getText().trim();
        String ketQua = cboKetQua.getSelectedItem().toString();
        String nhanXet = txtNhanXet.getText().trim();

        try {
            boolean ok = idSua != null
                    ? dao.suaPhongVan(idSua, maUV, ngayPV, diaDiem, nguoiPV, ketQua, nhanXet)
                    : dao.themPhongVan(maUV, ngayPV, diaDiem, nguoiPV, ketQua, nhanXet);
            if (ok) {
                JOptionPane.showMessageDialog(this, idSua != null ? "Cập nhật thành công!" : "Lên lịch thành công!");
                if (onSuccess != null) {
                    onSuccess.run();
                }
                dispose();
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Lỗi lưu lịch phỏng vấn: " + e.getMessage());
        }
    }

    private void btnHuyActionPerformed(java.awt.event.ActionEvent evt) {
        dispose();
    }

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnHuy;
    private javax.swing.JButton btnLuu;
    private javax.swing.JComboBox<String> cboKetQua;
    private javax.swing.JComboBox<String> cboUngVien;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel lblTieuDe;
    private javax.swing.JTextField txtDiaDiem;
    private javax.swing.JTextField txtNgayPV;
    private javax.swing.JTextField txtNguoiPV;
    private javax.swing.JTextField txtNhanXet;
    // End of variables declaration//GEN-END:variables
}
