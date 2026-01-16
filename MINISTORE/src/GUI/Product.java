package GUI;

import BUS.ProductBUS;
import DTO.ProductDTO;
import java.awt.*;
import java.awt.event.*;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import org.apache.poi.ss.usermodel.Cell;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

public class Product extends JPanel {

    private final ProductBUS bus = new ProductBUS();
    private DefaultTableModel tableModel;
    private final DecimalFormat df = new DecimalFormat("#,###");

    private JTextField txtTimKiem;
    private JComboBox<String> cbTimKiem;
    private JTable tbProduct;
    private JPanel btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem, btnXuatExcel;

    public Product() {
        initComponents();
        showAll();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 40));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setPreferredSize(new Dimension(0, 120));
        
        JLabel lblTitle = new JLabel("QUẢN LÝ SẢN PHẨM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlBody = createCardPanel();
        pnlBody.setLayout(new BorderLayout(15, 15));
        pnlBody.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel pnlToolBar = new JPanel(new BorderLayout());
        pnlToolBar.setBackground(Color.WHITE);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlSearch.setBackground(Color.WHITE);
        
        cbTimKiem = new JComboBox<>(new String[]{"Mã SP", "Tên SP", "Loại"});
        cbTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        cbTimKiem.setBackground(Color.WHITE);
        cbTimKiem.setPreferredSize(new Dimension(120, 45));
        
        txtTimKiem = new JTextField(15);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtTimKiem.setPreferredSize(new Dimension(200, 45));
        
        btnTimKiem = createButton("Tìm", new Color(52, 73, 94));
        btnTimKiem.setPreferredSize(new Dimension(100, 45));
        btnTimKiem.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { timKiem(); } });
        
        btnLamMoi = createButton("Làm Mới", new Color(241, 196, 15));
        btnLamMoi.setPreferredSize(new Dimension(120, 45));
        btnLamMoi.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { showAll(); txtTimKiem.setText(""); } });

        pnlSearch.add(cbTimKiem);
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);
        pnlSearch.add(btnLamMoi);
        pnlToolBar.add(pnlSearch, BorderLayout.WEST);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlAction.setBackground(Color.WHITE);

        btnThem = createButton("Thêm SP", new Color(46, 204, 113));
        btnThem.setPreferredSize(new Dimension(150, 45));
        btnThem.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { openAddEditForm(null); } });

        btnSua = createButton("Sửa", new Color(52, 152, 219));
        btnSua.setPreferredSize(new Dimension(100, 45));
        btnSua.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { openEditForm(); } });

        btnXoa = createButton("Xóa", new Color(231, 76, 60));
        btnXoa.setPreferredSize(new Dimension(100, 45));
        btnXoa.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { xoaSP(); } });

        btnXuatExcel = createButton("Xuất Excel", new Color(39, 174, 96));
        btnXuatExcel.setPreferredSize(new Dimension(100, 45));
        btnXuatExcel.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { xuatExcel(); } });
        
        pnlAction.add(btnThem);
        pnlAction.add(btnSua);
        pnlAction.add(btnXoa);
        pnlAction.add(btnXuatExcel);
        pnlToolBar.add(pnlAction, BorderLayout.EAST);

        pnlBody.add(pnlToolBar, BorderLayout.NORTH);

        String[] headers = {"Mã SP", "Tên SP", "Loại", "Đơn Giá", "Số Lượng", "Đơn Vị"};
        tableModel = new DefaultTableModel(headers, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tbProduct = createTable(tableModel);
        pnlBody.add(new JScrollPane(tbProduct), BorderLayout.CENTER);

        add(pnlBody, BorderLayout.CENTER);
    }

    public void showAll() {
        tableModel.setRowCount(0);
        bus.docSP();
        
        for (ProductDTO sp : bus.dssp) {
            tableModel.addRow(new Object[]{
                sp.getMaSP(), 
                sp.getTenSP(), 
                sp.getLoaiSP(), 
                df.format(sp.getDonGia()), 
                sp.getSoLuong(), 
                sp.getDonVi()
            });
        }
    }

    private void openAddEditForm(ProductDTO sp) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        Product_AddEdit dialog = new Product_AddEdit(parent, this, sp);
        dialog.setVisible(true);
        showAll();
    }

    private void openEditForm() {
        int row = tbProduct.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm cần sửa!");
            return;
        }
        String maSP = tbProduct.getValueAt(row, 0).toString();
        ProductDTO sp = bus.getByMaSP(maSP);
        if (sp != null) {
            openAddEditForm(sp);
        }
    }

    private void xoaSP() {
        int row = tbProduct.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn sản phẩm để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String maSP = tbProduct.getValueAt(row, 0).toString();
            bus.deleteSP(maSP);
            JOptionPane.showMessageDialog(this, "Đã xóa!");
            showAll();
        }
    }

    private void timKiem() {
        String input = txtTimKiem.getText().toLowerCase();
        String type = cbTimKiem.getSelectedItem().toString();
        tableModel.setRowCount(0);
        bus.docSP();

        for (ProductDTO sp : bus.dssp) {
            boolean match = false;
            switch(type) {
                case "Mã SP": if(sp.getMaSP().toLowerCase().contains(input)) match = true; break;
                case "Tên SP": if(sp.getTenSP().toLowerCase().contains(input)) match = true; break;
                case "Loại": if(sp.getLoaiSP().toLowerCase().contains(input)) match = true; break;
            }
            
            if (match) {
                tableModel.addRow(new Object[]{
                    sp.getMaSP(), sp.getTenSP(), sp.getLoaiSP(), 
                    df.format(sp.getDonGia()), sp.getSoLuong(), sp.getDonVi()
                });
            }
        }
    }

    private void xuatExcel() {
        try {
            JFileChooser jFileChooser = new JFileChooser();
            jFileChooser.showSaveDialog(this);
            File saveFile = jFileChooser.getSelectedFile();

            if (saveFile != null) {
                if (!saveFile.toString().toLowerCase().endsWith(".xlsx")) {
                    saveFile = new File(saveFile.toString() + ".xlsx");
                }
                Workbook wb = new XSSFWorkbook();
                Sheet sheet = wb.createSheet("Product");
                Row rowCol = sheet.createRow(0);
                for (int i = 0; i < tbProduct.getColumnCount(); i++) {
                    Cell cell = rowCol.createCell(i);
                    cell.setCellValue(tbProduct.getColumnName(i));
                }
                for (int j = 0; j < tbProduct.getRowCount(); j++) {
                    Row row = sheet.createRow(j + 1);
                    for (int k = 0; k < tbProduct.getColumnCount(); k++) {
                        Cell cell = row.createCell(k);
                        if (tbProduct.getValueAt(j, k) != null) {
                            cell.setCellValue(tbProduct.getValueAt(j, k).toString());
                        }
                    }
                }
                FileOutputStream out = new FileOutputStream(saveFile);
                wb.write(out);
                wb.close();
                out.close();
                JOptionPane.showMessageDialog(this, "Xuất Excel thành công!");
                Desktop.getDesktop().open(saveFile);
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "Lỗi xuất file: " + e.getMessage());
        }
    }

    private JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        return p;
    }

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Color.WHITE);
        btn.add(lbl);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(45);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++){
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        return table;
    }
}