package GUI;

import BUS.DetailSupplierBUS;
import DTO.DetailSupplierDTO;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Supplier_AddEdit extends JDialog {

    private final DetailSupplierBUS bus = new DetailSupplierBUS();
    private final Supplier parentPanel;
    private final DetailSupplierDTO supplierToEdit;

    private JTextField txtID, txtTen, txtDiaChi, txtSDT;
    private JPanel btnLuu, btnHuy;
    private JLabel lblBtnLuu;

    public Supplier_AddEdit(JFrame parent, Supplier parentPanel, DetailSupplierDTO supplierToEdit) {
        super(parent, true);
        this.parentPanel = parentPanel;
        this.supplierToEdit = supplierToEdit;
        initComponents();
        loadData();
        checkValid();
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(500, 650);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());
        getRootPane().setBorder(new LineBorder(new Color(0, 123, 255), 2));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        
        JLabel lblTitle = new JLabel(supplierToEdit == null ? "THÊM NHÀ CUNG CẤP" : "CẬP NHẬT THÔNG TIN");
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

        addInput(pnlInput, gbc, row++, "Mã Nhà Cung Cấp (*):", txtID = createTextField());
        if (supplierToEdit != null) { 
            txtID.setEditable(false); 
            txtID.setBackground(new Color(240, 240, 240)); 
        }

        addInput(pnlInput, gbc, row++, "Tên Nhà Cung Cấp (*):", txtTen = createTextField());
        
        addInput(pnlInput, gbc, row++, "Số Điện Thoại (*):", txtSDT = createTextField());
        txtSDT.addKeyListener(new KeyAdapter() { public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); } });
        
        addInput(pnlInput, gbc, row++, "Địa Chỉ:", txtDiaChi = createTextField());
        add(pnlInput, BorderLayout.CENTER);

        DocumentListener docListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkValid(); }
            public void removeUpdate(DocumentEvent e) { checkValid(); }
            public void changedUpdate(DocumentEvent e) { checkValid(); }
        };
        txtID.getDocument().addDocumentListener(docListener);
        txtTen.getDocument().addDocumentListener(docListener);
        txtSDT.getDocument().addDocumentListener(docListener);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new EmptyBorder(0, 0, 20, 0));

        btnLuu = new JPanel(new GridBagLayout());
        btnLuu.setPreferredSize(new Dimension(150, 45));
        btnLuu.setBackground(Color.GRAY);
        btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        lblBtnLuu = new JLabel(supplierToEdit == null ? "THÊM MỚI" : "LƯU THAY ĐỔI");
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
        String id = txtID.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSDT.getText().trim();
        boolean isValid = !id.isEmpty() && !ten.isEmpty() && !sdt.isEmpty() && sdt.length() >= 9;
        if (isValid) {
            btnLuu.setBackground(supplierToEdit == null ? new Color(46, 204, 113) : new Color(52, 152, 219));
            btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            btnLuu.setBackground(Color.GRAY);
            btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }

    private void loadData() {
        if (supplierToEdit != null) {
            txtID.setText(supplierToEdit.getId());
            txtTen.setText(supplierToEdit.getTen());
            txtDiaChi.setText(supplierToEdit.getDiaChi());
            txtSDT.setText(supplierToEdit.getSdt());
        }
    }

    private void xuLyLuu() {
        String id = txtID.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSDT.getText().trim();
        if (id.isEmpty() || ten.isEmpty() || sdt.isEmpty()) return;

        DetailSupplierDTO ncc = new DetailSupplierDTO();
        ncc.setId(id); ncc.setTen(ten); ncc.setDiaChi(txtDiaChi.getText().trim()); ncc.setSdt(sdt);

        if (supplierToEdit == null) {
            if (!checkID(ncc.getId())) {
                JOptionPane.showMessageDialog(this, "Mã NCC đã tồn tại!");
                return;
            }
            bus.insertNCC(ncc);
        } else bus.updateNCC(ncc);

        parentPanel.showAll();
        dispose();
    }

    private boolean checkID(String id) {
        if (bus.dsncc == null) bus.docNCC();
        for (DetailSupplierDTO ncc : bus.dsncc) {
            if (ncc.getId().equalsIgnoreCase(id)) return false;
        }
        return true;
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