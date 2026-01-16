package GUI;

import BUS.ProductBUS;
import DTO.ProductDTO;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Product_AddEdit extends JDialog {

    private final ProductBUS bus = new ProductBUS();
    private final Product parentPanel;
    private final ProductDTO productToEdit;
   
    private JTextField txtMaSP, txtTenSP, txtDonGia, txtSoLuong;
    private JComboBox<String> cbLoai, cbDonVi;
    private JPanel btnLuu, btnHuy;
    private JLabel lblBtnLuu;

    public Product_AddEdit(JFrame parent, Product parentPanel, ProductDTO productToEdit) {
        super(parent, true);
        this.parentPanel = parentPanel;
        this.productToEdit = productToEdit;
        initComponents();
        loadData();
        checkValid();
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(500, 750);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());
        getRootPane().setBorder(new LineBorder(new Color(0, 123, 255), 2));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        
        JLabel lblTitle = new JLabel(productToEdit == null ? "THÊM SẢN PHẨM MỚI" : "CẬP NHẬT SẢN PHẨM");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setBorder(new EmptyBorder(20, 40, 20, 40)); 
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0); 
        gbc.weightx = 1.0;
        gbc.gridx = 0; 
        int row = 0;

        addInput(pnlInput, gbc, row++, "Mã Sản Phẩm (*):", txtMaSP = createTextField());
        if (productToEdit != null) { 
            txtMaSP.setEditable(false); 
            txtMaSP.setBackground(new Color(240, 240, 240)); 
        }
        
        addInput(pnlInput, gbc, row++, "Tên Sản Phẩm (*):", txtTenSP = createTextField());

        cbLoai = createComboBox(new String[]{});
        loadLoaiSP(); 
        addInput(pnlInput, gbc, row++, "Loại Sản Phẩm:", cbLoai);

        String[] donViList = {"Cái", "Lon", "Hộp", "Thùng", "Kg", "Lít", "Chai", "Gói"};
        cbDonVi = createComboBox(donViList);
        addInput(pnlInput, gbc, row++, "Đơn Vị Tính:", cbDonVi);

        addInput(pnlInput, gbc, row++, "Đơn Giá Bán (VNĐ) (*):", txtDonGia = createTextField());
        txtDonGia.addKeyListener(new KeyAdapter() { public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); } });

        addInput(pnlInput, gbc, row++, "Số Lượng Tồn (Chỉ xem):", txtSoLuong = createTextField());
        txtSoLuong.setText("0"); 
        txtSoLuong.setEditable(false); 
        txtSoLuong.setBackground(new Color(240, 240, 240)); 
        txtSoLuong.setToolTipText("Vui lòng vào chức năng 'Nhập Hàng' để tăng số lượng.");

        add(pnlInput, BorderLayout.CENTER);

        DocumentListener docListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkValid(); }
            public void removeUpdate(DocumentEvent e) { checkValid(); }
            public void changedUpdate(DocumentEvent e) { checkValid(); }
        };
        txtMaSP.getDocument().addDocumentListener(docListener);
        txtTenSP.getDocument().addDocumentListener(docListener);
        txtDonGia.getDocument().addDocumentListener(docListener);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new EmptyBorder(0, 0, 20, 0));

        btnLuu = new JPanel(new GridBagLayout());
        btnLuu.setPreferredSize(new Dimension(150, 45));
        btnLuu.setBackground(Color.GRAY);
        btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        lblBtnLuu = new JLabel(productToEdit == null ? "THÊM MỚI" : "LƯU THAY ĐỔI");
        lblBtnLuu.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBtnLuu.setForeground(Color.WHITE);
        btnLuu.add(lblBtnLuu);
        btnLuu.addMouseListener(new MouseAdapter() { 
            public void mousePressed(MouseEvent e) { 
                Color bg = btnLuu.getBackground();
                if (bg.equals(new Color(46, 204, 113)) || bg.equals(new Color(52, 152, 219))) xuLyLuu(); 
            } 
        });

        btnHuy = createButton("HỦY BỎ", new Color(149, 165, 166));
        btnHuy.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { dispose(); } });

        pnlFooter.add(btnLuu); pnlFooter.add(btnHuy);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private void checkValid() {
        String ma = txtMaSP.getText().trim();
        String ten = txtTenSP.getText().trim();
        String gia = txtDonGia.getText().trim();
        boolean isValid = !ma.isEmpty() && !ten.isEmpty() && !gia.isEmpty();
        if (isValid) {
            btnLuu.setBackground(productToEdit == null ? new Color(46, 204, 113) : new Color(52, 152, 219));
            btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            btnLuu.setBackground(Color.GRAY);
            btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }

    private void loadLoaiSP() {
        cbLoai.removeAllItems();
        String[] dsLoai = bus.getDSLoai();
        for (String loai : dsLoai) { if (!loai.equals("TẤT CẢ")) cbLoai.addItem(loai); }
    }

    private void loadData() {
        if (productToEdit != null) {
            txtMaSP.setText(productToEdit.getMaSP());
            txtTenSP.setText(productToEdit.getTenSP());
            cbLoai.setSelectedItem(productToEdit.getLoaiSP());
            cbDonVi.setSelectedItem(productToEdit.getDonVi());
            txtDonGia.setText(String.valueOf((long)productToEdit.getDonGia()));
            txtSoLuong.setText(String.valueOf(productToEdit.getSoLuong()));
        }
    }

    private void xuLyLuu() {
        String ma = txtMaSP.getText().trim();
        String ten = txtTenSP.getText().trim();
        String giaStr = txtDonGia.getText().replace(",", "").replace(".", "");
        
        if (ma.isEmpty() || ten.isEmpty() || giaStr.isEmpty()) return;

        ProductDTO sp = new ProductDTO();
        sp.setMaSP(ma); sp.setTenSP(ten);
        sp.setLoaiSP(cbLoai.getSelectedItem() != null ? cbLoai.getSelectedItem().toString().toUpperCase() : "KHAC");
        sp.setDonVi(cbDonVi.getSelectedItem() != null ? cbDonVi.getSelectedItem().toString() : "Cái");
        
        try {
            sp.setDonGia(Integer.parseInt(giaStr));
            if (productToEdit == null) {
                sp.setSoLuong(0);
            } else {
                sp.setSoLuong(productToEdit.getSoLuong()); 
            }
        } catch (NumberFormatException e) { return; }

        if (productToEdit == null) {
            if (bus.getByMaSP(sp.getMaSP()) != null) {
                JOptionPane.showMessageDialog(this, "Mã sản phẩm đã tồn tại!");
                return;
            }
            bus.insertSP(sp);
        } else bus.updateSP(sp);

        parentPanel.showAll();
        dispose();
    }

    private void addInput(JPanel p, GridBagConstraints gbc, int row, String label, Component cmp) {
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
        txt.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(200, 200, 200)), new EmptyBorder(5, 10, 5, 10)));
        return txt;
    }
    
    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setEditable(true);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        cb.setBackground(Color.WHITE);
        cb.setPreferredSize(new Dimension(0, 45));
        return cb;
    }

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
        btn.setBackground(bg);
        btn.setPreferredSize(new Dimension(150, 45));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Color.WHITE);
        btn.add(lbl);
        return btn;
    }
}