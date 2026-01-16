package GUI;

import BUS.CustomerBUS;
import DTO.CustomerDTO;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Customer_AddEdit extends JDialog {

    private final CustomerBUS bus = new CustomerBUS();
    private final Customerform parentPanel;
    private final CustomerDTO customerToEdit;

    public boolean isSuccess = false;

    private JTextField txtHoKH, txtTenKH, txtSDT, txtTongChiTieu, txtLoaiKH;
    private JPanel btnLuu, btnHuy;
    private JLabel lblBtnLuu;
    private boolean isSaving = false;

    public Customer_AddEdit(JFrame parent, Customerform parentPanel, CustomerDTO customerToEdit) {
        super(parent, true);
        this.parentPanel = parentPanel;
        this.customerToEdit = customerToEdit;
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
        
        JLabel lblTitle = new JLabel(customerToEdit == null ? "THÊM KHÁCH HÀNG" : "CẬP NHẬT KHÁCH HÀNG");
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

        addInput(pnlInput, gbc, row++, "Họ đệm (*):", txtHoKH = createTextField());
        addInput(pnlInput, gbc, row++, "Tên (*):", txtTenKH = createTextField());
        
        addInput(pnlInput, gbc, row++, "Số Điện Thoại (*):", txtSDT = createTextField());
        txtSDT.addKeyListener(new KeyAdapter() { public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); } });
        
        txtLoaiKH = createTextField();
        txtLoaiKH.setEditable(false);
        txtLoaiKH.setBackground(new Color(240, 248, 255));
        txtLoaiKH.setFont(new Font("Segoe UI", Font.BOLD, 18));
        txtLoaiKH.setForeground(new Color(230, 126, 34)); 
        addInput(pnlInput, gbc, row++, "Hạng Thành Viên:", txtLoaiKH);

        txtTongChiTieu = createTextField();
        txtTongChiTieu.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { updateRankAuto(); } });
        addInput(pnlInput, gbc, row++, "Tổng Chi Tiêu (VNĐ):", txtTongChiTieu);
        add(pnlInput, BorderLayout.CENTER);

        DocumentListener docListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkValid(); }
            public void removeUpdate(DocumentEvent e) { checkValid(); }
            public void changedUpdate(DocumentEvent e) { checkValid(); }
        };
        txtHoKH.getDocument().addDocumentListener(docListener);
        txtTenKH.getDocument().addDocumentListener(docListener);
        txtSDT.getDocument().addDocumentListener(docListener);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new EmptyBorder(0, 0, 20, 0));

        btnLuu = new JPanel(new GridBagLayout());
        btnLuu.setPreferredSize(new Dimension(150, 45));
        btnLuu.setBackground(Color.GRAY);
        btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        lblBtnLuu = new JLabel(customerToEdit == null ? "THÊM MỚI" : "LƯU THAY ĐỔI");
        lblBtnLuu.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBtnLuu.setForeground(Color.WHITE);
        btnLuu.add(lblBtnLuu);
        btnLuu.addMouseListener(new MouseAdapter() { 
            public void mousePressed(MouseEvent e) { 
                Color bg = btnLuu.getBackground();
                if ((bg.equals(new Color(46, 204, 113)) || bg.equals(new Color(52, 152, 219))) && !isSaving) {
                    xuLyLuu(); 
                }
            } 
        });

        btnHuy = createButton("HỦY BỎ", new Color(149, 165, 166));
        btnHuy.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { dispose(); } });

        pnlFooter.add(btnLuu);
        pnlFooter.add(btnHuy);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private void checkValid() {
        String ho = txtHoKH.getText().trim();
        String ten = txtTenKH.getText().trim();
        String sdt = txtSDT.getText().trim();
        boolean isValid = !ho.isEmpty() && !ten.isEmpty() && !sdt.isEmpty() && sdt.length() >= 9;
        if (isValid) {
            btnLuu.setBackground(customerToEdit == null ? new Color(46, 204, 113) : new Color(52, 152, 219));
            btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            btnLuu.setBackground(Color.GRAY);
            btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }

    private void loadData() {
        if (customerToEdit != null) {
            txtHoKH.setText(customerToEdit.getHoKH());
            txtTenKH.setText(customerToEdit.getTenKH());
            txtSDT.setText(customerToEdit.getSdt());
            txtTongChiTieu.setText(String.valueOf(customerToEdit.getTongChiTieu()));
            txtLoaiKH.setText(customerToEdit.getLoaiKH());
        } else {
            txtTongChiTieu.setText("0");
            txtLoaiKH.setText("Thành viên");
        }
    }

    private void updateRankAuto() {
        try {
            String sTien = txtTongChiTieu.getText().replace(",", "").replace(".", "");
            long tien = sTien.isEmpty() ? 0 : Long.parseLong(sTien);
            CustomerDTO tempKH = new CustomerDTO();
            tempKH.setTongChiTieu(tien);
            txtLoaiKH.setText(tempKH.getLoaiKH()); 
        } catch (NumberFormatException ex) { txtLoaiKH.setText("Lỗi nhập số"); }
    }

    private void xuLyLuu() {
        isSaving = true;
        btnLuu.setBackground(Color.GRAY);
        btnLuu.setCursor(new Cursor(Cursor.WAIT_CURSOR));

        try {
            String ho = txtHoKH.getText().trim();
            String ten = txtTenKH.getText().trim();
            String sdt = txtSDT.getText().trim();
            if (ho.isEmpty() || ten.isEmpty() || sdt.isEmpty() || sdt.length() < 9) {
                isSaving = false; 
                checkValid();
                return;
            }

            CustomerDTO kh = new CustomerDTO();
            kh.setHoKH(ho);
            kh.setTenKH(ten);
            kh.setSdt(sdt);
            try {
                String sTien = txtTongChiTieu.getText().replace(",", "").replace(".", "");
                kh.setTongChiTieu(sTien.isEmpty() ? 0 : Long.parseLong(sTien));
            } catch (Exception e) { kh.setTongChiTieu(0); }

            if (customerToEdit == null) bus.them(kh);
            else { kh.setMaKH(customerToEdit.getMaKH()); bus.sua(kh); }

            if (parentPanel != null) {
                parentPanel.showAll(); 
            }
            
            isSuccess = true; 
            
            dispose(); 

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi: " + e.getMessage());
            isSaving = false;
            checkValid();
        }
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
        txt.setPreferredSize(new Dimension(0, 40));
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