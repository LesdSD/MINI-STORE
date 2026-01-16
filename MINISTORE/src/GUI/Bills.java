package GUI;

import BUS.BillBUS;
import BUS.DetailBillBUS;
import DTO.BillDTO;
import DTO.DetailBillDTO;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;

import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Bills extends JPanel {

    private final BillBUS billBus = new BillBUS();
    private final DetailBillBUS detailBus = new DetailBillBUS();
    
    private DefaultTableModel modelBill;
    private JTable tbBill;

    private JTextField txtSearch;
    private JTextField txtDateFrom, txtDateTo;
    private JTextField txtPriceFrom, txtPriceTo;
    
    private final DecimalFormat df = new DecimalFormat("#,###");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public Bills() {
        initComponents();
        setCurrentDate();
        filterBills();
        
        this.addAncestorListener(new javax.swing.event.AncestorListener() {
            public void ancestorAdded(javax.swing.event.AncestorEvent event) { filterBills(); }
            public void ancestorRemoved(javax.swing.event.AncestorEvent event) {}
            public void ancestorMoved(javax.swing.event.AncestorEvent event) {}
        });
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 30));
        pnlHeader.setBackground(new Color(0, 123, 255)); 
        pnlHeader.setPreferredSize(new Dimension(0, 100)); 
        
        JLabel lblTitle = new JLabel("QUẢN LÝ HÓA ĐƠN BÁN HÀNG");
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 32)); 
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlBody = new JPanel(new BorderLayout(20, 20));
        pnlBody.setBackground(new Color(245, 246, 250));
        pnlBody.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        pnlFilter.setBackground(Color.WHITE);
        pnlFilter.setBorder(new EmptyBorder(5, 5, 5, 5));
        
        JPanel pnlSearch = createFilterBlock("Tìm kiếm (Mã HĐ, KH, NV)");
        txtSearch = createTextField(150);
        pnlSearch.add(txtSearch);
        
        JPanel pnlDate = createFilterBlock("Lọc Ngày (yyyy-MM-dd)");
        txtDateFrom = createTextField(100); txtDateFrom.setToolTipText("Từ ngày");
        txtDateTo = createTextField(100);   txtDateTo.setToolTipText("Đến ngày");
        pnlDate.add(new JLabel("Từ:")); pnlDate.add(txtDateFrom);
        pnlDate.add(new JLabel("Đến:")); pnlDate.add(txtDateTo);
        
        JPanel pnlPrice = createFilterBlock("Tổng Tiền (VNĐ)");
        txtPriceFrom = createTextField(100);
        txtPriceTo = createTextField(100);
        pnlPrice.add(new JLabel("Từ:")); pnlPrice.add(txtPriceFrom);
        pnlPrice.add(new JLabel("Đến:")); pnlPrice.add(txtPriceTo);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        pnlAction.setBackground(Color.WHITE);
        
        JButton btnLoc = createButton("Lọc HĐ", new Color(46, 204, 113));
        btnLoc.addActionListener(e -> filterBills());
        
        JButton btnReset = createButton("Làm mới", new Color(52, 152, 219));
        btnReset.addActionListener(e -> {
            txtSearch.setText("");
            txtPriceFrom.setText(""); txtPriceTo.setText("");
            setCurrentDate(); 
            filterBills();
        });
        
        JButton btnExport = createButton("Xuất PDF", new Color(231, 76, 60)); 
        btnExport.addActionListener(e -> xuatPDF());

        pnlAction.add(btnLoc);
        pnlAction.add(btnReset);
        pnlAction.add(btnExport);

        pnlFilter.add(pnlSearch);
        pnlFilter.add(pnlDate);
        pnlFilter.add(pnlPrice);
        pnlFilter.add(pnlAction);
        
        pnlBody.add(pnlFilter, BorderLayout.NORTH);
        
        String[] header = {"Mã HĐ", "Mã KH", "Ngày Tạo", "Người Tạo", "Tổng Tiền"};
        modelBill = new DefaultTableModel(header, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tbBill = createTable(modelBill);
        
        tbBill.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tbBill.getSelectedRow();
                    if (row != -1) {
                        int maHD = Integer.parseInt(tbBill.getValueAt(row, 0).toString());
                        showDetailDialog(maHD);
                    }
                }
            }
        });

        pnlBody.add(new JScrollPane(tbBill), BorderLayout.CENTER);
        
        add(pnlBody, BorderLayout.CENTER);
    }

    private void setCurrentDate() {
        if (ModeStaff.ngayLamViec != null) {
            txtDateFrom.setText(ModeStaff.ngayLamViec);
            txtDateTo.setText(ModeStaff.ngayLamViec);
        } else {
            String today = dateFormat.format(new Date());
            txtDateFrom.setText(today);
            txtDateTo.setText(today);
        }
    }

    private void filterBills() {
        billBus.docHD();
        ArrayList<BillDTO> result = new ArrayList<>();
        
        String keyword = txtSearch.getText().toLowerCase().trim();
        Date dateFrom = parseDate(txtDateFrom.getText());
        Date dateTo = parseDate(txtDateTo.getText());
        long priceMin = parseLong(txtPriceFrom.getText());
        long priceMax = parseLong(txtPriceTo.getText());
        if (priceMax == 0) priceMax = Long.MAX_VALUE;

        Collections.sort(billBus.dshd, (o1, o2) -> o2.getMaHD() - o1.getMaHD());

        for (BillDTO hd : billBus.dshd) {
            boolean match = true;
            
            if (!keyword.isEmpty()) {
                String str = (hd.getMaHD() + " " + hd.getMaKH() + " " + hd.getNguoiTao()).toLowerCase();
                if (!str.contains(keyword)) match = false;
            }
            if (match && (dateFrom != null || dateTo != null)) {
                String sHdDate = dateFormat.format(hd.getNgayTao());
                try {
                    Date dHD = dateFormat.parse(sHdDate);
                    if (dateFrom != null && dHD.before(dateFrom)) match = false;
                    if (dateTo != null && dHD.after(dateTo)) match = false;
                } catch (Exception e) {}
            }
            if (match) {
                if (hd.getTongTien() < priceMin || hd.getTongTien() > priceMax) match = false;
            }
            if (match) result.add(hd);
        }
        displayList(result);
    }
    
    private void displayList(ArrayList<BillDTO> list) {
        modelBill.setRowCount(0);
        if (list == null) return;
        for (BillDTO hd : list) {
            modelBill.addRow(new Object[]{
                hd.getMaHD(), hd.getMaKH(), hd.getNgayTao(), hd.getNguoiTao(), df.format(hd.getTongTien())
            });
        }
    }

    private void showDetailDialog(int maHD) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Chi Tiết Hóa Đơn: #" + maHD, true);
        dialog.setSize(950, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        BillDTO hd = null;
        for (BillDTO item : billBus.dshd) {
            if (item.getMaHD() == maHD) { hd = item; break; }
        }

        JPanel pnlInfo = new JPanel(new GridLayout(1, 3, 10, 10));
        pnlInfo.setBorder(new EmptyBorder(10, 20, 10, 20));
        pnlInfo.setBackground(new Color(240, 248, 255));
        
        JLabel lbl1 = new JLabel("Ngày tạo: " + (hd != null ? hd.getNgayTao() : ""));
        JLabel lbl2 = new JLabel("Khách hàng: " + (hd != null ? hd.getMaKH() : ""));
        JLabel lbl3 = new JLabel("Tổng tiền: " + (hd != null ? df.format(hd.getTongTien()) + " VNĐ" : ""));
        lbl1.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        lbl2.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        lbl3.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16)); lbl3.setForeground(Color.RED);
        
        pnlInfo.add(lbl1); pnlInfo.add(lbl2); pnlInfo.add(lbl3);
        dialog.add(pnlInfo, BorderLayout.NORTH);

        String[] headerDet = {"Mã SP", "Tên SP", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        DefaultTableModel modelDet = new DefaultTableModel(headerDet, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tbDet = createTable(modelDet);
        
        detailBus.docCTHD(maHD);
        for (DetailBillDTO ct : detailBus.dscthd) {
            modelDet.addRow(new Object[]{
                ct.getMaSP(), 
                "Sản phẩm " + ct.getMaSP(), 
                ct.getSoLuong(), 
                df.format(ct.getDonGia()), 
                df.format(ct.getThanhTien())
            });
        }
        
        tbDet.getColumnModel().getColumn(1).setPreferredWidth(200);
        dialog.add(new JScrollPane(tbDet), BorderLayout.CENTER);

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dialog.dispose());
        JPanel pnlFoot = new JPanel(); pnlFoot.add(btnClose);
        dialog.add(pnlFoot, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }

    private void xuatPDF() {
        int row = tbBill.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn hóa đơn để xuất!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Lưu hóa đơn PDF");
        int selection = fileChooser.showSaveDialog(this);

        if (selection == JFileChooser.APPROVE_OPTION) {
            File saveFile = fileChooser.getSelectedFile();
            if (!saveFile.toString().toLowerCase().endsWith(".pdf")) {
                saveFile = new File(saveFile.toString() + ".pdf");
            }

            int maHD = Integer.parseInt(tbBill.getValueAt(row, 0).toString());
            String tenKH = tbBill.getValueAt(row, 1).toString();
            String ngayTao = tbBill.getValueAt(row, 2).toString();
            String thuNgan = tbBill.getValueAt(row, 3).toString();
            long tongTien = Long.parseLong(tbBill.getValueAt(row, 4).toString().replace(",", "").replace(".", ""));
            
            detailBus.docCTHD(maHD); 

            try {
                Document document = new Document(PageSize.A5, 30, 30, 20, 20); 
                PdfWriter.getInstance(document, new FileOutputStream(saveFile));
                document.open();

                String fontPath = "C:\\Windows\\Fonts\\segoeui.ttf"; 
                BaseFont bf = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
                
                Font fTitle = new Font(bf, 20, Font.BOLD, BaseColor.BLUE);
                Font fInfo = new Font(bf, 10, Font.NORMAL, BaseColor.DARK_GRAY);
                Font fHeaderTable = new Font(bf, 10, Font.BOLD, BaseColor.WHITE);
                Font fRowTable = new Font(bf, 10, Font.NORMAL, BaseColor.BLACK);
                Font fTotalLabel = new Font(bf, 12, Font.NORMAL, BaseColor.BLACK);
                Font fTotalValue = new Font(bf, 12, Font.BOLD, BaseColor.BLACK);
                Font fBigTotal = new Font(bf, 16, Font.BOLD, BaseColor.RED);
                Font fFooter = new Font(bf, 10, Font.ITALIC, BaseColor.BLACK);

                PdfPTable headerTable = new PdfPTable(2);
                headerTable.setWidthPercentage(100);
                headerTable.setWidths(new float[]{60f, 40f});

                PdfPCell cellStore = new PdfPCell();
                cellStore.setBorder(Rectangle.NO_BORDER);
                cellStore.addElement(new Paragraph("MINI STORE", fTitle));
                cellStore.addElement(new Paragraph("28 Lê Văn Linh, Quận Cẩm Lệ, TP.Đà Nẵng", fInfo));
                cellStore.addElement(new Paragraph("Hotline: 0702-334-509", fInfo));
                headerTable.addCell(cellStore);

                PdfPCell cellInv = new PdfPCell();
                cellInv.setBorder(Rectangle.NO_BORDER);
                cellInv.setHorizontalAlignment(Element.ALIGN_RIGHT);
                Paragraph pInv = new Paragraph("HÓA ĐƠN", new Font(bf, 16, Font.BOLD, BaseColor.BLACK));
                pInv.setAlignment(Element.ALIGN_RIGHT);
                cellInv.addElement(pInv);
                
                Paragraph pMeta = new Paragraph();
                pMeta.setAlignment(Element.ALIGN_RIGHT);
                pMeta.setFont(fInfo);
                pMeta.add("Số: #" + maHD + "\n");
                pMeta.add("Ngày: " + ngayTao + "\n");
                pMeta.add("NV: " + thuNgan);
                cellInv.addElement(pMeta);
                
                headerTable.addCell(cellInv);
                document.add(headerTable);

                Paragraph line = new Paragraph("__________________________________________________________", fInfo);
                line.setAlignment(Element.ALIGN_CENTER);
                line.setSpacingAfter(10);
                document.add(line);

                Paragraph pCust = new Paragraph("Khách hàng: " + tenKH, fRowTable);
                pCust.setSpacingAfter(10);
                document.add(pCust);

                PdfPTable table = new PdfPTable(4);
                table.setWidthPercentage(100);
                table.setWidths(new float[]{45f, 15f, 20f, 20f});
                table.setSpacingBefore(5);
                
                addHeaderCell(table, "Tên SP", fHeaderTable);
                addHeaderCell(table, "SL", fHeaderTable);
                addHeaderCell(table, "Giá", fHeaderTable);
                addHeaderCell(table, "Tiền", fHeaderTable);

                for (DetailBillDTO ct : detailBus.dscthd) {
                    PdfPCell cName = new PdfPCell(new Phrase(ct.getMaSP(), fRowTable));
                    cName.setPadding(5); cName.setBorderColor(BaseColor.LIGHT_GRAY);
                    table.addCell(cName);

                    PdfPCell cSL = new PdfPCell(new Phrase(String.valueOf(ct.getSoLuong()), fRowTable));
                    cSL.setHorizontalAlignment(Element.ALIGN_CENTER); cSL.setPadding(5); cSL.setBorderColor(BaseColor.LIGHT_GRAY);
                    table.addCell(cSL);

                    PdfPCell cGia = new PdfPCell(new Phrase(df.format(ct.getDonGia()), fRowTable));
                    cGia.setHorizontalAlignment(Element.ALIGN_RIGHT); cGia.setPadding(5); cGia.setBorderColor(BaseColor.LIGHT_GRAY);
                    table.addCell(cGia);

                    PdfPCell cTien = new PdfPCell(new Phrase(df.format(ct.getThanhTien()), fRowTable));
                    cTien.setHorizontalAlignment(Element.ALIGN_RIGHT); cTien.setPadding(5); cTien.setBorderColor(BaseColor.LIGHT_GRAY);
                    table.addCell(cTien);
                }
                document.add(table);

                PdfPTable moneyTable = new PdfPTable(2);
                moneyTable.setWidthPercentage(100);
                moneyTable.setWidths(new float[]{50f, 50f});
                moneyTable.setSpacingBefore(15);

                PdfPCell cellLeft = new PdfPCell();
                cellLeft.setBorder(Rectangle.NO_BORDER);
                try {
                    String BANK_ID = "MB"; 
                    String ACCOUNT_NO = "0702334509"; 
                    String ACCOUNT_NAME = "TRAN ANH HUY"; 
                    String TEMPLATE = "compact"; 
                    String description = "Thanh toan HD " + maHD;
                    
                    String qrURL = "https://img.vietqr.io/image/" + BANK_ID + "-" + ACCOUNT_NO + "-" + TEMPLATE + ".png" +
                                   "?amount=" + tongTien +
                                   "&addInfo=" + URLEncoder.encode(description, StandardCharsets.UTF_8.toString()) +
                                   "&accountName=" + URLEncoder.encode(ACCOUNT_NAME, StandardCharsets.UTF_8.toString());

                    Image qrImage = Image.getInstance(new URL(qrURL));
                    qrImage.scaleToFit(100, 100); 
                    cellLeft.addElement(qrImage);
                    cellLeft.addElement(new Phrase("   Quét QR để thanh toán", fFooter));
                } catch (Exception e) {
                    cellLeft.addElement(new Phrase("Error QR"));
                }
                moneyTable.addCell(cellLeft);

                PdfPCell cellRight = new PdfPCell();
                cellRight.setBorder(Rectangle.NO_BORDER);
                cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
                
                PdfPTable subTable = new PdfPTable(2);
                subTable.setWidthPercentage(100);
                
                addMoneyRow(subTable, "Tổng tiền hàng:", df.format(tongTien), fTotalLabel, fTotalValue);
                addMoneyRow(subTable, "Tiền mặt:", "0", fTotalLabel, fTotalValue);
                addMoneyRow(subTable, "Tiền ATM/CK:", df.format(tongTien), fTotalLabel, fTotalValue);
                
                cellRight.addElement(subTable);
                
                Paragraph pBigTotal = new Paragraph("\nTỔNG CỘNG: " + df.format(tongTien), fBigTotal);
                pBigTotal.setAlignment(Element.ALIGN_RIGHT);
                cellRight.addElement(pBigTotal);
                
                moneyTable.addCell(cellRight);
                document.add(moneyTable);

                Paragraph pFooterPara = new Paragraph("\nCảm ơn quý khách & Hẹn gặp lại!", fFooter);
                pFooterPara.setAlignment(Element.ALIGN_CENTER);
                document.add(pFooterPara);

                document.close();
                JOptionPane.showMessageDialog(this, "Xuất hóa đơn thành công!");
                Desktop.getDesktop().open(saveFile);

            } catch (Exception e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Lỗi xuất PDF: " + e.getMessage());
            }
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new BaseColor(0, 123, 255)); 
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(6);
        cell.setBorderColor(BaseColor.WHITE);
        table.addCell(cell);
    }

    private void addMoneyRow(PdfPTable table, String label, String value, Font fLabel, Font fValue) {
        PdfPCell cLabel = new PdfPCell(new Phrase(label, fLabel));
        cLabel.setBorder(Rectangle.NO_BORDER);
        cLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cLabel);
        
        PdfPCell cValue = new PdfPCell(new Phrase(value, fValue));
        cValue.setBorder(Rectangle.NO_BORDER);
        cValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cValue);
    }

    private Date parseDate(String dateStr) {
        try {
            if (dateStr.trim().isEmpty()) return null;
            return dateFormat.parse(dateStr);
        } catch (ParseException e) { return null; }
    }
    
    private long parseLong(String numStr) {
        try {
            return Long.parseLong(numStr.replace(",", "").replace(".", "").trim());
        } catch (NumberFormatException e) { return 0; }
    }

    private JPanel createFilterBlock(String title) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder(null, title, javax.swing.border.TitledBorder.DEFAULT_JUSTIFICATION, javax.swing.border.TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14), new Color(0, 123, 255)));
        return p;
    }

    private JTextField createTextField(int width) {
        JTextField txt = new JTextField();
        txt.setPreferredSize(new Dimension(width, 35));
        txt.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        return txt;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 40));
        return btn;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 16));
        table.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(center);
        return table;
    }
}