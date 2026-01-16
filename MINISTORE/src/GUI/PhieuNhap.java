package GUI;

import BUS.DetailReceiptBUS;
import BUS.ReceiptBUS;
import DTO.DetailReceiptDTO;
import DTO.ReceiptDTO;

import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class PhieuNhap extends JPanel {

    private final ReceiptBUS receiptBus = new ReceiptBUS();
    private final DetailReceiptBUS detailBus = new DetailReceiptBUS();
    
    private DefaultTableModel modelReceipt; 
    private JTable tbReceipt;

    private JTextField txtSearch;
    private JTextField txtDateFrom, txtDateTo;
    private JTextField txtPriceFrom, txtPriceTo;
    
    private final DecimalFormat df = new DecimalFormat("#,###");
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");

    public PhieuNhap() {
        initComponents();
        loadReceipts();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250)); 

        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        pnlFilter.setBackground(Color.WHITE);
        pnlFilter.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JPanel pnlSearch = createFilterBlock("Tìm kiếm từ khóa");
        txtSearch = createTextField(150);
        pnlSearch.add(txtSearch);
        
        JPanel pnlDate = createFilterBlock("Lọc Ngày (yyyy-MM-dd)");
        txtDateFrom = createTextField(100); txtDateFrom.setToolTipText("Từ ngày");
        txtDateTo = createTextField(100);   txtDateTo.setToolTipText("Đến ngày");
        pnlDate.add(new JLabel("Từ:")); pnlDate.add(txtDateFrom);
        pnlDate.add(new JLabel("Đến:")); pnlDate.add(txtDateTo);
        
        JPanel pnlPrice = createFilterBlock("Khoảng Giá (VNĐ)");
        txtPriceFrom = createTextField(100);
        txtPriceTo = createTextField(100);
        pnlPrice.add(new JLabel("Từ:")); pnlPrice.add(txtPriceFrom);
        pnlPrice.add(new JLabel("Đến:")); pnlPrice.add(txtPriceTo);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
        pnlAction.setBackground(Color.WHITE);
        
        JButton btnLoc = createButton("Lọc Phiếu", new Color(46, 204, 113));
        btnLoc.addActionListener(e -> filterReceipts());
        
        JButton btnReset = createButton("Làm mới", new Color(52, 152, 219));
        btnReset.setToolTipText("Xóa bộ lọc và tải lại dữ liệu");
        btnReset.addActionListener(e -> resetFilters());
        
        JButton btnExport = createButton("Xuất Excel", new Color(39, 174, 96));
        btnExport.addActionListener(e -> xuatExcel());

        pnlAction.add(btnLoc);
        pnlAction.add(btnReset);
        pnlAction.add(btnExport);

        pnlFilter.add(pnlSearch);
        pnlFilter.add(pnlDate);
        pnlFilter.add(pnlPrice);
        pnlFilter.add(pnlAction);
        
        JPanel pnlMain = new JPanel(new BorderLayout());
        pnlMain.add(pnlFilter, BorderLayout.NORTH);
        
        String[] headerRec = {"Mã PN", "Ngày Tạo", "Người Tạo", "Mã NCC", "Tổng Tiền (VNĐ)"};
        modelReceipt = new DefaultTableModel(headerRec, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tbReceipt = createTable(modelReceipt);
        
        tbReceipt.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    int row = tbReceipt.getSelectedRow();
                    if (row != -1) {
                        String maPN = tbReceipt.getValueAt(row, 0).toString();
                        showDetailDialog(maPN);
                    }
                }
            }
        });

        pnlMain.add(new JScrollPane(tbReceipt), BorderLayout.CENTER);
        
        JLabel lblHint = new JLabel("Mẹo: Nháy đúp chuột vào dòng phiếu nhập để xem chi tiết sản phẩm.", JLabel.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 14));
        lblHint.setBorder(new EmptyBorder(5,0,5,0));
        pnlMain.add(lblHint, BorderLayout.SOUTH);

        add(pnlMain, BorderLayout.CENTER);
    }

    private void loadReceipts() {
        receiptBus.docPN(); 
        displayList(receiptBus.dspn);
    }
    
    private void displayList(ArrayList<ReceiptDTO> list) {
        modelReceipt.setRowCount(0);
        if (list == null) return;
        for (ReceiptDTO pn : list) {
            modelReceipt.addRow(new Object[]{
                pn.getMaPN(),
                pn.getNgayTao(),
                pn.getNguoiTao(),
                pn.getMaNCC(),
                df.format(pn.getTongTien())
            });
        }
    }

    private void resetFilters() {
        txtSearch.setText("");
        txtDateFrom.setText("");
        txtDateTo.setText("");
        txtPriceFrom.setText("");
        txtPriceTo.setText("");
        loadReceipts();
    }

    private void filterReceipts() {
        if (receiptBus.dspn == null) receiptBus.docPN();
        ArrayList<ReceiptDTO> result = new ArrayList<>();
        
        String keyword = txtSearch.getText().toLowerCase().trim();
        Date dateFrom = parseDate(txtDateFrom.getText());
        Date dateTo = parseDate(txtDateTo.getText());
        long priceMin = parseLong(txtPriceFrom.getText());
        long priceMax = parseLong(txtPriceTo.getText());
        if (priceMax == 0) priceMax = Long.MAX_VALUE; 

        for (ReceiptDTO pn : receiptBus.dspn) {
            boolean match = true;
            
            if (!keyword.isEmpty()) {
                String searchStr = (pn.getMaPN() + " " + pn.getNguoiTao() + " " + pn.getMaNCC()).toLowerCase();
                if (!searchStr.contains(keyword)) {
                    match = false;
                }
            }
            
            if (match && (dateFrom != null || dateTo != null)) {
                Date pnDate = pn.getNgayTao();
                if (dateFrom != null && pnDate.before(dateFrom)) match = false;
                if (dateTo != null && pnDate.after(dateTo)) match = false;
            }
            
            if (match) {
                if (pn.getTongTien() < priceMin || pn.getTongTien() > priceMax) {
                    match = false;
                }
            }
            
            if (match) result.add(pn);
        }
        
        displayList(result);
        if (result.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy phiếu nhập nào phù hợp!");
        }
    }

    private void showDetailDialog(String maPN) {
        JDialog dialog = new JDialog((JFrame) SwingUtilities.getWindowAncestor(this), "Chi Tiết Phiếu Nhập: " + maPN, true);
        dialog.setSize(950, 600);
        dialog.setLocationRelativeTo(this);
        dialog.setLayout(new BorderLayout());

        ReceiptDTO pn = null;
        if (receiptBus.dspn == null) receiptBus.docPN();
        for (ReceiptDTO item : receiptBus.dspn) {
            if (item.getMaPN().equals(maPN)) {
                pn = item;
                break;
            }
        }

        JPanel pnlInfo = new JPanel(new GridLayout(1, 3, 10, 10));
        pnlInfo.setBorder(new EmptyBorder(10, 20, 10, 20));
        pnlInfo.setBackground(new Color(240, 248, 255));
        
        JLabel lbl1 = new JLabel("Ngày tạo: " + (pn != null ? pn.getNgayTao() : ""));
        JLabel lbl2 = new JLabel("Người nhập: " + (pn != null ? pn.getNguoiTao() : ""));
        JLabel lbl3 = new JLabel("Tổng tiền: " + (pn != null ? df.format(pn.getTongTien()) + " VNĐ" : ""));
        lbl1.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl2.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl3.setFont(new Font("Segoe UI", Font.BOLD, 16)); lbl3.setForeground(Color.RED);
        
        pnlInfo.add(lbl1); pnlInfo.add(lbl2); pnlInfo.add(lbl3);
        dialog.add(pnlInfo, BorderLayout.NORTH);

        String[] headerDet = {"Mã SP", "Tên SP", "Nhà CC", "Loại", "Đơn Giá", "SL", "Đơn Vị", "Thành Tiền"};
        DefaultTableModel modelDet = new DefaultTableModel(headerDet, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        JTable tbDet = createTable(modelDet);
        
        detailBus.docCTPN(maPN);
        for (DetailReceiptDTO ct : detailBus.dsctpn) {
            modelDet.addRow(new Object[]{
                ct.getMaSP(), 
                ct.getTenSP(), 
                ct.getMaNCC(), 
                ct.getLoaiSP(),
                df.format(ct.getDonGia()), 
                ct.getSoLuong(), 
                ct.getDonVi(),
                df.format(ct.getThanhTien())
            });
        }
        
        tbDet.getColumnModel().getColumn(1).setPreferredWidth(150); 
        tbDet.getColumnModel().getColumn(2).setPreferredWidth(80);

        dialog.add(new JScrollPane(tbDet), BorderLayout.CENTER);

        JButton btnClose = new JButton("Đóng");
        btnClose.addActionListener(e -> dialog.dispose());
        JPanel pnlFoot = new JPanel(); pnlFoot.add(btnClose);
        dialog.add(pnlFoot, BorderLayout.SOUTH);
        
        dialog.setVisible(true);
    }

    private void xuatExcel() {
        if (tbReceipt.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Danh sách trống!");
            return;
        }
        try {
            JFileChooser jFileChooser = new JFileChooser();
            jFileChooser.setDialogTitle("Lưu file Excel");
            if (jFileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
                File saveFile = jFileChooser.getSelectedFile();
                if (!saveFile.toString().toLowerCase().endsWith(".xlsx")) {
                    saveFile = new File(saveFile.toString() + ".xlsx");
                }
                Workbook wb = new XSSFWorkbook();
                Sheet sheet = wb.createSheet("PhieuNhap");
                
                Row rowCol = sheet.createRow(0);
                for (int i = 0; i < tbReceipt.getColumnCount(); i++) {
                    Cell cell = rowCol.createCell(i);
                    cell.setCellValue(tbReceipt.getColumnName(i));
                }
                for (int j = 0; j < tbReceipt.getRowCount(); j++) {
                    Row row = sheet.createRow(j + 1);
                    for (int k = 0; k < tbReceipt.getColumnCount(); k++) {
                        Cell cell = row.createCell(k);
                        if (tbReceipt.getValueAt(j, k) != null)
                            cell.setCellValue(tbReceipt.getValueAt(j, k).toString());
                    }
                }
                FileOutputStream out = new FileOutputStream(saveFile);
                wb.write(out);
                wb.close(); out.close();
                JOptionPane.showMessageDialog(this, "Xuất thành công!");
                Desktop.getDesktop().open(saveFile);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
        }
    }

    private Date parseDate(String dateStr) {
        try {
            if (dateStr.trim().isEmpty()) return null;
            return dateFormat.parse(dateStr);
        } catch (ParseException e) {
            return null;
        }
    }
    
    private long parseLong(String numStr) {
        try {
            return Long.parseLong(numStr.replace(",", "").replace(".", "").trim());
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private JPanel createFilterBlock(String title) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createTitledBorder(null, title, TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new Font("Segoe UI", Font.BOLD, 14), new Color(0, 123, 255)));
        return p;
    }

    private JTextField createTextField(int width) {
        JTextField txt = new JTextField();
        txt.setPreferredSize(new Dimension(width, 35));
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        return txt;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(110, 40));
        return btn;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(40);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(center);
        return table;
    }
}