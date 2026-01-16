package GUI;

import BUS.EmployeeBUS;
import BUS.AccountBUS; 
import DTO.EmployeeDTO;
import DTO.AccountDTO; 
import org.mindrot.jbcrypt.BCrypt; 

import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

public class NhanVien_AddEdit extends JDialog {

    private final EmployeeBUS bus = new EmployeeBUS();
    private final AccountBUS accountBus = new AccountBUS(); 
    private final NhanVien parentPanel;
    private final EmployeeDTO nvToEdit;
    
    private JTextField txtHo, txtTen, txtSDT, txtDiaChi;
    private JRadioButton rbtnNam, rbtnNu;
    private ButtonGroup bgGioiTinh;
    
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    
    private JPanel btnLuu, btnHuy;
    private JLabel lblBtnLuu;

    public NhanVien_AddEdit(JFrame parent, NhanVien parentPanel, EmployeeDTO nvToEdit) {
        super(parent, true);
        this.parentPanel = parentPanel;
        this.nvToEdit = nvToEdit;
        initComponents();
        loadData();
        checkValid();
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(500, 850); 
        setLocationRelativeTo(getParent());
        setResizable(false);
        setLayout(new BorderLayout());
        getRootPane().setBorder(new LineBorder(new Color(0, 123, 255), 2));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(15, 0, 15, 0));
        
        JLabel lblTitle = new JLabel(nvToEdit == null ? "THÊM NHÂN VIÊN & TÀI KHOẢN" : "CẬP NHẬT THÔNG TIN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlInput = new JPanel(new GridBagLayout());
        pnlInput.setBackground(Color.WHITE);
        pnlInput.setBorder(new EmptyBorder(20, 40, 20, 40)); 
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 0, 5, 0); 
        gbc.weightx = 1.0;
        gbc.gridx = 0; 
        int row = 0;

        addInput(pnlInput, gbc, row++, "Họ đệm (*):", txtHo = createTextField());
        addInput(pnlInput, gbc, row++, "Tên (*):", txtTen = createTextField());

        gbc.gridy = row * 2; 
        JLabel lblGioiTinh = new JLabel("Giới Tính:");
        lblGioiTinh.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblGioiTinh.setForeground(new Color(100, 100, 100));
        pnlInput.add(lblGioiTinh, gbc);
        gbc.gridy = row * 2 + 1;
        JPanel pnlGender = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        pnlGender.setBackground(Color.WHITE);
        rbtnNam = new JRadioButton("Nam"); rbtnNam.setBackground(Color.WHITE); rbtnNam.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        rbtnNu = new JRadioButton("Nữ"); rbtnNu.setBackground(Color.WHITE); rbtnNu.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        bgGioiTinh = new ButtonGroup(); bgGioiTinh.add(rbtnNam); bgGioiTinh.add(rbtnNu);
        pnlGender.add(rbtnNam); pnlGender.add(rbtnNu);
        rbtnNam.setSelected(true);
        pnlInput.add(pnlGender, gbc);
        row++;

        addInput(pnlInput, gbc, row++, "Số Điện Thoại (*):", txtSDT = createTextField());
        txtSDT.addKeyListener(new KeyAdapter() { public void keyTyped(KeyEvent e) { if (!Character.isDigit(e.getKeyChar())) e.consume(); } });
        addInput(pnlInput, gbc, row++, "Địa Chỉ:", txtDiaChi = createTextField());

        gbc.gridy = row * 2;
        gbc.insets = new Insets(15, 0, 5, 0);
        JSeparator sep = new JSeparator();
        pnlInput.add(sep, gbc);
        row++;
        
        JLabel lblAccInfo = new JLabel("THÔNG TIN TÀI KHOẢN ĐĂNG NHẬP");
        lblAccInfo.setFont(new Font("Segoe UI", Font.BOLD | Font.ITALIC, 14));
        lblAccInfo.setForeground(new Color(0, 123, 255));
        gbc.gridy = row * 2;
        pnlInput.add(lblAccInfo, gbc);
        row++;
        gbc.insets = new Insets(5, 0, 5, 0); 

        txtUsername = createTextField();
        txtPassword = createPasswordField();
        
        if (nvToEdit != null) {
            txtUsername.setEditable(false);
            txtUsername.setBackground(new Color(240, 240, 240));
        }
        
        addInput(pnlInput, gbc, row++, "Tên đăng nhập (*):", txtUsername);
        
        String passLabel = (nvToEdit == null) ? "Mật khẩu (*):" : "Mật khẩu mới (Để trống nếu không đổi):";
        addInput(pnlInput, gbc, row++, passLabel, txtPassword);
        
        DocumentListener accListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkValid(); }
            public void removeUpdate(DocumentEvent e) { checkValid(); }
            public void changedUpdate(DocumentEvent e) { checkValid(); }
        };
        txtUsername.getDocument().addDocumentListener(accListener);
        txtPassword.getDocument().addDocumentListener(accListener);

        add(pnlInput, BorderLayout.CENTER);

        DocumentListener docListener = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { checkValid(); }
            public void removeUpdate(DocumentEvent e) { checkValid(); }
            public void changedUpdate(DocumentEvent e) { checkValid(); }
        };
        txtHo.getDocument().addDocumentListener(docListener);
        txtTen.getDocument().addDocumentListener(docListener);
        txtSDT.getDocument().addDocumentListener(docListener);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setBorder(new EmptyBorder(0, 0, 20, 0));

        btnLuu = new JPanel(new GridBagLayout());
        btnLuu.setPreferredSize(new Dimension(150, 45));
        btnLuu.setBackground(Color.GRAY);
        btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        lblBtnLuu = new JLabel(nvToEdit == null ? "THÊM MỚI" : "LƯU THAY ĐỔI");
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
        String ho = txtHo.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSDT.getText().trim();
        boolean isValid = !ho.isEmpty() && !ten.isEmpty() && !sdt.isEmpty() && sdt.length() >= 9;

        if (nvToEdit == null) {
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();
            if (user.isEmpty() || pass.isEmpty()) {
                isValid = false;
            }
        }
        else {
             String user = txtUsername.getText().trim();
             if (user.isEmpty()) isValid = false;
        }

        if (isValid) {
            btnLuu.setBackground(nvToEdit == null ? new Color(46, 204, 113) : new Color(52, 152, 219));
            btnLuu.setCursor(new Cursor(Cursor.HAND_CURSOR));
        } else {
            btnLuu.setBackground(Color.GRAY);
            btnLuu.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
        }
    }

    private void loadData() {
        if (nvToEdit != null) {
            txtHo.setText(nvToEdit.getHo());
            txtTen.setText(nvToEdit.getTen());
            txtSDT.setText(nvToEdit.getSDT());
            txtDiaChi.setText(nvToEdit.getDiaChi());
            if (nvToEdit.getGioiTinh().equalsIgnoreCase("Nam")) rbtnNam.setSelected(true);
            else rbtnNu.setSelected(true);
            
            txtUsername.setText(nvToEdit.getMaNV()); 
        }
    }

    private void xuLyLuu() {
        String ho = txtHo.getText().trim();
        String ten = txtTen.getText().trim();
        String sdt = txtSDT.getText().trim();
        if (ho.isEmpty() || ten.isEmpty() || sdt.isEmpty() || sdt.length() < 9) return;

        EmployeeDTO nv = new EmployeeDTO();
        nv.setHo(ho);
        nv.setTen(ten);
        nv.setSDT(sdt);
        nv.setDiaChi(txtDiaChi.getText().trim());
        nv.setGioiTinh(rbtnNam.isSelected() ? "Nam" : "Nữ");

        if (nvToEdit == null) {
            String user = txtUsername.getText().trim();
            String pass = new String(txtPassword.getPassword()).trim();
            
            bus.insertNV(nv);
            createManualAccount(user, pass); 
            
            JOptionPane.showMessageDialog(this, "Thêm nhân viên & Tài khoản thành công!");
        } else { 
            nv.setMaNV(nvToEdit.getMaNV()); 
            bus.updateNV(nv); 
            
            String newPass = new String(txtPassword.getPassword()).trim();
            if (!newPass.isEmpty()) {
                updatePassword(nvToEdit.getMaNV(), newPass);
            }
            
            JOptionPane.showMessageDialog(this, "Cập nhật thông tin thành công!");
        }

        parentPanel.showAll();
        dispose();
    }

    private void createManualAccount(String user, String pass) {
        try {
            String fullName = txtHo.getText().trim() + " " + txtTen.getText().trim();
            AccountDTO tk = new AccountDTO();
            tk.setUserName(user);
            tk.setFullName(fullName);
            tk.setEmail(user + "@ministore.com"); 
            tk.setRole("Nhân Viên");
            tk.setStatus(1);

            String salt = BCrypt.gensalt(12);
            String hashPass = BCrypt.hashpw(pass, salt);
            tk.setPassWord(hashPass);

            accountBus.insertAC(tk);
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi tạo tài khoản: " + e.getMessage());
        }
    }
    
    private void updatePassword(String username, String newPass) {
        try {
            AccountDTO acc = new AccountDTO();
            acc.setUserName(username);
            String salt = BCrypt.gensalt(12);
            String hashPass = BCrypt.hashpw(newPass, salt);
            acc.setPassWord(hashPass);
            
            accountBus.updateAC(acc); 
            
        } catch (Exception e) {
            e.printStackTrace();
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
    
    private JPasswordField createPasswordField() {
        JPasswordField txt = new JPasswordField();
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