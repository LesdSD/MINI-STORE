package GUI;

import BUS.PromotionBUS;
import BUS.ProductBUS; 
import DTO.PromotionDTO;
import java.awt.*;
import java.awt.event.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class Promotion_AddEdit extends JDialog {

    private final PromotionBUS bus = new PromotionBUS();
    private final ProductBUS productBus = new ProductBUS();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd");
    
    private final Promotion parentPanel;
    private final PromotionDTO kmToEdit;
    
    private JTextField txtMaKM, txtTenCT, txtPhanTram, txtGiamToiDa, txtDonToiThieu, txtNgayBD, txtNgayKT, txtDieuKienCombo;
    private JComboBox<String> cbTinhTrang, cbHangKH, cbLoaiSP;
    private JPanel btnLuu, btnHuy;
    private JLabel lblBtnLuu;

    public Promotion_AddEdit(JFrame parent, Promotion parentPanel, PromotionDTO kmToEdit) {
        super(parent, true);
        this.parentPanel = parentPanel;
        this.kmToEdit = kmToEdit;
        initComponents();
        loadData();
        checkValid();
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(850, 850);
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());

        getRootPane().setBorder(new LineBorder(new Color(0, 123, 255), 2));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        
        JLabel lblTitle = new JLabel(kmToEdit == null ? "THÊM KHUYẾN MÃI" : "CHỈNH SỬA KHUYẾN MÃI");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setBorder(new EmptyBorder(10, 20, 10, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 0.5;

        addInputItem(pnlInput, gbc, 0, 0, "Mã Khuyến Mãi (*):", txtMaKM = createTextField());
        if (kmToEdit != null) {
            txtMaKM.setEditable(false);
            txtMaKM.setBackground(new Color(240, 240, 240));
        }
        addInputItem(pnlInput, gbc, 0, 1, "Tên Chương Trình (*):", txtTenCT = createTextField());

        addInputItem(pnlInput, gbc, 1, 0, "% Giảm Giá (Số):", txtPhanTram = createTextField());
        txtPhanTram.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); }
        });
        
        addInputItem(pnlInput, gbc, 1, 1, "Giảm Tối Đa (VNĐ):", txtGiamToiDa = createTextField());
        txtGiamToiDa.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); }
        });

        addInputItem(pnlInput, gbc, 2, 0, "Đơn Tối Thiểu (VNĐ):", txtDonToiThieu = createTextField());
        txtDonToiThieu.addKeyListener(new KeyAdapter() {
            public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); }
        });

        cbTinhTrang = createComboBox(new String[]{"Đang diễn ra", "Tạm ngưng", "Kết thúc"});
        addInputItem(pnlInput, gbc, 2, 1, "Tình Trạng:", cbTinhTrang);

        addInputItem(pnlInput, gbc, 3, 0, "Ngày Bắt Đầu (yyyy-MM-dd):", txtNgayBD = createTextField());
        addInputItem(pnlInput, gbc, 3, 1, "Ngày Kết Thúc (yyyy-MM-dd):", txtNgayKT = createTextField());

        String[] hangKH = {"TẤT CẢ", "THÀNH VIÊN", "BẠC", "VÀNG", "KIM CƯƠNG"}; 
        cbHangKH = createComboBox(hangKH);
        addInputItem(pnlInput, gbc, 4, 0, "Đối Tượng Áp Dụng:", cbHangKH);

        String[] loaiSP;
        try { loaiSP = productBus.getDSLoai(); } catch (Exception e) { loaiSP = new String[]{"TẤT CẢ", "LỖI KẾT NỐI SP"}; }
        cbLoaiSP = createComboBox(loaiSP);
        addInputItem(pnlInput, gbc, 4, 1, "Loại Sản Phẩm Áp Dụng:", cbLoaiSP);

        txtDieuKienCombo = createTextField();
        addInputItem(pnlInput, gbc, 5, 0, "Mua Kèm (Ví dụ: SP001+SP002):", txtDieuKienCombo);

        add(pnlInput, BorderLayout.CENTER);

        DocumentListener docListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkValid(); }
            public void removeUpdate(DocumentEvent e) { checkValid(); }
            public void changedUpdate(DocumentEvent e) { checkValid(); }
        };
        txtMaKM.getDocument().addDocumentListener(docListener);
        txtTenCT.getDocument().addDocumentListener(docListener);
        txtPhanTram.getDocument().addDocumentListener(docListener);
        txtNgayBD.getDocument().addDocumentListener(docListener);
        txtNgayKT.getDocument().addDocumentListener(docListener);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new EmptyBorder(0, 0, 20, 0));

        btnLuu = new JPanel(new GridBagLayout());
        btnLuu.setPreferredSize(new Dimension(180, 50));
        btnLuu.setBackground(Color.GRAY);
        btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        
        lblBtnLuu = new JLabel(kmToEdit == null ? "THÊM MỚI" : "LƯU THAY ĐỔI");
        lblBtnLuu.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblBtnLuu.setForeground(Color.WHITE);
        btnLuu.add(lblBtnLuu);
        
        btnLuu.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) {
                Color bg = btnLuu.getBackground();
                if (bg.equals(new Color(46, 204, 113)) || bg.equals(new Color(52, 152, 219))) {
                    xuLyLuu();
                }
            }
        });

        btnHuy = createButton("HỦY BỎ", new Color(149, 165, 166));
        btnHuy.setPreferredSize(new Dimension(150, 50));
        btnHuy.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { dispose(); } });

        pnlFooter.add(btnLuu); pnlFooter.add(btnHuy);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private void checkValid() {
        String ma = txtMaKM.getText().trim();
        String ten = txtTenCT.getText().trim();
        String pt = txtPhanTram.getText().trim();
        String bd = txtNgayBD.getText().trim();
        String kt = txtNgayKT.getText().trim();

        boolean isValid = !ma.isEmpty() && !ten.isEmpty() && !pt.isEmpty() && !bd.isEmpty() && !kt.isEmpty();

        if (isValid) {
            btnLuu.setBackground(kmToEdit == null ? new Color(46, 204, 113) : new Color(52, 152, 219));
            btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            btnLuu.setBackground(Color.GRAY);
            btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }

    private void loadData() {
        if (kmToEdit != null) {
            txtMaKM.setText(kmToEdit.getMaKM());
            txtTenCT.setText(kmToEdit.getChuongTrinh());
            txtPhanTram.setText(String.valueOf(kmToEdit.getPhanTram()));
            txtGiamToiDa.setText(String.valueOf(kmToEdit.getGiamToiDa()));
            txtDonToiThieu.setText(String.valueOf(kmToEdit.getDieuKien()));
            txtNgayBD.setText(dateFormat.format(kmToEdit.getNgayBD()));
            txtNgayKT.setText(dateFormat.format(kmToEdit.getNgayKT()));
            cbTinhTrang.setSelectedItem(kmToEdit.getTinhTrang());
            
            if (kmToEdit.getDieuKienDoiTuong() != null) cbHangKH.setSelectedItem(kmToEdit.getDieuKienDoiTuong());
            if (kmToEdit.getDieuKienSanPham() != null) cbLoaiSP.setSelectedItem(kmToEdit.getDieuKienSanPham());
            if (kmToEdit.getDieuKienCombo() != null) txtDieuKienCombo.setText(kmToEdit.getDieuKienCombo());
        } else {
            txtPhanTram.setText("0"); txtGiamToiDa.setText("0"); txtDonToiThieu.setText("0"); txtDieuKienCombo.setText("NONE");
        }
    }

    private void xuLyLuu() {
        if (txtMaKM.getText().trim().isEmpty() || txtTenCT.getText().trim().isEmpty()) return;

        PromotionDTO km = kmToEdit != null ? kmToEdit : new PromotionDTO();
        km.setMaKM(txtMaKM.getText());
        km.setChuongTrinh(txtTenCT.getText());
        
        try {
            km.setPhanTram(Integer.parseInt(txtPhanTram.getText()));
            km.setGiamToiDa(Long.parseLong(txtGiamToiDa.getText()));
            km.setDieuKien(Long.parseLong(txtDonToiThieu.getText()));
            km.setNgayBD(dateFormat.parse(txtNgayBD.getText()));
            km.setNgayKT(dateFormat.parse(txtNgayKT.getText()));
        } catch (NumberFormatException | ParseException e) {
            JOptionPane.showMessageDialog(this, "Lỗi định dạng số hoặc ngày (yyyy-MM-dd)!");
            return;
        }

        km.setDieuKienDoiTuong(cbHangKH.getSelectedItem().toString());
        km.setDieuKienSanPham(cbLoaiSP.getSelectedItem().toString().toUpperCase()); 
        String combo = txtDieuKienCombo.getText().trim();
        km.setDieuKienCombo(combo.isEmpty() ? "NONE" : combo.toUpperCase()); 
        km.setTinhTrang(cbTinhTrang.getSelectedItem().toString());

        boolean success;
        if (kmToEdit == null) {
            if (!bus.checkMaKM(km.getMaKM())) { JOptionPane.showMessageDialog(this, "Mã KM đã tồn tại!"); return; }
            success = bus.insertKM(km);
        } else {
            success = bus.updateKM(km);
        }

        if (success) {
            parentPanel.showAll();
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Thất bại! Vui lòng kiểm tra lại.");
        }
    }

    private void addInputItem(JPanel p, GridBagConstraints gbc, int row, int col, String label, Component cmp) {
        gbc.gridx = col;
        gbc.gridy = row * 2;
        gbc.insets = new Insets(10, 30, 10, 30); 
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18)); 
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
    
    private JComboBox<String> createComboBox(String[] items) {
        JComboBox<String> cb = new JComboBox<>(items);
        cb.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        cb.setBackground(Color.WHITE);
        cb.setPreferredSize(new Dimension(0, 45));
        return cb;
    }

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Color.WHITE);
        btn.add(lbl);
        return btn;
    }
}