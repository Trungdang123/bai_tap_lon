/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package util;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import javax.swing.*;

public class UIHelper {

    public static final Color MAU_CHINH = new Color(37, 99, 235);     
    public static final Color MAU_THANH_CONG = new Color(22, 163, 74);
    public static final Color MAU_NEN_THANH_CONG = new Color(220, 252, 231);
    public static final Color MAU_NGUY_HIEM = new Color(220, 38, 38); 
    public static final Color MAU_NEN_NGUY_HIEM = new Color(254, 226, 226);
    public static final Color MAU_CANH_BAO = new Color(217, 119, 6);
    public static final Color MAU_NEN = new Color(241, 245, 249);     
    public static final Color MAU_VIEN = new Color(226, 232, 240);    
    public static final Color MAU_CHON_DONG = new Color(219, 234, 254);
    public static final Color MAU_CHU = new Color(15, 23, 42);        
    public static final Color MAU_CHU_PHU = new Color(100, 116, 139); 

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

    public static void nutChinh(JButton btn) {
        btn.setBackground(MAU_CHINH);
        btn.setForeground(Color.WHITE);
        btn.setFont(FONT_DAM);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static void nutVien(JButton btn, Color mau) {
        btn.setBorder(UIManager.getBorder("Button.border"));
        btn.setBackground(Color.WHITE);
        btn.setForeground(mau);
        btn.setFont(FONT_DAM);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty("JButton.borderColor", mau);
    }

    public static void placeholder(JTextField txt, String text) {
        txt.putClientProperty("JTextField.placeholderText", text);
    }

    public static void dinhDangBang(JScrollPane sp, JTable tbl) {
        sp.getViewport().setBackground(Color.WHITE);
        tbl.getTableHeader().setFont(FONT_DAM);
        tbl.getTableHeader().setPreferredSize(new Dimension(0, 36));
    }

    public static void chonTab(JButton btnChon, JButton... tatCaTab) {
        for (JButton btn : tatCaTab) {
            btn.setForeground(MAU_CHU_PHU);
            btn.setBorder(BorderFactory.createEmptyBorder(0, 0, 2, 0));
        }
        btnChon.setForeground(MAU_CHINH);
        btnChon.setBorder(BorderFactory.createMatteBorder(0, 0, 2, 0, MAU_CHINH));
    }
}