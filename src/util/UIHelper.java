/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import javax.swing.*;

public class UIHelper {

    // Bộ màu chuẩn của toàn dự án
    public static final Color MAU_CHINH = new Color(37, 99, 235);     // #2563EB (xanh dương)
    public static final Color MAU_THANH_CONG = new Color(22, 163, 74);// #16A34A (xanh lá)
    public static final Color MAU_NGUY_HIEM = new Color(220, 38, 38); // #DC2626 (đỏ)
    public static final Color MAU_NEN = new Color(241, 245, 249);     // #F1F5F9
    public static final Color MAU_VIEN = new Color(226, 232, 240);    // #E2E8F0
    public static final Color MAU_CHON_DONG = new Color(219, 234, 254);// #DBEAFE
    public static final Color MAU_CHU = new Color(15, 23, 42);        // #0F172A
    public static final Color MAU_CHU_PHU = new Color(100, 116, 139); // #64748B

    public static final Font FONT_THUONG = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_DAM = new Font("Segoe UI", Font.BOLD, 13);

    public static void boTronO(int docong, JComponent... ds) {
        for (JComponent c : ds) {
            c.putClientProperty("FlatLaf.style", "arc: " + docong);
        }
    }

    public static void boTronText(int docong, JTextField... ds) {
        for (JTextField txt : ds) {
            txt.putClientProperty("FlatLaf.style", "arc: " + docong);
        }
    }

    public static void boTronNut(int docong, JButton... ds) {
        for (JButton btn : ds) {
            btn.putClientProperty("FlatLaf.style", "arc: " + docong);
        }
    }

    /** Nút chính (nền xanh dương, chữ trắng, bo góc) */
    public static void nutChinh(JButton btn) {
        btn.setBackground(MAU_CHINH);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_DAM);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    /** Nút phụ dạng viền (nền trắng, viền & chữ cùng màu) */
    public static void nutVien(JButton btn, Color mau) {
        btn.setBorder(UIManager.getBorder("Button.border"));
        btn.setBackground(Color.WHITE);
        btn.setForeground(mau);
        btn.setFont(FONT_DAM);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.borderColor", mau);
    }

    /** Bo tròn ô nhập liệu hoặc combobox */

    /** Placeholder mờ tự động của FlatLaf cho JTextField / JPasswordField */
    public static void placeholder(JTextField txt, String text) {
        txt.putClientProperty("JTextField.placeholderText", text);
    }

    /** Làm đẹp JTable + JScrollPane đồng bộ toàn app */
    public static void dinhDangBang(JScrollPane sp, JTable tbl) {
        sp.getViewport().setBackground(Color.WHITE);
        sp.setBorder(BorderFactory.createLineBorder(MAU_VIEN));

        tbl.setRowHeight(32);
        tbl.setFont(FONT_THUONG);
        tbl.setForeground(MAU_CHU);
        tbl.setGridColor(MAU_VIEN);
        tbl.setShowVerticalLines(false);
        tbl.setSelectionBackground(MAU_CHON_DONG);
        tbl.setSelectionForeground(MAU_CHU);
        tbl.getTableHeader().setFont(FONT_DAM);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }

    /** Style nút tab gạch chân (dùng cho ThongKePanelV3, TuyenDungPanel...) */
    public static void chonTab(JButton btnChon, JButton... tatCaTab) {
        for (JButton btn : tatCaTab) {
            btn.setForeground(MAU_CHU_PHU);
            btn.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
            btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        }
        btnChon.setForeground(MAU_CHINH);
        btnChon.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, MAU_CHINH),
                BorderFactory.createEmptyBorder(10, 5, 8, 5)
        ));
    }
}