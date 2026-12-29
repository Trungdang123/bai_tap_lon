/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import java.awt.Color;
import javax.swing.JLabel;
import util.UIHelper;
import dao.LuongDAO;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 *
 * @author HOANG VAN TIEN DUNG
 */
public class frm_luong extends javax.swing.JPanel {

    /**
     * Creates new form frm_luong
     */
    public frm_luong() {
        initComponents();
        txtTongluong.setEditable(false);
        txtBangluong.setEditable(false); 
        // Các mức phụ cấp: sửa theo quy định của bạn
        cboPhucap.setModel(new javax.swing.DefaultComboBoxModel<>(
                new String[]{"0", "500000", "1500000", "3000000", "5000000"}));
        ((DefaultTableModel) tblTongluong.getModel()).setColumnIdentifiers(new String[]{
            "Mã bảng lương", "Mã nhân viên", "Họ tên", "Tháng", "Năm", "Lương cơ bản",
            "Số ngày công", "Phụ cấp", "Thưởng", "Khấu trừ", "Tổng lương"});
        btnTinhluong.addActionListener(e -> tinhLuong());
        btnThem.addActionListener(e -> luu(true));
        btnSua.addActionListener(e -> luu(false));
        btnXoa.addActionListener(e -> xoa());
        btnTim.addActionListener(e -> tim());
        btnLammoi.addActionListener(e -> lamMoi());
        tblTongluong.getSelectionModel().addListSelectionListener(e -> chonDong());
        loadTable(null);
        cauHinhGiaoDien();
    }
     private JTextField[] cacO() {
        return new JTextField[]{txtBangluong, txtManv, txtHoten, txtThang, txtNam,
            txtLuongcoban, txtSongaycong, txtThuong, txtKhautru, txtTongluong};
        
    }

    private void cauHinhGiaoDien() {
        setBackground(Color.WHITE);
        jLabel12.setForeground(UIHelper.MAU_CHU);
        for (JLabel lbl : new JLabel[]{
            jLabel1, jLabel2, jLabel3, jLabel4, jLabel5,
            jLabel6, jLabel7, jLabel8, jLabel9, jLabel10, jLabel11
        }) {
            lbl.setFont(UIHelper.FONT_DAM);
            lbl.setForeground(UIHelper.MAU_CHU);
        }
        UIHelper.boTronText(8, txtBangluong, txtManv, txtHoten, txtThang, txtNam,
                txtSongaycong, txtLuongcoban, txtPhucap, txtThuong, txtKhautru, txtTongluong);
        UIHelper.nutChinh(btnTinhluong);
        UIHelper.nutChinh(btnThem);
        UIHelper.nutVien(btnSua, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnTim, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnXoa, UIHelper.MAU_NGUY_HIEM);
        UIHelper.nutVien(btnLammoi, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnTinhluong, btnThem, btnSua, btnTim, btnXoa, btnLammoi);
        UIHelper.dinhDangBang(jScrollPane1, tblTongluong);
    }

    public void loadTable(String maNV) {
        DefaultTableModel model = (DefaultTableModel) tblTongluong.getModel();
        model.setRowCount(0);
        try {
            new LuongDAO().laydanhsach(model, maNV);
        } catch (SQLException e) {
            bao("Lỗi hiển thị: " + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblTongluong.getSelectedRow();
        if (r < 0) return;
        txtBangluong.setText(giaTri(r, 0));
        txtManv.setText(giaTri(r, 1));
        txtHoten.setText(giaTri(r, 2));
        txtThang.setText(giaTri(r, 3));
        txtNam.setText(giaTri(r, 4));
        txtLuongcoban.setText(giaTri(r, 5));
        txtSongaycong.setText(giaTri(r, 6));
        String phuCap = giaTri(r, 7);
        cboPhucap.setSelectedItem(phuCap);
        if (!phuCap.equals(cboPhucap.getSelectedItem())) { // mức chưa có trong danh sách
            cboPhucap.addItem(phuCap);
            cboPhucap.setSelectedItem(phuCap);
        }
        txtThuong.setText(giaTri(r, 8));
        txtKhautru.setText(giaTri(r, 9));
        txtTongluong.setText(giaTri(r, 10));
    }

    private String giaTri(int dong, int cot) {
        Object v = tblTongluong.getModel().getValueAt(
                tblTongluong.convertRowIndexToModel(dong), cot);
        return v == null ? "" : v.toString();
    }

    private String phuCap() {
        Object v = cboPhucap.getSelectedItem();
        return v == null ? "0" : v.toString();
    }

    // Ô tiền: bỏ dấu chấm, phẩy, khoảng trắng; để trống = 0
    private String tien(JTextField t) {
        String s = t.getText().replaceAll("[.,\\s]", "");
        if (s.isEmpty()) return "0";
        if (new BigDecimal(s).signum() < 0) throw new NumberFormatException();
        return s;
    }

    private String ngayCong() {
        String s = txtSongaycong.getText().trim();
        int n = Integer.parseInt(s);
        if (n < 0 || n > 31) throw new NumberFormatException();
        return s;
    }

    // Tổng = lương cơ bản + phụ cấp + thưởng - khấu trừ (giống dữ liệu đang có)
    private boolean tinhLuong() {
        try {
            if (txtLuongcoban.getText().trim().isEmpty()) throw new NumberFormatException();
            BigDecimal tong = new BigDecimal(tien(txtLuongcoban))
                    .add(new BigDecimal(phuCap()))
                    .add(new BigDecimal(tien(txtThuong)))
                    .subtract(new BigDecimal(tien(txtKhautru)));
            txtTongluong.setText(tong.toPlainString());
            return true;
        } catch (NumberFormatException e) {
            bao("Lương cơ bản hoặc số tiền không hợp lệ.");
            return false;
        }
    }

    private void luu(boolean laThem) {
        String id = txtBangluong.getText().trim();
        if (!laThem && id.isEmpty()) {
            bao("Hãy chọn dòng cần sửa.");
            return;
        }
        if (txtManv.getText().trim().isEmpty()) {
            bao("Hãy nhập mã nhân viên.");
            return;
        }
        try {
            int thang = Integer.parseInt(txtThang.getText().trim());
            Integer.parseInt(txtNam.getText().trim());
            ngayCong();
            if (thang < 1 || thang > 12) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            bao("Tháng, năm hoặc số ngày công không hợp lệ.");
            return;
        }
        if (!tinhLuong()) return;

        String[] d = {
            txtManv.getText().trim(), txtThang.getText().trim(), txtNam.getText().trim(),
            tien(txtLuongcoban), ngayCong(), phuCap(),
            tien(txtThuong), tien(txtKhautru), txtTongluong.getText()};

        try {
            int kq = laThem ? new LuongDAO().them(d, txtHoten.getText().trim())
                : new LuongDAO().sua(id, d);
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
        String ma = txtBangluong.getText().trim();
        if (ma.isEmpty()) {
            bao("Hãy chọn dòng cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xóa bảng lương " + ma + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            bao(new LuongDAO().xoa(ma) > 0 ? "Xóa thành công!" : "Không tìm thấy mã này.");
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
        if (tblTongluong.getRowCount() == 0) bao("Không có bảng lương của nhân viên này.");
    }

    private void lamMoi() {
        tblTongluong.clearSelection();
        for (JTextField t : cacO()) t.setText("");
        cboPhucap.setSelectedIndex(0);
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

        jLabel1 = new javax.swing.JLabel();
        txtManv = new javax.swing.JTextField();
        jLabel2 = new javax.swing.JLabel();
        txtBangluong = new javax.swing.JTextField();
        txtHoten = new javax.swing.JTextField();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtThang = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        txtNam = new javax.swing.JTextField();
        txtSongaycong = new javax.swing.JTextField();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        txtPhucap = new javax.swing.JTextField();
        txtLuongcoban = new javax.swing.JTextField();
        jLabel8 = new javax.swing.JLabel();
        jLabel9 = new javax.swing.JLabel();
        txtKhautru = new javax.swing.JTextField();
        txtThuong = new javax.swing.JTextField();
        jLabel10 = new javax.swing.JLabel();
        jLabel11 = new javax.swing.JLabel();
        txtTongluong = new javax.swing.JTextField();
        btnTinhluong = new javax.swing.JButton();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnLammoi = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblTongluong = new javax.swing.JTable();
        jLabel12 = new javax.swing.JLabel();
        cboPhucap = new javax.swing.JComboBox<>();

        setBackground(new java.awt.Color(255, 255, 255));
        setMaximumSize(new java.awt.Dimension(1100, 740));
        setMinimumSize(new java.awt.Dimension(0, 0));
        setPreferredSize(new java.awt.Dimension(1100, 740));

        jLabel1.setText("Mã nhân viên");
        add(jLabel1);

        txtManv.setPreferredSize(new java.awt.Dimension(130, 34));
        txtManv.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtManv);

        jLabel2.setText("Mã bảng Lương");
        add(jLabel2);

        txtBangluong.setPreferredSize(new java.awt.Dimension(130, 34));
        txtBangluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtBangluong);

        txtHoten.setPreferredSize(new java.awt.Dimension(130, 34));
        txtHoten.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHoten.addActionListener(this::txtHotenActionPerformed);
        add(txtHoten);

        jLabel3.setText("Tháng");
        add(jLabel3);

        jLabel4.setText("Họ tên");
        add(jLabel4);

        txtThang.setPreferredSize(new java.awt.Dimension(130, 34));
        txtThang.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtThang);

        jLabel5.setText("Lương cơ bản ");
        add(jLabel5);

        txtNam.setPreferredSize(new java.awt.Dimension(130, 34));
        txtNam.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtNam);

        txtSongaycong.setPreferredSize(new java.awt.Dimension(130, 34));
        txtSongaycong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtSongaycong);

        jLabel6.setText("Năm");
        add(jLabel6);

        jLabel7.setText("Phụ cấp");
        add(jLabel7);

        txtPhucap.setPreferredSize(new java.awt.Dimension(130, 34));
        txtPhucap.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtPhucap);

        txtLuongcoban.setPreferredSize(new java.awt.Dimension(130, 34));
        txtLuongcoban.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtLuongcoban);

        jLabel8.setText("Số ngày công");
        add(jLabel8);

        jLabel9.setText("Khấu trừ ");
        add(jLabel9);

        txtKhautru.setPreferredSize(new java.awt.Dimension(130, 34));
        txtKhautru.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtKhautru);

        txtThuong.setPreferredSize(new java.awt.Dimension(130, 34));
        txtThuong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtThuong);

        jLabel10.setText("Tổng lương");
        add(jLabel10);

        jLabel11.setText("Thưởng ");
        add(jLabel11);

        txtTongluong.setPreferredSize(new java.awt.Dimension(130, 34));
        txtTongluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(txtTongluong);

        btnTinhluong.setText("Tính lương");
        btnTinhluong.setPreferredSize(new java.awt.Dimension(105, 36));
        btnTinhluong.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTinhluong.addActionListener(this::btnTinhluongActionPerformed);
        add(btnTinhluong);

        btnThem.setText("Thêm");
        btnThem.setPreferredSize(new java.awt.Dimension(105, 36));
        btnThem.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(btnThem);

        btnSua.setText("Sửa");
        btnSua.setPreferredSize(new java.awt.Dimension(105, 36));
        btnSua.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(btnSua);

        btnXoa.setText("Xóa");
        btnXoa.setPreferredSize(new java.awt.Dimension(105, 36));
        btnXoa.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(btnXoa);

        btnLammoi.setText("Làm mới");
        btnLammoi.setPreferredSize(new java.awt.Dimension(105, 36));
        btnLammoi.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        add(btnLammoi);

        btnTim.setText("Tìm theo mã nhân viên");
        btnTim.setPreferredSize(new java.awt.Dimension(180, 36));
        btnTim.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        btnTim.addActionListener(this::btnTimActionPerformed);
        add(btnTim);

        tblTongluong.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã bảng lương", "Mã nhân viên", "Họ tên", "Tháng", "Năm", "Lương cơ bản", "Số ngày công", "Phụ cấp", "Thưởng", "Khấu trừ ", "Tổng lương"
            }
        ));
        jScrollPane1.setViewportView(tblTongluong);

        add(jScrollPane1);

        jLabel12.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel12.setText("Lương");
        jLabel12.setMaximumSize(new java.awt.Dimension(116, 32));
        jLabel12.setMinimumSize(new java.awt.Dimension(116, 32));
        jLabel12.setPreferredSize(new java.awt.Dimension(116, 32));
        jLabel12.setForeground(new java.awt.Color(15, 23, 42));
        add(jLabel12);

        cboPhucap.setModel(new javax.swing.DefaultComboBoxModel<>(new String[] { "Item 1", "Item 2", "Item 3", "Item 4" }));
        cboPhucap.addActionListener(this::cboPhucapActionPerformed);
        add(cboPhucap);
    }// </editor-fold>//GEN-END:initComponents

    private void btnTinhluongActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTinhluongActionPerformed

    }//GEN-LAST:event_btnTinhluongActionPerformed

    private void btnTimActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnTimActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_btnTimActionPerformed

    private void txtHotenActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_txtHotenActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_txtHotenActionPerformed

    private void cboPhucapActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_cboPhucapActionPerformed
        // TODO add your handling code here:
    }//GEN-LAST:event_cboPhucapActionPerformed


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnTinhluong;
    private javax.swing.JButton btnXoa;
    private javax.swing.JComboBox<String> cboPhucap;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel10;
    private javax.swing.JLabel jLabel11;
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
    private javax.swing.JTable tblTongluong;
    private javax.swing.JTextField txtBangluong;
    private javax.swing.JTextField txtHoten;
    private javax.swing.JTextField txtKhautru;
    private javax.swing.JTextField txtLuongcoban;
    private javax.swing.JTextField txtManv;
    private javax.swing.JTextField txtNam;
    private javax.swing.JTextField txtPhucap;
    private javax.swing.JTextField txtSongaycong;
    private javax.swing.JTextField txtThang;
    private javax.swing.JTextField txtThuong;
    private javax.swing.JTextField txtTongluong;
    // End of variables declaration//GEN-END:variables
}
