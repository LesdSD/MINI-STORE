package GUI;

import BUS.BillBUS;
import BUS.CustomerBUS;
import BUS.PromotionBUS;
import DTO.CustomerDTO;
import DTO.DetailBillDTO;
import DTO.PromotionDTO;

import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class DialogThanhToan extends JDialog {

    private boolean isConfirmed = false;
    
    private final long tongTienHang; 
    private long tienGiamHangTV = 0;
    private long tienGiamKM = 0;     
    private long tongTienGiam = 0;   
    private long tongPhaiTra = 0;    
    
    private long tienMat = 0;
    private long tienCK = 0;
    private long tienThoi = 0;
    
    private PromotionDTO selectedKM = null;

    private final PromotionBUS promoBus = new PromotionBUS();
    private final BillBUS billBus = new BillBUS();
    private final CustomerBUS customerBus = new CustomerBUS();
    private final CustomerDTO khachHang;
    private final ArrayList<DetailBillDTO> gioHang;

    private JTextField txtTienMat, txtTienCK;
    private JLabel lblTongTienHang, lblGiamHang, lblGiamKM, lblTongPhaiTra, lblTienThoi, lblTrangThai;
    private JComboBox<PromotionDTO> cbKhuyenMai;
    private JButton btnXacNhan, btnHuy;
    private final DecimalFormat df = new DecimalFormat("#,###");

    public DialogThanhToan(JFrame parent, long tongTienHang, CustomerDTO khachHang, ArrayList<DetailBillDTO> gioHang) {
        super(parent, "Thanh Toán", true);
        this.tongTienHang = tongTienHang;
        this.khachHang = khachHang;
        this.gioHang = gioHang;
        
        tinhGiamGiaHangThanhVien();
        
        initComponents();
        loadKhuyenMai(); 
        tinhToanLai();   
    }
    
    private void tinhGiamGiaHangThanhVien() {
        if (khachHang != null) {
            int phanTram = customerBus.getPhanTramGiamGia(khachHang.getLoaiKH());
            this.tienGiamHangTV = (tongTienHang * phanTram) / 100;
        } else {
            this.tienGiamHangTV = 0;
        }
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(600, 800);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new LineBorder(new Color(0, 123, 255), 2));
        setContentPane(mainPanel);

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        JLabel lblTitle = new JLabel("THANH TOÁN ĐƠN HÀNG");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        mainPanel.add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlCenter = new JPanel(new GridBagLayout());
        pnlCenter.setBackground(Color.WHITE);
        pnlCenter.setBorder(new EmptyBorder(10, 30, 10, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0);
        gbc.weightx = 1.0;

        addLabel(pnlCenter, gbc, 0, "Chọn Chương Trình Khuyến Mãi:");
        cbKhuyenMai = new JComboBox<>();
        cbKhuyenMai.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        cbKhuyenMai.setPreferredSize(new Dimension(0, 40));
        cbKhuyenMai.setBackground(Color.WHITE);
        cbKhuyenMai.addActionListener(e -> tinhToanLai()); 
        gbc.gridy = 1;
        pnlCenter.add(cbKhuyenMai, gbc);

        JPanel pnlInfo = new JPanel(new GridLayout(4, 2, 10, 5));
        pnlInfo.setBackground(new Color(245, 248, 250)); 
        pnlInfo.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        pnlInfo.add(createLabel("Tổng tiền hàng:", Font.PLAIN, 16, Color.DARK_GRAY));
        lblTongTienHang = createLabel(df.format(tongTienHang) + " VNĐ", Font.BOLD, 16, Color.DARK_GRAY);
        lblTongTienHang.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlInfo.add(lblTongTienHang);
        
        String hang = (khachHang != null) ? khachHang.getLoaiKH() : "Khách lẻ";
        pnlInfo.add(createLabel("Giảm hạng (" + hang + "):", Font.PLAIN, 16, new Color(230, 126, 34)));
        lblGiamHang = createLabel("-" + df.format(tienGiamHangTV) + " VNĐ", Font.BOLD, 16, new Color(230, 126, 34));
        lblGiamHang.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlInfo.add(lblGiamHang);

        pnlInfo.add(createLabel("Voucher / KM:", Font.PLAIN, 16, new Color(39, 174, 96)));
        lblGiamKM = createLabel("0 VNĐ", Font.BOLD, 16, new Color(39, 174, 96));
        lblGiamKM.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlInfo.add(lblGiamKM);
        
        pnlInfo.add(createLabel("KHÁCH CẦN TRẢ:", Font.BOLD, 18, Color.RED));
        lblTongPhaiTra = createLabel(df.format(tongTienHang) + " VNĐ", Font.BOLD, 26, Color.RED);
        lblTongPhaiTra.setHorizontalAlignment(SwingConstants.RIGHT);
        pnlInfo.add(lblTongPhaiTra);

        gbc.gridy = 2;
        gbc.insets = new Insets(15, 0, 15, 0); 
        pnlCenter.add(pnlInfo, gbc);
        gbc.insets = new Insets(5, 0, 5, 0); 

        addLabel(pnlCenter, gbc, 3, "Tiền mặt (Cash):");
        txtTienMat = createMoneyField();
        setupMoneyPlaceholder(txtTienMat);
        txtTienMat.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { tinhTienThoi(); } });
        gbc.gridy = 4;
        pnlCenter.add(txtTienMat, gbc);

        addLabel(pnlCenter, gbc, 5, "Chuyển khoản (Banking):");
        txtTienCK = createMoneyField();
        setupMoneyPlaceholder(txtTienCK);
        txtTienCK.addKeyListener(new KeyAdapter() { public void keyReleased(KeyEvent e) { tinhTienThoi(); } });
        gbc.gridy = 6;
        pnlCenter.add(txtTienCK, gbc);

        gbc.gridy = 7;
        gbc.insets = new Insets(15, 0, 15, 0);
        pnlCenter.add(new JSeparator(), gbc);
        gbc.insets = new Insets(5, 0, 5, 0);

        JPanel pnlThoi = new JPanel(new BorderLayout());
        pnlThoi.setBackground(Color.WHITE);
        JLabel lblTieuDeThoi = new JLabel("TIỀN THỐI LẠI (Dư):", JLabel.LEFT);
        lblTieuDeThoi.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTieuDeThoi.setForeground(Color.GRAY);
        
        lblTienThoi = new JLabel("0 VNĐ", JLabel.RIGHT);
        lblTienThoi.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTienThoi.setForeground(new Color(39, 174, 96));
        
        pnlThoi.add(lblTieuDeThoi, BorderLayout.WEST);
        pnlThoi.add(lblTienThoi, BorderLayout.CENTER);
        
        gbc.gridy = 8;
        pnlCenter.add(pnlThoi, gbc);

        lblTrangThai = new JLabel("...", JLabel.CENTER);
        lblTrangThai.setFont(new Font("Segoe UI", Font.ITALIC, 16));
        lblTrangThai.setForeground(Color.RED);
        gbc.gridy = 9;
        gbc.insets = new Insets(10, 0, 0, 0);
        pnlCenter.add(lblTrangThai, gbc);

        mainPanel.add(pnlCenter, BorderLayout.CENTER);

        JPanel pnlBottom = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlBottom.setBackground(Color.WHITE);
        
        btnXacNhan = createButton("HOÀN TẤT (F10)", new Color(0, 123, 255));
        btnXacNhan.addActionListener(e -> confirmPayment());
        
        btnHuy = createButton("HỦY BỎ (ESC)", new Color(149, 165, 166));
        btnHuy.addActionListener(e -> dispose());
        
        pnlBottom.add(btnXacNhan);
        pnlBottom.add(btnHuy);
        mainPanel.add(pnlBottom, BorderLayout.SOUTH);
        
        setupKeyBindings();
    }

    private void loadKhuyenMai() {
        cbKhuyenMai.removeAllItems();
        PromotionDTO noPromo = new PromotionDTO();
        noPromo.setChuongTrinh("Không áp dụng khuyến mãi thêm");
        noPromo.setMaKM(null); 
        noPromo.setPhanTram(0);
        cbKhuyenMai.addItem(noPromo);
        
        ArrayList<PromotionDTO> validPromos = promoBus.filterApplicablePromotions(tongTienHang, khachHang, gioHang);
        for (PromotionDTO km : validPromos) {
            cbKhuyenMai.addItem(km); 
        }
        
        cbKhuyenMai.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof PromotionDTO) {
                    PromotionDTO km = (PromotionDTO) value;
                    if (km.getMaKM() == null) {
                        setText(km.getChuongTrinh());
                    } else {
                        String text = km.getChuongTrinh() + " (Giảm " + km.getPhanTram() + "%";
                        if (km.getGiamToiDa() > 0) {
                            text += ", Max " + df.format(km.getGiamToiDa()) + "đ";
                        }
                        text += ")";
                        setText(text);
                    }
                }
                return this;
            }
        });
    }

    private void tinhToanLai() {
        selectedKM = (PromotionDTO) cbKhuyenMai.getSelectedItem();
        this.tienGiamKM = billBus.tinhTienGiam(selectedKM, tongTienHang);
        
        this.tongTienGiam = this.tienGiamHangTV + this.tienGiamKM;
        
        this.tongPhaiTra = tongTienHang - tongTienGiam;
        if (tongPhaiTra < 0) tongPhaiTra = 0;

        lblGiamHang.setText("-" + df.format(tienGiamHangTV) + " VNĐ");
        lblGiamKM.setText("-" + df.format(tienGiamKM) + " VNĐ");
        lblTongPhaiTra.setText(df.format(tongPhaiTra) + " VNĐ");
        
        tinhTienThoi();
    }

    private void tinhTienThoi() {
        try {
            String sMat = txtTienMat.getText().replace(",", "").replace(".", "").trim();
            String sCK = txtTienCK.getText().replace(",", "").replace(".", "").trim();
            
            if (txtTienMat.getForeground().equals(Color.GRAY) || sMat.isEmpty()) sMat = "0";
            if (txtTienCK.getForeground().equals(Color.GRAY) || sCK.isEmpty()) sCK = "0";

            this.tienMat = Long.parseLong(sMat);
            this.tienCK = Long.parseLong(sCK);

            long tongDaDua = tienMat + tienCK;
            this.tienThoi = tongDaDua - tongPhaiTra; 

            lblTienThoi.setText(df.format(tienThoi) + " VNĐ");

            if (tienThoi < 0) {
                lblTienThoi.setForeground(Color.RED);
                lblTrangThai.setText("Khách đưa thiếu: " + df.format(Math.abs(tienThoi)) + " VNĐ");
                btnXacNhan.setEnabled(false);
                btnXacNhan.setBackground(Color.GRAY);
            } else {
                lblTienThoi.setForeground(new Color(39, 174, 96));
                lblTrangThai.setText("Đủ điều kiện thanh toán");
                lblTrangThai.setForeground(new Color(39, 174, 96));
                btnXacNhan.setEnabled(true);
                btnXacNhan.setBackground(new Color(0, 123, 255));
            }
        } catch (NumberFormatException ex) {
            lblTrangThai.setText("Số tiền nhập không hợp lệ!");
        }
    }

    private void confirmPayment() {
        if (tienThoi < 0) {
            JOptionPane.showMessageDialog(this, "Khách chưa trả đủ tiền!");
            return;
        }
        this.isConfirmed = true;
        this.dispose();
    }

    public boolean isConfirmed() { return isConfirmed; }
    public long getTienMat() { return tienMat; }
    public long getTienCK() { return tienCK; }
    public long getTongPhaiTra() { return tongPhaiTra; } 
    public long getTienGiam() { return tongTienGiam; }
    public String getMaKM() { return (selectedKM != null) ? selectedKM.getMaKM() : null; }

    private void setupMoneyPlaceholder(JTextField txt) {
        txt.setText("0");
        txt.setForeground(Color.GRAY); 
        txt.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override
            public void focusGained(java.awt.event.FocusEvent evt) {
                if (txt.getText().equals("0")) { txt.setText(""); txt.setForeground(Color.BLACK); }
            }
            @Override
            public void focusLost(java.awt.event.FocusEvent evt) {
                if (txt.getText().trim().isEmpty()) { txt.setText("0"); txt.setForeground(Color.GRAY); }
                tinhTienThoi();
            }
        });
    }
    
    private void setupKeyBindings() {
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_F10, 0), "confirm");
        getRootPane().getActionMap().put("confirm", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { confirmPayment(); }
        });
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() {
            public void actionPerformed(java.awt.event.ActionEvent e) { dispose(); }
        });
    }

    private void addLabel(JPanel p, GridBagConstraints gbc, int row, String text) {
        gbc.gridy = row;
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        l.setForeground(Color.BLACK);
        p.add(l, gbc);
    }
    
    private JLabel createLabel(String text, int style, int size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Segoe UI", style, size));
        l.setForeground(color);
        return l;
    }

    private JTextField createMoneyField() {
        JTextField t = new JTextField();
        t.setFont(new Font("Segoe UI", Font.BOLD, 22));
        t.setHorizontalAlignment(JTextField.RIGHT);
        t.setPreferredSize(new Dimension(0, 45));
        t.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200), 2),
            new EmptyBorder(5, 10, 5, 10)
        ));
        return t;
    }

    private JButton createButton(String text, Color bg) {
        JButton b = new JButton(text);
        b.setFont(new Font("Segoe UI", Font.BOLD, 16));
        b.setForeground(Color.WHITE);
        b.setBackground(bg);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setPreferredSize(new Dimension(180, 50));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }
}