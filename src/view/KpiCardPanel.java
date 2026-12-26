package view;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import util.UIHelper;

/**
 * Thẻ KPI tái sử dụng (Tiêu đề, Số liệu chính, Chú thích).
 */
public class KpiCardPanel extends JPanel {

    private final JLabel lblTieuDe = new JLabel();
    private final JLabel lblSo = new JLabel();
    private final JLabel lblChuThich = new JLabel();

    public KpiCardPanel() {
        this("Tiêu đề", "0", "");
    }

    public KpiCardPanel(String tieuDe, String so, String chuThich) {
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIHelper.MAU_VIEN),
                BorderFactory.createEmptyBorder(10, 18, 10, 14)
        ));
        setLayout(new BorderLayout(0, 4));

        lblTieuDe.setFont(UIHelper.FONT_THUONG);
        lblTieuDe.setForeground(UIHelper.MAU_CHU);

        lblSo.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblSo.setForeground(UIHelper.MAU_CHU);

        lblChuThich.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblChuThich.setForeground(UIHelper.MAU_CHU_PHU);

        JPanel pnlNoiDung = new JPanel(new GridLayout(3, 1, 0, 2));
        pnlNoiDung.setOpaque(false);
        pnlNoiDung.add(lblTieuDe);
        pnlNoiDung.add(lblSo);
        pnlNoiDung.add(lblChuThich);

        add(pnlNoiDung, BorderLayout.CENTER);
        setDuLieu(tieuDe, so, chuThich);
    }

    public void setDuLieu(String tieuDe, String so, String chuThich) {
        lblTieuDe.setText(tieuDe);
        lblSo.setText(so);
        lblChuThich.setText(chuThich);
    }

    public void setGiaTri(String so, String chuThich) {
        lblSo.setText(so);
        lblChuThich.setText(chuThich);
    }
}
