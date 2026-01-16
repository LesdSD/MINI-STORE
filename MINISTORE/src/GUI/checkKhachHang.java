package GUI;

import BUS.BillBUS;
import BUS.CustomerBUS;
import DAO.BillDAO;
import DTO.BillDTO;
import DTO.CustomerDTO;
import java.awt.*;
import java.awt.event.*;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class checkKhachHang extends JFrame {

    private final int MAHD;
    private final CustomerBUS customerBus = new CustomerBUS();
    private CustomerDTO currentCustomer = null; 
    
    public boolean isConfirmed = false; 

    private JTextField txtSDT;
    private JLabel lblTenKH, lblHangThanhVien, lblAddCustomer;
    private JPanel btnCheck, btnConfirm, btnHuy; 

    public checkKhachHang(int maHD) {
        this.MAHD = maHD;
        initComponents();
    }

    private void initComponents() {
        setTitle("Khách Hàng Thân Thiết");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setUndecorated(true);
        setSize(550, 600);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(null);
        mainPanel.setBackground(Color.WHITE);
        mainPanel.setBorder(new LineBorder(new Color(0, 123, 255), 2)); 
        setContentPane(mainPanel);

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBounds(0, 0, 550, 70);
        JLabel lblTitle = new JLabel("KHÁCH HÀNG THÂN THIẾT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        mainPanel.add(pnlHeader);

        int x = 40, w = 470, y = 100;

        JLabel lblInput = new JLabel("Nhập Số điện thoại:");
        lblInput.setFont(new Font("Segoe UI", Font.BOLD, 18)); 
        lblInput.setBounds(x, y, w, 30);
        mainPanel.add(lblInput);

        txtSDT = new JTextField();
        txtSDT.setFont(new Font("Segoe UI", Font.BOLD, 20)); 
        txtSDT.setBounds(x, y + 35, 340, 50); 
        txtSDT.setBorder(BorderFactory.createCompoundBorder(new LineBorder(new Color(200, 200, 200)), new EmptyBorder(0, 10, 0, 10)));
        txtSDT.addActionListener(e -> checkCustomer()); 
        mainPanel.add(txtSDT);

        btnCheck = createButton("Tìm", new Color(52, 73, 94));
        btnCheck.setBounds(x + 350, y + 35, 120, 50); 
        btnCheck.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { checkCustomer(); } });
        mainPanel.add(btnCheck);

        y += 110;
        JPanel pnlInfo = new JPanel(new GridLayout(2, 1, 10, 10)); 
        pnlInfo.setBackground(new Color(245, 246, 250)); 
        pnlInfo.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20)); 
        pnlInfo.setBounds(x, y, w, 100);

        lblTenKH = new JLabel("Tên: (Chưa xác định)");
        lblTenKH.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        
        lblHangThanhVien = new JLabel("Hạng: ---");
        lblHangThanhVien.setFont(new Font("Segoe UI", Font.BOLD, 18)); 
        lblHangThanhVien.setForeground(new Color(230, 126, 34)); 

        pnlInfo.add(lblTenKH);
        pnlInfo.add(lblHangThanhVien);
        mainPanel.add(pnlInfo);

        y += 120;
        lblAddCustomer = new JLabel("<html><u>Khách mới? Đăng ký ngay</u></html>", JLabel.CENTER);
        lblAddCustomer.setFont(new Font("Segoe UI", Font.ITALIC, 16)); 
        lblAddCustomer.setForeground(new Color(0, 123, 255));
        lblAddCustomer.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblAddCustomer.setBounds(0, y, 550, 30); 
        
        lblAddCustomer.addMouseListener(new MouseAdapter() { 
            public void mousePressed(MouseEvent e) { 
                Customer_AddEdit dialog = new Customer_AddEdit(checkKhachHang.this, null, null);
                
                dialog.addWindowListener(new WindowAdapter() {
                    @Override
                    public void windowClosed(WindowEvent e) {
                        if (dialog.isSuccess) {
                            autoSelectNewestCustomer();
                        }
                    }
                });
                dialog.setVisible(true);
            } 
        });
        mainPanel.add(lblAddCustomer);

        int btnW = 280, btnX = (550 - btnW) / 2;
        y += 50;
        btnConfirm = createButton("XÁC NHẬN & TIẾP TỤC", new Color(0, 123, 255));
        btnConfirm.setBounds(btnX, y, btnW, 55); 
        btnConfirm.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { confirmAndExport(); } });
        mainPanel.add(btnConfirm);

        y += 70;
        btnHuy = createButton("HỦY BỎ (ESC)", new Color(149, 165, 166));
        btnHuy.setBounds(btnX, y, btnW, 55); 
        btnHuy.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { cancelAndReset(); } });
        mainPanel.add(btnHuy);
        
        getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "cancel");
        getRootPane().getActionMap().put("cancel", new AbstractAction() { public void actionPerformed(ActionEvent e) { cancelAndReset(); } });
    }

    private void cancelAndReset() {
        BillBUS bus = new BillBUS();
        BillDTO bill = BillDAO.getInstance().selectById(MAHD);
        if (bill != null) {
            try {
                bill.setMaKH("KhachLe"); 
                bus.updateHD(bill);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        isConfirmed = false;
        dispose();
    }

    private void autoSelectNewestCustomer() {
        customerBus.docDSKH(); 
        if (customerBus.dskh != null && !customerBus.dskh.isEmpty()) {
            CustomerDTO newest = customerBus.dskh.get(customerBus.dskh.size() - 1);
            txtSDT.setText(newest.getSdt());
            checkCustomer();
            
            if (currentCustomer != null) {
                javax.swing.Timer timer = new javax.swing.Timer(500, ev -> confirmAndExport());
                timer.setRepeats(false);
                timer.start();
            }
        }
    }

    private void checkCustomer() {
        String sdt = txtSDT.getText().trim();
        if (sdt.isEmpty()) return;

        currentCustomer = customerBus.timKiemTheoSDT(sdt);

        if (currentCustomer != null) {
            lblTenKH.setText("Tên: " + currentCustomer.getHoKH() + " " + currentCustomer.getTenKH());
            String hang = currentCustomer.getLoaiKH(); 
            long chiTieu = currentCustomer.getTongChiTieu();
            lblHangThanhVien.setText("Hạng: " + hang + " (" + new DecimalFormat("#,###").format(chiTieu) + "đ)");
        } else {
            lblTenKH.setText("Tên: Không tìm thấy!");
            lblHangThanhVien.setText("Hạng: ---");
            JOptionPane.showMessageDialog(this, "Số điện thoại chưa đăng ký!");
        }
    }

    private void confirmAndExport() {
        BillDTO bill = BillDAO.getInstance().selectById(MAHD);
        if (bill == null) {
            this.dispose();
            return;
        }

        BillBUS bus = new BillBUS();
        try {
            if (currentCustomer != null) {
                bill.setMaKH(currentCustomer.getMaKH());
            } else {
                bill.setMaKH("KhachLe"); 
            }
            bus.updateHD(bill);
        } catch (Exception e) {
            System.err.println("Lỗi cập nhật: " + e.getMessage());
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi cập nhật khách hàng: " + e.getMessage());
            return; 
        }
        
        isConfirmed = true; 
        this.dispose(); 
    }

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18)); 
        lbl.setForeground(Color.WHITE);
        btn.add(lbl);
        return btn;
    }
}