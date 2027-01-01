/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import dao.TaiKhoanDAO;
import java.awt.*;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import util.Session;
import util.UIHelper;

/**
 *
 * @author admin
 */
public class TaiKhoanPanel extends javax.swing.JPanel {

    private final TaiKhoanDAO dao = new TaiKhoanDAO();
    private final List<String> dsTenNV = new ArrayList<>();

    /**
     * Creates new form TaiKhoanPanel
     */
    public TaiKhoanPanel() {
        initComponents();
        cauHinhGiaoDien();
        cboQuyen.setModel(new DefaultComboBoxModel<>(new String[]{"Nhân viên", "Quản trị viên"}));
        cboTrangThai.setModel(new DefaultComboBoxModel<>(new String[]{"Hoạt động", "Khóa"}));
        taiDuLieu();
    }

    private void cauHinhGiaoDien() {
        UIHelper.boTronText(8, txtTen);
        UIHelper.placeholder(txtTen, "Nhập tên đăng nhập");
        txtMatKhau.putClientProperty("FlatLaf.style", "showRevealButton: true; arc: 8");
        UIHelper.placeholder(txtMatKhau, "Để trống nếu không đổi");
        UIHelper.boTronO(8, cboMaNV, cboQuyen, cboTrangThai);

        UIHelper.nutChinh(btnThem);
        UIHelper.nutVien(btnSua, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnXoa, UIHelper.MAU_NGUY_HIEM);
        UIHelper.nutVien(btnLamMoi, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnThem, btnSua, btnXoa, btnLamMoi);

        lblTongSo.setForeground(UIHelper.MAU_CHU);
        UIHelper.dinhDangBang(jScrollPane1, tblTaiKhoan);
    }

    private void toMauCotTrangThai() {
        tblTaiKhoan.getColumnModel().getColumn(3).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel c = (JLabel) super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                c.setHorizontalAlignment(SwingConstants.CENTER);
                c.setFont(UIHelper.FONT_DAM);
                if (!isSelected) {
                    if ("Hoạt động".equals(value)) {
                        c.setForeground(UIHelper.MAU_THANH_CONG);
                        c.setBackground(UIHelper.MAU_NEN_THANH_CONG);
                    } else {
                        c.setForeground(UIHelper.MAU_NGUY_HIEM);
                        c.setBackground(UIHelper.MAU_NEN_NGUY_HIEM);
                    }
                }
                return c;
            }
        });
    }

    private void taiDuLieu() {
        try {
            DefaultTableModel m = new DefaultTableModel(
                    new String[]{"Tên đăng nhập", "Quyền", "Mã NV", "Trạng thái"}, 0) {
                @Override
                public boolean isCellEditable(int r, int c) {
                    return false;
                }
            };
            for (Object[] dong : dao.layDanhSach()) {
                m.addRow(dong);
            }
            tblTaiKhoan.setModel(m);
            toMauCotTrangThai();
            lblTongSo.setText("Danh sách tài khoản (" + m.getRowCount() + " tài khoản)");

            dsTenNV.clear();
            for (String[] nv : dao.layDanhSachNhanVien()) {
                dsTenNV.add(dinhDangNhanVien(nv));
            }

            cboMaNV.removeAllItems();
            cboMaNV.addItem("");   
            for (String[] nv : dao.layDanhSachNhanVienChuaCoTK()) {
                cboMaNV.addItem(dinhDangNhanVien(nv));
            }
            cboMaNV.setEnabled(true);
            txtTen.setText("");
            txtTen.setEditable(true);
            txtMatKhau.setText("");
        } catch (SQLException e) {
            baoLoi(e.getMessage());
        }
    }

    private String dinhDangNhanVien(String[] nv) {
        String ma = nv[0];
        String ten = nv[1];
        return (ten == null || ten.trim().isEmpty()) ? ma : ma + " - " + ten;
    }

    private String timTenNV(String ma) {
        for (String item : dsTenNV) {
            if (item.equals(ma) || item.startsWith(ma + " - ")) {
                return item;
            }
        }
        return ma;
    }

    private void baoLoi(String s) {
        JOptionPane.showMessageDialog(this, s);
    }

    private String maNV() {
        String s = (String) cboMaNV.getSelectedItem();
        if (s == null || s.trim().isEmpty()) {
            return null;
        }
        int idx = s.indexOf(" - ");
        return idx >= 0 ? s.substring(0, idx).trim() : s.trim();
    }

    private boolean thieuMaNV() {
        if ("Nhân viên".equals(cboQuyen.getSelectedItem()) && maNV() == null) {
            baoLoi("Tài khoản nhân viên phải chọn mã NV");
            return true;
        }
        return false;
    }

    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        pnlFormCard = new javax.swing.JPanel();
        jLabel1 = new javax.swing.JLabel();
        txtTen = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtMatKhau = new javax.swing.JPasswordField();
        jLabel3 = new javax.swing.JLabel();
        cboMaNV = new javax.swing.JComboBox<>();
        jLabel4 = new javax.swing.JLabel();
        cboTrangThai = new javax.swing.JComboBox<>();
        jLabel5 = new javax.swing.JLabel();
        cboQuyen = new javax.swing.JComboBox<>();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLamMoi = new javax.swing.JButton();
        pnlBangCard = new javax.swing.JPanel();
        lblTongSo = new javax.swing.JLabel();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTaiKhoan = new javax.swing.JTable();

        setBackground(new java.awt.Color(241, 245, 249));
        setMinimumSize(new java.awt.Dimension(960, 500));
        setPreferredSize(new java.awt.Dimension(1052, 540));

        pnlFormCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlFormCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        jLabel1.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel1.setText("Tên Tài Khoản");

        txtTen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel2.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel2.setText("Mật Khẩu");

        txtMatKhau.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMatKhau.addActionListener(this::txtMatKhauActionPerformed);

        jLabel3.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel3.setText("Mã Nhân Viên");

        cboMaNV.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel4.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel4.setText("Trạng Thái");

        cboTrangThai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        jLabel5.setFont(new java.awt.Font("Segoe UI", 1, 13)); // NOI18N
        jLabel5.setText("Quyền");

        cboQuyen.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N

        btnThem.setText("+ Thêm");
        btnThem.addActionListener(this::btnThemActionPerformed);

        btnSua.setText("Sửa");
        btnSua.addActionListener(this::btnSuaActionPerformed);

        btnXoa.setText("Xóa");
        btnXoa.addActionListener(this::btnXoaActionPerformed);

        btnLamMoi.setText("Làm Mới");
        btnLamMoi.addActionListener(this::btnLamMoiActionPerformed);

        javax.swing.GroupLayout pnlFormCardLayout = new javax.swing.GroupLayout(pnlFormCard);
        pnlFormCard.setLayout(pnlFormCardLayout);
        pnlFormCardLayout.setHorizontalGroup(
            pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormCardLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(pnlFormCardLayout.createSequentialGroup()
                        .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addGap(10, 10, 10)
                        .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 110, javax.swing.GroupLayout.PREFERRED_SIZE)
                        .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                    .addGroup(pnlFormCardLayout.createSequentialGroup()
                        .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel1)
                            .addComponent(txtTen, javax.swing.GroupLayout.DEFAULT_SIZE, 315, Short.MAX_VALUE)
                            .addComponent(jLabel2)
                            .addComponent(txtMatKhau))
                        .addGap(20, 20, 20)
                        .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel3)
                            .addComponent(cboMaNV, 0, 315, Short.MAX_VALUE)
                            .addComponent(jLabel4)
                            .addComponent(cboTrangThai, 0, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                        .addGap(20, 20, 20)
                        .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jLabel5)
                            .addComponent(cboQuyen, 0, 315, Short.MAX_VALUE))
                        .addGap(22, 22, 22))))
        );
        pnlFormCardLayout.setVerticalGroup(
            pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlFormCardLayout.createSequentialGroup()
                .addGap(18, 18, 18)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1)
                    .addComponent(jLabel3)
                    .addComponent(jLabel5))
                .addGap(6, 6, 6)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtTen, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboMaNV, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboQuyen, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(12, 12, 12)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel2)
                    .addComponent(jLabel4))
                .addGap(6, 6, 6)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMatKhau, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(cboTrangThai, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(16, 16, 16)
                .addGroup(pnlFormCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLamMoi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18))
        );

        pnlBangCard.setBackground(new java.awt.Color(255, 255, 255));
        pnlBangCard.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        lblTongSo.setFont(new java.awt.Font("Segoe UI", 1, 14)); // NOI18N
        lblTongSo.setText("Danh sách tài khoản (0 tài khoản)");

        jScrollPane1.setBorder(javax.swing.BorderFactory.createLineBorder(new java.awt.Color(226, 232, 240)));

        tblTaiKhoan.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        tblTaiKhoan.setForeground(new java.awt.Color(15, 23, 42));
        tblTaiKhoan.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {

            },
            new String [] {
                "Tên đăng nhập", "Quyền", "Mã NV", "Trạng thái"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        tblTaiKhoan.setGridColor(new java.awt.Color(226, 232, 240));
        tblTaiKhoan.setRowHeight(32);
        tblTaiKhoan.setSelectionBackground(new java.awt.Color(219, 234, 254));
        tblTaiKhoan.setSelectionForeground(new java.awt.Color(15, 23, 42));
        tblTaiKhoan.setShowVerticalLines(false);
        tblTaiKhoan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tblTaiKhoanMouseClicked(evt);
            }
        });
        jScrollPane1.setViewportView(tblTaiKhoan);

        javax.swing.GroupLayout pnlBangCardLayout = new javax.swing.GroupLayout(pnlBangCard);
        pnlBangCard.setLayout(pnlBangCardLayout);
        pnlBangCardLayout.setHorizontalGroup(
            pnlBangCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBangCardLayout.createSequentialGroup()
                .addGap(22, 22, 22)
                .addGroup(pnlBangCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addComponent(jScrollPane1)
                    .addGroup(pnlBangCardLayout.createSequentialGroup()
                        .addComponent(lblTongSo)
                        .addGap(0, 0, Short.MAX_VALUE)))
                .addGap(22, 22, 22))
        );
        pnlBangCardLayout.setVerticalGroup(
            pnlBangCardLayout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(pnlBangCardLayout.createSequentialGroup()
                .addGap(16, 16, 16)
                .addComponent(lblTongSo)
                .addGap(12, 12, 12)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.DEFAULT_SIZE, 240, Short.MAX_VALUE)
                .addGap(18, 18, 18))
        );

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(this);
        this.setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addComponent(pnlFormCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
            .addComponent(pnlBangCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addComponent(pnlFormCard, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(16, 16, 16)
                .addComponent(pnlBangCard, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents

    private void txtMatKhauActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtMatKhauActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtMatKhauActionPerformed

    private void btnThemActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnThemActionPerformed
        String ten = txtTen.getText().trim(), mk = new String(txtMatKhau.getPassword());
        if (!txtTen.isEditable()) { baoLoi("Bấm Làm mới trước khi thêm"); return; }
        if (ten.isEmpty() || mk.length() < 6) { baoLoi("Nhập tên, mật khẩu từ 6 ký tự"); return; }
        if (thieuMaNV()) return;
        try {
            dao.them(ten, mk, (String) cboQuyen.getSelectedItem(), maNV(),
                     (String) cboTrangThai.getSelectedItem());
            taiDuLieu();
            JOptionPane.showMessageDialog(this, "Thêm tài khoản thành công");
        } catch (SQLException e) {
            baoLoi("Không thêm được (có thể trùng tên): " + e.getMessage());
        }
    }//GEN-LAST:event_btnThemActionPerformed

    private void btnSuaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnSuaActionPerformed
        String ten = txtTen.getText(), mk = new String(txtMatKhau.getPassword());
        if (txtTen.isEditable()) { baoLoi("Chọn tài khoản trong bảng"); return; }
        if (ten.equalsIgnoreCase(Session.tenDangNhap)) { baoLoi("Không tự sửa quyền/khóa chính mình"); return; }
        if (!mk.isEmpty() && mk.length() < 6) { baoLoi("Mật khẩu từ 6 ký tự"); return; }
        if (thieuMaNV()) return;
        try {
            dao.sua(ten, (String) cboQuyen.getSelectedItem(), maNV(),
                    (String) cboTrangThai.getSelectedItem());
            if (!mk.isEmpty()) dao.doiMatKhau(ten, mk);
            taiDuLieu();
            JOptionPane.showMessageDialog(this, "Cập nhật tài khoản thành công");
        } catch (SQLException e) {
            baoLoi(e.getMessage());
        }
    }//GEN-LAST:event_btnSuaActionPerformed

    private void btnXoaActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnXoaActionPerformed
        String ten = txtTen.getText();
        if (txtTen.isEditable()) { baoLoi("Chọn tài khoản trong bảng"); return; }
        if (ten.equalsIgnoreCase(Session.tenDangNhap)) { baoLoi("Không thể tự xóa"); return; }
        if (JOptionPane.showConfirmDialog(this, "Xóa " + ten + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            dao.xoa(ten);
            taiDuLieu();
            JOptionPane.showMessageDialog(this, "Xóa tài khoản thành công");
        } catch (SQLException e) {
            baoLoi(e.getMessage());
        }
    }//GEN-LAST:event_btnXoaActionPerformed

    private void btnLamMoiActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnLamMoiActionPerformed
        taiDuLieu();
    }//GEN-LAST:event_btnLamMoiActionPerformed

    private void tblTaiKhoanMouseClicked(java.awt.event.MouseEvent evt) {//GEN-FIRST:event_tblTaiKhoanMouseClicked
        int r = tblTaiKhoan.getSelectedRow();
        if (r < 0) {
            return;
        }
        txtTen.setText((String) tblTaiKhoan.getValueAt(r, 0));
        txtTen.setEditable(false);
        txtMatKhau.setText("");
        cboQuyen.setSelectedItem(tblTaiKhoan.getValueAt(r, 1));
        Object ma = tblTaiKhoan.getValueAt(r, 2);
        String maStr = ma == null ? "" : ma.toString();
        cboMaNV.removeAllItems();
        if (maStr.isEmpty()) {
            cboMaNV.addItem("");
        } else {
            cboMaNV.addItem(timTenNV(maStr));
        }
        cboMaNV.setSelectedIndex(0);
        cboMaNV.setEnabled(false);
        cboTrangThai.setSelectedItem(tblTaiKhoan.getValueAt(r, 3));
    }//GEN-LAST:event_tblTaiKhoanMouseClicked


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLamMoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboMaNV;
    private javax.swing.JComboBox<String> cboQuyen;
    private javax.swing.JComboBox<String> cboTrangThai;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JLabel lblTongSo;
    private javax.swing.JPanel pnlBangCard;
    private javax.swing.JPanel pnlFormCard;
    private javax.swing.JTable tblTaiKhoan;
    private javax.swing.JPasswordField txtMatKhau;
    private javax.swing.JTextField txtTen;
    // End of variables declaration//GEN-END:variables
}
