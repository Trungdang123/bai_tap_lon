package util;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.util.Map;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.JPanel;
import javax.swing.border.TitledBorder;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.chart.renderer.category.StandardBarPainter;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

/**
 * Tiện ích tạo và vẽ biểu đồ JFreeChart theo theme phẳng dùng chung.
 */
public final class BieuDoHelper {

    private static final Color MAU_CHINH = new Color(37, 99, 235);    // #2563EB
    private static final Color MAU_LUOI  = new Color(226, 232, 240);  // #E2E8F0

    private BieuDoHelper() {
    }

    /**
     * Tạo khung card trắng có tiêu đề cho biểu đồ.
     */
    public static JPanel taoKhungBieuDo(String tieuDe, int chieuRong, int chieuCao) {
        JPanel pnl = new JPanel(new BorderLayout());
        pnl.setBackground(Color.WHITE);
        pnl.setBorder(BorderFactory.createTitledBorder(
                null,
                tieuDe,
                TitledBorder.DEFAULT_JUSTIFICATION,
                TitledBorder.DEFAULT_POSITION,
                new Font("Segoe UI", Font.BOLD, 14)
        ));
        Dimension size = new Dimension(chieuRong, chieuCao);
        pnl.setPreferredSize(size);
        pnl.setMinimumSize(size);
        pnl.setMaximumSize(size);
        return pnl;
    }

    /**
     * Vẽ biểu đồ cột dùng chung cho cả dữ liệu Integer và Double.
     */
    public static void veBieuDoCot(
            JPanel container,
            Map<String, ? extends Number> data,
            String nhanTrucY,
            Function<String, String> dinhDangTen,
            int chieuRong,
            int chieuCao) {

        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        data.forEach((ten, giaTri) -> {
            String nhan = dinhDangTen != null ? dinhDangTen.apply(ten) : ten;
            dataset.addValue(giaTri, "Giá trị", nhan);
        });

        JFreeChart chart = ChartFactory.createBarChart(
                "", "", nhanTrucY, dataset, PlotOrientation.VERTICAL, false, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        CategoryPlot plot = chart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setRangeGridlinePaint(MAU_LUOI);

        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, MAU_CHINH);
        renderer.setBarPainter(new StandardBarPainter());
        renderer.setShadowVisible(false);

        ganChartVaoPanel(container, chart, chieuRong, chieuCao);
    }

    /**
     * Vẽ biểu đồ tròn với bảng màu tùy chọn cho từng nhóm.
     */
    public static void veBieuDoTron(
            JPanel container,
            Map<String, ? extends Number> data,
            Map<String, Color> mauTheoNhom,
            int chieuRong,
            int chieuCao) {

        DefaultPieDataset<String> dataset = new DefaultPieDataset<>();
        data.forEach(dataset::setValue);

        JFreeChart chart = ChartFactory.createPieChart("", dataset, true, true, false);
        chart.setBackgroundPaint(Color.WHITE);

        PiePlot plot = (PiePlot) chart.getPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setOutlineVisible(false);
        plot.setShadowPaint(null);

        if (mauTheoNhom != null) {
            mauTheoNhom.forEach(plot::setSectionPaint);
        }

        ganChartVaoPanel(container, chart, chieuRong, chieuCao);
    }

    private static void ganChartVaoPanel(JPanel container, JFreeChart chart, int w, int h) {
        ChartPanel cp = new ChartPanel(chart);
        Dimension size = new Dimension(w, h);
        cp.setPreferredSize(size);
        cp.setMaximumSize(size);

        container.removeAll();
        container.add(cp, BorderLayout.CENTER);
        container.revalidate();
        container.repaint();
    }
}
