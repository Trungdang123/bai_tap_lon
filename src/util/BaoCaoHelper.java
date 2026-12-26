package util;

import org.openpdf.text.Document;
import org.openpdf.text.Element;
import org.openpdf.text.Font;
import org.openpdf.text.PageSize;
import org.openpdf.text.Paragraph;
import org.openpdf.text.Phrase;
import org.openpdf.text.pdf.BaseFont;
import org.openpdf.text.pdf.PdfPCell;
import org.openpdf.text.pdf.PdfPTable;
import org.openpdf.text.pdf.PdfWriter;
import java.awt.Color;
import java.awt.Component;
import java.awt.Desktop;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import javax.swing.JTable;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.TableModel;

/**
 * Tiện ích xuất dữ liệu JTable ra file CSV (mở chuẩn tiếng Việt bằng Excel) và in báo cáo.
 */
public final class BaoCaoHelper {

    private BaoCaoHelper() {
    }

    /**
     * Xuất dữ liệu từ JTable ra file CSV (UTF-8 BOM) để Excel mở không bị lỗi font tiếng Việt.
     */
    public static void xuatExcelCSV(Component parent, JTable table, String tenMacDinh) {
        if (table == null || table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Không có dữ liệu để xuất!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn nơi lưu file Excel (CSV)");
        chooser.setFileFilter(new FileNameExtensionFilter("Excel CSV (*.csv)", "csv"));
        chooser.setSelectedFile(new File(tenMacDinh + ".csv"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".csv")) {
            file = new File(file.getAbsolutePath() + ".csv");
        }

        try (FileOutputStream fos = new FileOutputStream(file);
             OutputStreamWriter osw = new OutputStreamWriter(fos, StandardCharsets.UTF_8);
             BufferedWriter writer = new BufferedWriter(osw)) {

            // Ghi UTF-8 BOM để Microsoft Excel nhận diện đúng tiếng Việt
            writer.write('\uFEFF');

            TableModel model = table.getModel();
            int colCount = model.getColumnCount();
            int rowCount = model.getRowCount();

            // Tiêu đề cột
            for (int c = 0; c < colCount; c++) {
                writer.write(escapeCSV(model.getColumnName(c)));
                if (c < colCount - 1) {
                    writer.write(',');
                }
            }
            writer.newLine();

            // Dữ liệu từng dòng
            for (int r = 0; r < rowCount; r++) {
                for (int c = 0; c < colCount; c++) {
                    Object val = model.getValueAt(r, c);
                    writer.write(escapeCSV(val == null ? "" : val.toString()));
                    if (c < colCount - 1) {
                        writer.write(',');
                    }
                }
                writer.newLine();
            }
            writer.flush();

            int chon = JOptionPane.showConfirmDialog(
                    parent,
                    "Xuất file thành công:\n" + file.getAbsolutePath() + "\n\nBạn có muốn mở file ngay không?",
                    "Xuất Excel thành công",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (chon == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(parent, "Lỗi khi xuất file: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    /**
     * Xuất JTable ra file PDF (dùng OpenPDF), gồm: Tiêu đề, Bộ lọc, Bảng dữ liệu và Ngày xuất.
     */
    public static void xuatPDF(
            Component parent,
            JTable table,
            String tieuDe,
            String thongTinLoc,
            String tenMacDinh) {

        if (table == null || table.getRowCount() == 0) {
            JOptionPane.showMessageDialog(parent, "Không có dữ liệu để xuất PDF!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Bước 1: Chọn nơi lưu file .pdf
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Chọn nơi lưu file PDF");
        chooser.setFileFilter(new FileNameExtensionFilter("PDF (*.pdf)", "pdf"));
        chooser.setSelectedFile(new File(tenMacDinh + ".pdf"));

        if (chooser.showSaveDialog(parent) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File file = chooser.getSelectedFile();
        if (!file.getName().toLowerCase().endsWith(".pdf")) {
            file = new File(file.getAbsolutePath() + ".pdf");
        }

        Document doc = new Document(PageSize.A4, 30, 30, 30, 30);
        try {
            // Bước 2: Mở luồng ghi PDF
            PdfWriter.getInstance(doc, new FileOutputStream(file));
            doc.open();

            // Bước 3: Nạp font Arial của Windows để hiển thị tiếng Việt có dấu
            BaseFont bf = taoFontTiengViet();
            Font fontTieuDe = new Font(bf, 16, Font.BOLD, new Color(15, 23, 42));
            Font fontPhu    = new Font(bf, 10, Font.ITALIC, new Color(100, 116, 139));
            Font fontHeader = new Font(bf, 10, Font.BOLD, new Color(30, 41, 59));
            Font fontO      = new Font(bf, 10, Font.NORMAL, new Color(15, 23, 42));

            // Bước 4: Ghi tiêu đề & thông tin lọc
            Paragraph pTieuDe = new Paragraph(tieuDe.toUpperCase(), fontTieuDe);
            pTieuDe.setAlignment(Element.ALIGN_CENTER);
            pTieuDe.setSpacingAfter(6);
            doc.add(pTieuDe);

            Paragraph pLoc = new Paragraph(thongTinLoc, fontPhu);
            pLoc.setAlignment(Element.ALIGN_CENTER);
            pLoc.setSpacingAfter(14);
            doc.add(pLoc);

            // Bước 5: Tạo bảng PDF có số cột bằng JTable
            TableModel model = table.getModel();
            int soCot = model.getColumnCount();
            int soDong = model.getRowCount();

            PdfPTable pdfTable = new PdfPTable(soCot);
            pdfTable.setWidthPercentage(100);
            pdfTable.setHeaderRows(1);

            // Ghi dòng tiêu đề cột
            for (int c = 0; c < soCot; c++) {
                PdfPCell cell = new PdfPCell(new Phrase(model.getColumnName(c), fontHeader));
                cell.setBackgroundColor(new Color(241, 245, 249));
                cell.setPadding(6);
                pdfTable.addCell(cell);
            }

            // Ghi dữ liệu từng dòng
            for (int r = 0; r < soDong; r++) {
                for (int c = 0; c < soCot; c++) {
                    Object val = model.getValueAt(r, c);
                    PdfPCell cell = new PdfPCell(new Phrase(val == null ? "" : val.toString(), fontO));
                    cell.setPadding(5);
                    pdfTable.addCell(cell);
                }
            }
            doc.add(pdfTable);

            // Bước 6: Ghi ngày xuất báo cáo ở cuối trang
            String ngayXuat = LocalDate.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
            Paragraph pNgay = new Paragraph("Ngày xuất báo cáo: " + ngayXuat, fontPhu);
            pNgay.setAlignment(Element.ALIGN_RIGHT);
            pNgay.setSpacingBefore(12);
            doc.add(pNgay);

            doc.close();

            int chon = JOptionPane.showConfirmDialog(
                    parent,
                    "Xuất PDF thành công:\n" + file.getAbsolutePath() + "\n\nBạn có muốn mở file ngay không?",
                    "Xuất PDF thành công",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.INFORMATION_MESSAGE
            );
            if (chon == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(file);
            }
        } catch (Exception e) {
            if (doc.isOpen()) {
                doc.close();
            }
            JOptionPane.showMessageDialog(parent, "Lỗi khi xuất PDF: " + e.getMessage(), "Lỗi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static BaseFont taoFontTiengViet() throws Exception {
        File fontArial = new File("C:\\Windows\\Fonts\\arial.ttf");
        if (fontArial.exists()) {
            return BaseFont.createFont(fontArial.getAbsolutePath(), BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
        }
        return BaseFont.createFont(BaseFont.HELVETICA, BaseFont.CP1252, BaseFont.NOT_EMBEDDED);
    }

    private static String escapeCSV(String text) {
        String escaped = text.replace("\"", "\"\"");
        return "\"" + escaped + "\"";
    }
}
