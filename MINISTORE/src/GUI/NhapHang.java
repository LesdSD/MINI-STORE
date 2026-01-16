package GUI;

import BUS.DetailReceiptBUS;
import BUS.DetailSupplierBUS;
import BUS.ProductBUS;
import BUS.ReceiptBUS;
import DAO.AccountDAO;
import DTO.AccountDTO;
import DTO.DetailReceiptDTO;
import DTO.DetailSupplierDTO;
import DTO.ProductDTO;
import DTO.ReceiptDTO;

import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class NhapHang extends JPanel {

    private final ProductBUS productBus = new ProductBUS();
    private final ReceiptBUS receiptBus = new ReceiptBUS();
    private final DetailReceiptBUS detailReceiptBus = new DetailReceiptBUS();
    private final DetailSupplierBUS nccBus = new DetailSupplierBUS();
    
    private final String userName;
    private final AccountDTO currentUser;
    
    private final ArrayList<DetailReceiptDTO> tempDetails = new ArrayList<>();
    private DefaultTableModel modelTempImport; 
    private final DecimalFormat df = new DecimalFormat("#,###");

    private JTextField txtMaPN, txtMaSP, txtTenSP, txtDonGia, txtSoLuong, txtLoai, txtDonVi;
    private JComboBox<String> cbNCC;
    private JLabel lblThanhTienDuTinh; 
    private JTable tbTempImport;
    private JPanel btnThemSP, btnXoaSP, btnLuuPhieu, btnImportExcel;

    public NhapHang(String user) {
        this.userName = user;
        this.currentUser = AccountDAO.getInstance().selectById(user);
        initComponents();
        loadComboBoxNCC(); 
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250)); 

        JPanel pnlContent = createNewImportPanel();
        add(pnlContent, BorderLayout.CENTER);
    }

    private JPanel createNewImportPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 2, 30, 0)); 
        panel.setBackground(new Color(245, 246, 250));
        panel.setBorder(new EmptyBorder(10, 30, 30, 30)); 

        JPanel pnlLeft = createCardPanel();
        pnlLeft.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("THÔNG TIN NHẬP KHO", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        lblTitle.setForeground(new Color(0, 123, 255));
        lblTitle.setBorder(new EmptyBorder(20, 0, 20, 0)); 
        pnlLeft.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(Color.WHITE);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 20, 10, 20); 
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        gbc.gridwidth = 2; 
        addInputItem(pnlInput, gbc, 0, 0, "Mã Phiếu Nhập (Tự tạo):", txtMaPN = createTextField());
        gbc.gridwidth = 1; 

        JPanel pnlMaSP = new JPanel(new BorderLayout(5, 0));
        pnlMaSP.setBackground(Color.WHITE);
        
        txtMaSP = createTextField();
        txtMaSP.setEditable(false);
        txtMaSP.setBackground(new Color(240, 240, 240)); 
        
        JButton btnChonSP = new JButton("CHỌN SP");
        btnChonSP.setPreferredSize(new Dimension(100, 45));
        btnChonSP.setBackground(new Color(52, 152, 219));
        btnChonSP.setForeground(Color.WHITE);
        btnChonSP.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnChonSP.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnChonSP.addActionListener(e -> openProductDialog()); 
        
        pnlMaSP.add(txtMaSP, BorderLayout.CENTER);
        pnlMaSP.add(btnChonSP, BorderLayout.EAST);
        addInputItem(pnlInput, gbc, 1, 0, "Mã Sản Phẩm:", pnlMaSP);
        
        txtTenSP = createTextField();
        txtTenSP.setEditable(false);
        txtTenSP.setBackground(new Color(240, 240, 240));
        addInputItem(pnlInput, gbc, 1, 1, "Tên Sản Phẩm:", txtTenSP);
        
        txtLoai = createTextField(); txtLoai.setEditable(false); txtLoai.setBackground(new Color(240, 240, 240));
        txtDonVi = createTextField(); txtDonVi.setEditable(false); txtDonVi.setBackground(new Color(240, 240, 240));
        
        cbNCC = new JComboBox<>();
        cbNCC.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cbNCC.setBackground(Color.WHITE);
        cbNCC.setPreferredSize(new Dimension(0, 45));
        
        addInputItem(pnlInput, gbc, 2, 0, "Nhà Cung Cấp (*):", cbNCC);
        addInputItem(pnlInput, gbc, 2, 1, "Loại Hàng:", txtLoai);

        KeyAdapter calcListener = new KeyAdapter() {
            public void keyReleased(KeyEvent e) { calculateTotal(); }
        };
        
        txtDonGia = createTextField();
        txtDonGia.addKeyListener(calcListener);
        addInputItem(pnlInput, gbc, 3, 0, "Đơn Giá Nhập (*):", txtDonGia);
        
        txtSoLuong = createTextField();
        txtSoLuong.addKeyListener(calcListener);
        addInputItem(pnlInput, gbc, 3, 1, "Số Lượng (*):", txtSoLuong);

        lblThanhTienDuTinh = new JLabel("Thành tiền: 0 VND", JLabel.RIGHT);
        lblThanhTienDuTinh.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblThanhTienDuTinh.setForeground(new Color(231, 76, 60)); 
        gbc.gridx = 0; gbc.gridy = 8; gbc.gridwidth = 2; 
        pnlInput.add(lblThanhTienDuTinh, gbc);

        pnlLeft.add(pnlInput, BorderLayout.CENTER);

        JPanel pnlBtnLeft = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlBtnLeft.setBackground(Color.WHITE);
        
        btnThemSP = createButton("Thêm vào phiếu", new Color(46, 204, 113));
        btnThemSP.setPreferredSize(new Dimension(200, 45)); 
        btnThemSP.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { themSanPhamVaoPhieu(); } });
        
        btnXoaSP = createButton("Xóa dòng", new Color(231, 76, 60));
        btnXoaSP.setPreferredSize(new Dimension(150, 45));
        btnXoaSP.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { xoaSanPhamKhoiPhieu(); } });
        
        pnlBtnLeft.add(btnThemSP);
        pnlBtnLeft.add(btnXoaSP);
        pnlLeft.add(pnlBtnLeft, BorderLayout.SOUTH);

        JPanel pnlRight = createCardPanel();
        pnlRight.setLayout(new BorderLayout(15, 15));

        JLabel lblListTitle = new JLabel("DANH SÁCH CHI TIẾT NHẬP", JLabel.CENTER);
        lblListTitle.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        lblListTitle.setForeground(new Color(0, 123, 255));
        lblListTitle.setBorder(new EmptyBorder(25, 0, 15, 0)); 
        pnlRight.add(lblListTitle, BorderLayout.NORTH);

        String[] headers = {"Mã SP", "Tên SP", "Nhà CC", "Đơn Giá", "SL", "Thành Tiền"};
        modelTempImport = new DefaultTableModel(headers, 0);
        tbTempImport = createTable(modelTempImport);
        pnlRight.add(new JScrollPane(tbTempImport), BorderLayout.CENTER);

        JPanel pnlBtnRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 20, 20)); 
        pnlBtnRight.setBackground(Color.WHITE);

        btnImportExcel = createButton("Nhập Excel", new Color(39, 174, 96));
        btnImportExcel.setPreferredSize(new Dimension(150, 45)); 
        btnImportExcel.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { importFromExcel(); } });

        btnLuuPhieu = createButton("HOÀN TẤT PHIẾU", new Color(0, 123, 255));
        btnLuuPhieu.setPreferredSize(new Dimension(200, 45)); 
        btnLuuPhieu.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { luuPhieuNhap(); } });

        pnlBtnRight.add(btnImportExcel);
        pnlBtnRight.add(btnLuuPhieu);
        pnlRight.add(pnlBtnRight, BorderLayout.SOUTH);

        panel.add(pnlLeft);
        panel.add(pnlRight);
        return panel;
    }

    private void loadComboBoxNCC() {
        cbNCC.removeAllItems();
        if (nccBus.dsncc == null) nccBus.docNCC();
        for (DetailSupplierDTO ncc : nccBus.dsncc) {
            cbNCC.addItem(ncc.getId() + " - " + ncc.getTen());
        }
    }

    private void openProductDialog() {
        NhapHang_SelectProduct dialog = new NhapHang_SelectProduct((JFrame) SwingUtilities.getWindowAncestor(this), productBus);
        dialog.setVisible(true);
        
        ProductDTO p = dialog.getSelectedProduct();
        if (p != null) {
            txtMaSP.setText(p.getMaSP());
            txtTenSP.setText(p.getTenSP());
            txtLoai.setText(p.getLoaiSP());
            txtDonVi.setText(p.getDonVi());
            
            txtDonGia.requestFocus(); 
        }
    }

    private void calculateTotal() {
        try {
            String sGia = txtDonGia.getText().replace(",", "").replace(".", "").trim();
            String sSL = txtSoLuong.getText().replace(",", "").replace(".", "").trim();
            long gia = sGia.isEmpty() ? 0 : Long.parseLong(sGia);
            int sl = sSL.isEmpty() ? 0 : Integer.parseInt(sSL);
            lblThanhTienDuTinh.setText("Thành tiền: " + df.format(gia * sl) + " VND");
        } catch (NumberFormatException e) {
            lblThanhTienDuTinh.setText("Thành tiền: Lỗi nhập liệu");
        }
    }

    private void themSanPhamVaoPhieu() {
        if (!checkInput()) return;
        
        String maSP = txtMaSP.getText();
        String tenSP = txtTenSP.getText();
        long donGia = Long.parseLong(txtDonGia.getText().replace(",", ""));
        int soLuong = Integer.parseInt(txtSoLuong.getText());
        
        String loai = txtLoai.getText();
        if (loai == null || loai.trim().isEmpty()) {
            loai = "Khác"; 
        }
        String donVi = txtDonVi.getText();
        if (donVi == null || donVi.trim().isEmpty()) {
            donVi = "Cái";
        }

        String selectedNCC = cbNCC.getSelectedItem() != null ? cbNCC.getSelectedItem().toString() : "";
        if (selectedNCC.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn Nhà Cung Cấp!");
            return;
        }
        String maNCC = selectedNCC.split(" - ")[0]; 
        
        DetailReceiptDTO detail = new DetailReceiptDTO();
        detail.setMaPN(txtMaPN.getText());
        detail.setMaNCC(maNCC);
        detail.setMaSP(maSP);
        detail.setTenSP(tenSP);
        detail.setLoaiSP(loai); 
        detail.setDonVi(donVi);
        detail.setDonGia(donGia); 
        detail.setSoLuong(soLuong);
        detail.setThanhTien(donGia * soLuong); 
        
        boolean exists = false;
        for (DetailReceiptDTO d : tempDetails) {
            if (d.getMaSP().equals(maSP) && d.getMaNCC().equals(maNCC)) {
                d.setSoLuong(d.getSoLuong() + soLuong);
                d.setThanhTien(d.getDonGia() * d.getSoLuong()); 
                exists = true;
                break;
            }
        }
        if (!exists) {
            tempDetails.add(detail);
        }
        
        updateTempTable();
        clearProductInput(); 
    }

    private void updateTempTable() {
        modelTempImport.setRowCount(0);
        for (DetailReceiptDTO d : tempDetails) {
            modelTempImport.addRow(new Object[]{
                d.getMaSP(), 
                d.getTenSP(), 
                d.getMaNCC(),
                df.format(d.getDonGia()), 
                d.getSoLuong(), 
                df.format(d.getThanhTien())
            });
        }
    }

    private void xoaSanPhamKhoiPhieu() {
        int row = tbTempImport.getSelectedRow();
        if (row != -1) {
            tempDetails.remove(row);
            updateTempTable();
        } else {
            JOptionPane.showMessageDialog(this, "Chọn dòng để xóa!");
        }
    }

    private void luuPhieuNhap() {
        if (tempDetails.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Danh sách nhập trống!");
            return;
        }
        if (txtMaPN.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Chưa nhập Mã Phiếu!");
            return;
        }
        if (!checkMaPN(txtMaPN.getText())) {
             JOptionPane.showMessageDialog(this, "Mã Phiếu đã tồn tại!");
             return;
        }

        long tongTien = 0;
        for (DetailReceiptDTO d : tempDetails) tongTien += d.getThanhTien();

        ReceiptDTO receipt = new ReceiptDTO();
        receipt.setMaPN(txtMaPN.getText());
        receipt.setNgayTao(new java.sql.Date(System.currentTimeMillis()));
        receipt.setNguoiTao(currentUser != null ? currentUser.getFullName() : "Unknown");
        receipt.setTongTien((int)tongTien);
        
        if (!tempDetails.isEmpty()) {
            receipt.setMaNCC(tempDetails.get(0).getMaNCC());
        }
        
        receiptBus.insertPN(receipt);

        for (DetailReceiptDTO detail : tempDetails) {
            ProductDTO sp = productBus.getByMaSP(detail.getMaSP());
            if (sp != null) {
                productBus.updateSoLuong(detail.getMaSP(), detail.getSoLuong());
            }

            detail.setMaPN(receipt.getMaPN()); 
            detailReceiptBus.insertCTPN(detail);
        }

        JOptionPane.showMessageDialog(this, "Nhập hàng thành công!");
        tempDetails.clear();
        updateTempTable();
        txtMaPN.setText("");
        clearProductInput();
    }

    private void importFromExcel() {
        JOptionPane.showMessageDialog(this, "Tính năng đang cập nhật cho đa NCC");
    }

    private boolean checkInput() {
        if (txtMaSP.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!");
            return false;
        }
        if (txtDonGia.getText().isEmpty() || txtSoLuong.getText().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nhập giá và số lượng!");
            return false;
        }
        return true;
    }
    
    private void clearProductInput() {
        txtMaSP.setText(""); txtTenSP.setText(""); txtLoai.setText(""); txtDonVi.setText("");
        txtDonGia.setText(""); txtSoLuong.setText("");
        lblThanhTienDuTinh.setText("Thành tiền: 0 VND");
    }
    
    private boolean checkMaPN(String maPN) {
        if (receiptBus.dspn == null) receiptBus.docPN();
        for (ReceiptDTO r : receiptBus.dspn) {
            if (r.getMaPN().equals(maPN)) return false;
        }
        return true;
    }

    private void addInputItem(JPanel p, GridBagConstraints gbc, int row, int col, String label, Component cmp) {
        gbc.gridx = col;
        gbc.gridy = row * 2;
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(new Color(100, 100, 100));
        p.add(lbl, gbc);
        gbc.gridy = row * 2 + 1;
        p.add(cmp, gbc);
    }

    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        txt.setPreferredSize(new Dimension(0, 45)); 
        txt.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return txt;
    }

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
        btn.setPreferredSize(new Dimension(130, 45)); 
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
        for(int i=0; i<table.getColumnCount(); i++) table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        return table;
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
}