/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import java.awt.Color;
import javax.swing.JLabel;
import util.UIHelper;

import dao.ChamcongDAO;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
/**
 *
 * @author HOANG VAN TIEN DUNG
 */
public class frm_chamcong extends javax.swing.JPanel {

    /**
     * Creates new form frm_chamcong
     */
    public frm_chamcong() {
        initComponents();
        cauHinhGiaoDien();
        txtMachamcong.setEditable(false); // id tự tăng
        ((DefaultTableModel) tblChamcong.getModel()).setColumnIdentifiers(new String[]{
            "Mã chấm công", "Mã nhân viên", "Họ tên", "Ngày", "Giờ vào",
            "Giờ ra", "Trạng thái", "Ghi chú"});

        btnThem.addActionListener(e -> luu(true));
        btnSua.addActionListener(e -> luu(false));
        btnXoa.addActionListener(e -> xoa());
        btnTim.addActionListener(e -> tim());
        btnLammoi.addActionListener(e -> lamMoi());
        tblChamcong.getSelectionModel().addListSelectionListener(e -> chonDong());

        loadTable(null);
    }
    private JTextField[] cacO() {
        return new JTextField[]{txtMachamcong, txtManv, txtHoten, txtNgay,
            txtGiovao, txtGiora, txtTrangthai, txtGhichu};

    }

    private void cauHinhGiaoDien() {
        setBackground(Color.WHITE);
        jLabel12.setForeground(UIHelper.MAU_CHU);
        for (JLabel lbl : new JLabel[]{jLabel2, jLabel3, jLabel4, jLabel5, jLabel6, jLabel7, jLabel8, jLabel9}) {
            lbl.setFont(UIHelper.FONT_DAM);
            lbl.setForeground(UIHelper.MAU_CHU);
        }
        UIHelper.boTronText(8, txtMachamcong, txtManv, txtHoten, txtNgay, txtGiovao, txtGiora, txtTrangthai, txtGhichu);
        UIHelper.nutChinh(btnThem);
        UIHelper.nutVien(btnSua, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnTim, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnXoa, UIHelper.MAU_NGUY_HIEM);
        UIHelper.nutVien(btnLammoi, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnThem, btnSua, btnTim, btnXoa, btnLammoi);
        UIHelper.dinhDangBang(jScrollPane1, tblChamcong);
        UIHelper.placeholder(txtMachamcong, "Tự động thêm ");
    }

    public void loadTable(String maNV) {
        DefaultTableModel model = (DefaultTableModel) tblChamcong.getModel();
        model.setRowCount(0);
        try {
            new ChamcongDAO().laydanhsach(model, maNV);
        } catch (SQLException e) {
            bao("Lỗi hiển thị: " + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblChamcong.getSelectedRow();
        if (r < 0) return;
        JTextField[] o = cacO();
        for (int i = 0; i < o.length; i++) {
            Object v = tblChamcong.getModel().getValueAt(
                    tblChamcong.convertRowIndexToModel(r), i);
            o[i].setText(v == null ? "" : v.toString());
        }
    }

    // Để trống = không có giờ (dùng cho ngày nghỉ)
    private String gio(JTextField t) {
        String s = t.getText().trim();
        if (s.isEmpty()) return null;
        return LocalTime.parse(s, DateTimeFormatter.ofPattern("H:mm[:ss]")).toString();
    }

    private void luu(boolean laThem) {
        String id = txtMachamcong.getText().trim();
        String maNV = txtManv.getText().trim();
        String trangThai = txtTrangthai.getText().trim();
        if (!laThem && id.isEmpty()) {
            bao("Hãy chọn dòng cần sửa.");
            return;
        }
        if (maNV.isEmpty() || trangThai.isEmpty()) {
            bao("Hãy nhập mã nhân viên và trạng thái.");
            return;
        }

        String ngay, vao, ra;
        try {
            ngay = LocalDate.parse(txtNgay.getText().trim()).toString();
            vao = gio(txtGiovao);
            ra = gio(txtGiora);
        } catch (DateTimeParseException e) {
            bao("Ngày nhập dạng 2026-12-26, giờ nhập dạng 08:00.");
            return;
        }

        String[] d = {maNV, ngay, vao, ra, trangThai, txtGhichu.getText().trim()};
        try {
            int kq = laThem ? new ChamcongDAO().them(d, txtHoten.getText().trim())
                            : new ChamcongDAO().sua(id, d);
            if (kq == 0) {
                bao("Không tìm thấy dòng này.");
                return;
            }
            bao(laThem ? "Thêm thành công!" : "Sửa thành công!");
            lamMoi();
        } catch (SQLException e) {
            bao("Lỗi lưu: " + e.getMessage());
        }
    }

    private void xoa() {
        String id = txtMachamcong.getText().trim();
        if (id.isEmpty()) {
            bao("Hãy chọn dòng cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xóa chấm công " + id + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            bao(new ChamcongDAO().xoa(id) > 0 ? "Xóa thành công!" : "Không tìm thấy mã này.");
            lamMoi();
        } catch (SQLException e) {
            bao("Lỗi xóa: " + e.getMessage());
        }
    }

    private void tim() {
        String maNV = txtManv.getText().trim();
        if (maNV.isEmpty()) {
            bao("Hãy nhập mã nhân viên cần tìm.");
            return;
        }
        loadTable(maNV);
        if (tblChamcong.getRowCount() == 0) bao("Nhân viên này chưa có chấm công.");
    }

    private void lamMoi() {
        tblChamcong.clearSelection();
        for (JTextField t : cacO()) t.setText("");
        loadTable(null);
    }

    private void bao(String s) {
        JOptionPane.showMessageDialog(this, s);
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        jLabel2 = new javax.swing.JLabel();
        jLabel12 = new javax.swing.JLabel();
        txtManv = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        txtMachamcong = new javax.swing.JTextField();
        jLabel4 = new javax.swing.JLabel();
        jLabel5 = new javax.swing.JLabel();
        txtHoten = new javax.swing.JTextField();
        txtNgay = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtGiovao = new javax.swing.JTextField();
        txtGiora = new javax.swing.JTextField();
        txtTrangthai = new javax.swing.JTextField();
        txtGhichu = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnLammoi = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblChamcong = new javax.swing.JTable();

        setBackground(new java.awt.Color(255, 255, 255));
        setMaximumSize(new java.awt.Dimension(1100, 740));
        setMinimumSize(new java.awt.Dimension(1100, 740));

        jLabel2.setText("Mã chấm công");

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel12.setForeground(new java.awt.Color(15, 23, 42));
        jLabel12.setText("Chấm công");
        jLabel12.setMaximumSize(new java.awt.Dimension(116, 32));
        jLabel12.setMinimumSize(new java.awt.Dimension(116, 32));
        jLabel12.setPreferredSize(new java.awt.Dimension(116, 32));

        jLabel3.setText("Mã nhân viên");

        jLabel4.setText("Họ tên");

        jLabel5.setText("Ngày");

        jLabel6.setText("Giờ vào");

        jLabel7.setText("Trạng thái");

        jLabel8.setText("Ghi chú");

        jLabel9.setText("Giờ ra");

        btnThem.setText("Thêm");
        btnThem.addActionListener(this::btnThemActionPerformed);

        btnSua.setText("Sửa");
        btnSua.addActionListener(this::btnSuaActionPerformed);

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(this::btnXoaActionPerformed);

        btnTim.setText("Tìm theo mã nhân viên");
        btnTim.addActionListener(this::btnTimActionPerformed);

        btnLammoi.setText("Làm mới");
        btnLammoi.addActionListener(this::btnLammoiActionPerformed);

        tblChamcong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã chấm công", "Mã nhân viên", "Họ tên", "Ngày", "Giờ vào", "Giờ ra", "Trạng thái", "Ghi chú"
            }
        ));
        jScrollPane1.setViewportView(tblChamcong);

        txtManv.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtManv.setPreferredSize(new java.awt.Dimension(130, 34));
        txtMachamcong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMachamcong.setPreferredSize(new java.awt.Dimension(130, 34));
        txtHoten.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHoten.setPreferredSize(new java.awt.Dimension(130, 34));
        txtNgay.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNgay.setPreferredSize(new java.awt.Dimension(130, 34));
        txtGiovao.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGiovao.setPreferredSize(new java.awt.Dimension(130, 34));
        txtGiora.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGiora.setPreferredSize(new java.awt.Dimension(130, 34));
        txtTrangthai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtTrangthai.setPreferredSize(new java.awt.Dimension(130, 34));
        txtGhichu.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtGhichu.setPreferredSize(new java.awt.Dimension(130, 34));
        btnThem.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnThem.setPreferredSize(new java.awt.Dimension(105, 36));
        btnSua.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnSua.setPreferredSize(new java.awt.Dimension(105, 36));
        btnXoa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnXoa.setPreferredSize(new java.awt.Dimension(105, 36));
        btnTim.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTim.setPreferredSize(new java.awt.Dimension(180, 36));
        btnLammoi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnLammoi.setPreferredSize(new java.awt.Dimension(105, 36));

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addGroup(layout.createSequentialGroup()
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtMachamcong, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtGiovao, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(68, 68, 68)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtManv, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtGiora, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(64, 64, 64)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtHoten, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtTrangthai, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE))
                                .addGap(58, 58, 58)
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addComponent(txtGhichu, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 102, javax.swing.GroupLayout.PREFERRED_SIZE)
                                    .addComponent(txtNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 119, javax.swing.GroupLayout.PREFERRED_SIZE)))
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnThem)
                                .addGap(18, 18, 18)
                                .addComponent(btnSua)
                                .addGap(18, 18, 18)
                                .addComponent(btnXoa)
                                .addGap(18, 18, 18)
                                .addComponent(btnTim)
                                .addGap(18, 18, 18)
                                .addComponent(btnLammoi))
                            .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, 270, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 422, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel12, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtManv, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtMachamcong, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHoten, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtNgay, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtGiovao, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGiora, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtTrangthai, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtGhichu, javax.swing.GroupLayout.PREFERRED_SIZE, 32, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTim, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 461, Short.MAX_VALUE)
                .addContainerGap())
        );
    }// </editor-fold>//GEN-END:initComponents

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTimActionPerformed

    private void btnLammoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLammoiActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnLammoiActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel jLabel12;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblChamcong;
    private javax.swing.JTextField txtGhichu;
    private javax.swing.JTextField txtGiora;
    private javax.swing.JTextField txtGiovao;
    private javax.swing.JTextField txtHoten;
    private javax.swing.JTextField txtMachamcong;
    private javax.swing.JTextField txtManv;
    private javax.swing.JTextField txtNgay;
    private javax.swing.JTextField txtTrangthai;
    // End of variables declaration//GEN-END:variables
}
