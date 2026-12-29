/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/GUIForms/JPanel.java to edit this template
 */
package view;

import java.awt.Color;
import javax.swing.JLabel;
import util.UIHelper;
import dao.KhenthuongkiluatDAO;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;
import java.sql.SQLException;

/**
 *
 * @author HOANG VAN TIEN DUNG
 */
public class frm_khenthuongkiluat extends javax.swing.JPanel {

    /**
     * Creates new form frm_khenthuongkiluat
     */
    public frm_khenthuongkiluat() {
        initComponents();
        cauHinhGiaoDien();
        txtMaqd.setEditable(false); // id tự tăng
        ((DefaultTableModel) tblKhen.getModel()).setColumnIdentifiers(new String[]{
            "Mã quyết định", "Mã nhân viên", "Họ tên", "Loại", "Ngày quyết định",
            "Lí do", "Hình thức", "Số tiền"});

        btnThem.addActionListener(e -> luu(true));
        btnSua.addActionListener(e -> luu(false));
        btnXoa.addActionListener(e -> xoa());
        btnTim.addActionListener(e -> tim());
        btnLammoi.addActionListener(e -> lamMoi());
        tblKhen.getSelectionModel().addListSelectionListener(e -> chonDong());

        loadTable(null);
    }
    private JTextField[] cacO() {
        return new JTextField[]{txtMaqd, txtManv, txtHoten, txtLoai,
            txtNgayquyetdinh, txtLido, txtHinhthuc, txtSotien};
        
    }

    private void cauHinhGiaoDien() {
        setBackground(Color.WHITE);
        jLabel9.setForeground(UIHelper.MAU_CHU);
        for (JLabel lbl : new JLabel[]{
            jLabel1, jLabel2, jLabel3, jLabel4, jLabel5, jLabel6, jLabel7, jLabel8
        }) {
            lbl.setFont(UIHelper.FONT_DAM);
            lbl.setForeground(UIHelper.MAU_CHU);
        }
        UIHelper.boTronText(8, txtMaqd, txtManv, txtHoten, txtLoai,
                txtNgayquyetdinh, txtLido, txtHinhthuc, txtSotien);
        UIHelper.nutChinh(btnThem);
        UIHelper.nutVien(btnSua, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnTim, UIHelper.MAU_CHINH);
        UIHelper.nutVien(btnXoa, UIHelper.MAU_NGUY_HIEM);
        UIHelper.nutVien(btnLammoi, UIHelper.MAU_CHU_PHU);
        UIHelper.boTronNut(8, btnThem, btnSua, btnTim, btnXoa, btnLammoi);
        UIHelper.dinhDangBang(jScrollPane1, tblKhen);
    }

    public void loadTable(String maNV) {
        DefaultTableModel model = (DefaultTableModel) tblKhen.getModel();
        model.setRowCount(0);
        try {
            new KhenthuongkiluatDAO().laydanhsach(model, maNV);
        } catch (SQLException e) {
            bao("Lỗi hiển thị: " + e.getMessage());
        }
    }

    private void chonDong() {
        int r = tblKhen.getSelectedRow();
        if (r < 0) return;
        JTextField[] o = cacO();
        for (int i = 0; i < o.length; i++) {
            Object v = tblKhen.getModel().getValueAt(
                    tblKhen.convertRowIndexToModel(r), i);
            o[i].setText(v == null ? "" : v.toString());
        }
    }

    private void luu(boolean laThem) {
        String id = txtMaqd.getText().trim();
        String maNV = txtManv.getText().trim();
        String loai = txtLoai.getText().trim();
        if (!laThem && id.isEmpty()) {
            bao("Hãy chọn dòng cần sửa.");
            return;
        }
        if (maNV.isEmpty() || loai.isEmpty()) {
            bao("Hãy nhập mã nhân viên và loại.");
            return;
        }

        String ngay;
        try {
            ngay = LocalDate.parse(txtNgayquyetdinh.getText().trim()).toString();
        } catch (DateTimeParseException e) {
            bao("Ngày phải có dạng năm-tháng-ngày, ví dụ 2026-12-26.");
            return;
        }

        String tien = txtSotien.getText().replaceAll("[.,\\s]", "");
        if (tien.isEmpty()) tien = "0";
        try {
            if (new BigDecimal(tien).signum() < 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            bao("Số tiền không hợp lệ.");
            return;
        }

        String[] d = {maNV, loai, ngay, txtLido.getText().trim(),
            txtHinhthuc.getText().trim(), tien};
        try {
            int kq = laThem ? new KhenthuongkiluatDAO().them(d, txtHoten.getText().trim())
                            : new KhenthuongkiluatDAO().sua(id, d);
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
        String id = txtMaqd.getText().trim();
        if (id.isEmpty()) {
            bao("Hãy chọn dòng cần xóa.");
            return;
        }
        if (JOptionPane.showConfirmDialog(this, "Xóa quyết định " + id + "?", "Xác nhận",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            bao(new KhenthuongkiluatDAO().xoa(id) > 0 ? "Xóa thành công!" : "Không tìm thấy mã này.");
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
        if (tblKhen.getRowCount() == 0) bao("Nhân viên này chưa có quyết định nào.");
    }

    private void lamMoi() {
        tblKhen.clearSelection();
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

        jLabel1 = new javax.swing.JLabel();
        jLabel2 = new javax.swing.JLabel();
        jLabel3 = new javax.swing.JLabel();
        jLabel4 = new javax.swing.JLabel();
        txtMaqd = new javax.swing.JTextField();
        txtManv = new javax.swing.JTextField();
        txtHoten = new javax.swing.JTextField();
        txtLoai = new javax.swing.JTextField();
        jLabel5 = new javax.swing.JLabel();
        jLabel6 = new javax.swing.JLabel();
        jLabel7 = new javax.swing.JLabel();
        jLabel8 = new javax.swing.JLabel();
        txtNgayquyetdinh = new javax.swing.JTextField();
        txtLido = new javax.swing.JTextField();
        txtHinhthuc = new javax.swing.JTextField();
        txtSotien = new javax.swing.JTextField();
        btnThem = new javax.swing.JButton();
        btnSua = new javax.swing.JButton();
        btnXoa = new javax.swing.JButton();
        btnTim = new javax.swing.JButton();
        btnLammoi = new javax.swing.JButton();
        jScrollPane1 = new javax.swing.JScrollPane();
        tblKhen = new javax.swing.JTable();
        jLabel9 = new javax.swing.JLabel();

        setBackground(new java.awt.Color(255, 255, 255));
        setPreferredSize(new java.awt.Dimension(1100, 740));

        jLabel1.setText("Mã quyết định");

        jLabel2.setText("Mã nhân viên");

        jLabel3.setText("Loại");

        jLabel4.setText("Họ tên");

        jLabel5.setText("Ngày quyết định");

        jLabel6.setText("Lí do");

        jLabel7.setText("Hình thức");

        jLabel8.setText("Số tiền");

        btnThem.setText("Thêm");

        btnSua.setText("Sửa");

        btnXoa.setText("Xóa");

        btnTim.setText("Tìm theo mã nhân viên");

        btnLammoi.setText("Làm mới");

        tblKhen.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null},
                {null, null, null, null, null, null, null, null}
            },
            new String [] {
                "Mã quyết định", "Mã nhân viên", "Họ tên", "Loại", "Ngày quyết định", "Lí do", "Hình thức", "Số tiền"
            }
        ));
        jScrollPane1.setViewportView(tblKhen);

        jLabel9.setFont(new java.awt.Font("Segoe UI", 1, 24)); // NOI18N
        jLabel9.setForeground(new java.awt.Color(15, 23, 42));
        jLabel9.setText("Khen thưởng và Kỉ luật");
        jLabel9.setMaximumSize(new java.awt.Dimension(116, 32));
        jLabel9.setMinimumSize(new java.awt.Dimension(116, 32));
        jLabel9.setPreferredSize(new java.awt.Dimension(116, 32));

        txtMaqd.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtMaqd.setPreferredSize(new java.awt.Dimension(130, 34));
        txtManv.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtManv.setPreferredSize(new java.awt.Dimension(130, 34));
        txtHoten.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHoten.setPreferredSize(new java.awt.Dimension(130, 34));
        txtLoai.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtLoai.setPreferredSize(new java.awt.Dimension(130, 34));
        txtNgayquyetdinh.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtNgayquyetdinh.setPreferredSize(new java.awt.Dimension(130, 34));
        txtLido.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtLido.setPreferredSize(new java.awt.Dimension(130, 34));
        txtHinhthuc.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtHinhthuc.setPreferredSize(new java.awt.Dimension(130, 34));
        txtSotien.setFont(new java.awt.Font("Segoe UI", 0, 13)); // NOI18N
        txtSotien.setPreferredSize(new java.awt.Dimension(130, 34));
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
                                    .addGroup(layout.createSequentialGroup()
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                                .addComponent(txtMaqd)
                                                .addComponent(txtNgayquyetdinh, javax.swing.GroupLayout.DEFAULT_SIZE, 79, Short.MAX_VALUE)
                                                .addComponent(jLabel1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                                            .addComponent(jLabel5))
                                        .addGap(61, 61, 61)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                                            .addComponent(txtManv, javax.swing.GroupLayout.DEFAULT_SIZE, 79, Short.MAX_VALUE)
                                            .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtLido, javax.swing.GroupLayout.DEFAULT_SIZE, 79, Short.MAX_VALUE)
                                            .addComponent(jLabel2, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addComponent(btnThem)
                                        .addGap(36, 36, 36)
                                        .addComponent(btnSua)
                                        .addGap(35, 35, 35)
                                        .addComponent(btnXoa)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(41, 41, 41)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtHoten, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtHinhthuc, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(18, 18, 18)
                                        .addComponent(btnTim)))
                                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(56, 56, 56)
                                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                                            .addComponent(txtLoai, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(txtSotien, javax.swing.GroupLayout.PREFERRED_SIZE, 79, javax.swing.GroupLayout.PREFERRED_SIZE)
                                            .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 61, javax.swing.GroupLayout.PREFERRED_SIZE)))
                                    .addGroup(layout.createSequentialGroup()
                                        .addGap(43, 43, 43)
                                        .addComponent(btnLammoi))))
                            .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, 471, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addGap(0, 495, Short.MAX_VALUE)))
                .addContainerGap())
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addComponent(jLabel9, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel1, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel2, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel3, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel4, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtMaqd, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtManv, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHoten, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtLoai, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(jLabel5, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel6, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel7, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(jLabel8, javax.swing.GroupLayout.PREFERRED_SIZE, 26, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtNgayquyetdinh, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtLido, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtHinhthuc, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(txtSotien, javax.swing.GroupLayout.PREFERRED_SIZE, 34, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnThem, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnSua, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnXoa, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnTim, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnLammoi, javax.swing.GroupLayout.PREFERRED_SIZE, 36, javax.swing.GroupLayout.PREFERRED_SIZE))
                .addGap(18, 18, 18)
                .addComponent(jScrollPane1, javax.swing.GroupLayout.PREFERRED_SIZE, 284, javax.swing.GroupLayout.PREFERRED_SIZE)
                .addContainerGap(215, Short.MAX_VALUE))
        );
    }// </editor-fold>//GEN-END:initComponents


    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnLammoi;
    private javax.swing.JButton btnSua;
    private javax.swing.JButton btnThem;
    private javax.swing.JButton btnTim;
    private javax.swing.JButton btnXoa;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JLabel jLabel2;
    private javax.swing.JLabel jLabel3;
    private javax.swing.JLabel jLabel4;
    private javax.swing.JLabel jLabel5;
    private javax.swing.JLabel jLabel6;
    private javax.swing.JLabel jLabel7;
    private javax.swing.JLabel jLabel8;
    private javax.swing.JLabel jLabel9;
    private javax.swing.JScrollPane jScrollPane1;
    private javax.swing.JTable tblKhen;
    private javax.swing.JTextField txtHinhthuc;
    private javax.swing.JTextField txtHoten;
    private javax.swing.JTextField txtLido;
    private javax.swing.JTextField txtLoai;
    private javax.swing.JTextField txtManv;
    private javax.swing.JTextField txtMaqd;
    private javax.swing.JTextField txtNgayquyetdinh;
    private javax.swing.JTextField txtSotien;
    // End of variables declaration//GEN-END:variables
}
