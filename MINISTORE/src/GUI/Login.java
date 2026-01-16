package GUI;

import DAO.AccountDAO;
import DTO.AccountDTO;
import org.mindrot.jbcrypt.BCrypt;
import com.formdev.flatlaf.FlatLightLaf;

import java.awt.*;
import java.awt.event.*;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class Login extends JFrame {

    private JTextField txtUser;
    private JPasswordField txtPass;
    private JPanel btnLogin;
    
    public Login() {
        initComponents();
    }

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setUndecorated(true);
        setSize(400, 500);
        setLocationRelativeTo(null);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new LineBorder(new Color(0, 123, 255), 2));
        setContentPane(mainPanel);

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setPreferredSize(new Dimension(0, 100));
        pnlHeader.setBorder(new EmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("ĐĂNG NHẬP", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.CENTER);

        JLabel lblClose = new JLabel("X", JLabel.CENTER);
        lblClose.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblClose.setForeground(Color.WHITE);
        lblClose.setPreferredSize(new Dimension(30, 30));
        lblClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblClose.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { System.exit(0); }
            public void mouseEntered(MouseEvent e) { lblClose.setForeground(Color.RED); }
            public void mouseExited(MouseEvent e) { lblClose.setForeground(Color.WHITE); }
        });
        pnlHeader.add(lblClose, BorderLayout.EAST);

        mainPanel.add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlBody = new JPanel(null);
        pnlBody.setBackground(Color.WHITE);

        int x = 40, y = 40, w = 320, h = 45;

        JLabel lblUser = new JLabel("Tài khoản:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUser.setForeground(new Color(0, 123, 255));
        lblUser.setBounds(x, y, w, 30);
        pnlBody.add(lblUser);
        
        txtUser = createTextField();
        txtUser.setBounds(x, y + 30, w, h);
        pnlBody.add(txtUser);

        y += 90;
        JLabel lblPass = new JLabel("Mật khẩu:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPass.setForeground(new Color(0, 123, 255));
        lblPass.setBounds(x, y, w, 30);
        pnlBody.add(lblPass);
        
        txtPass = createPasswordField();
        txtPass.setBounds(x, y + 30, w, h);
        pnlBody.add(txtPass);

        y += 100;
        btnLogin = new JPanel(new GridBagLayout());
        btnLogin.setBackground(new Color(0, 123, 255));
        btnLogin.setBounds(x, y, w, 50);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel lblBtn = new JLabel("LOGIN");
        lblBtn.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblBtn.setForeground(Color.WHITE);
        btnLogin.add(lblBtn);
        
        btnLogin.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btnLogin.setBackground(new Color(0, 105, 217)); }
            public void mouseExited(MouseEvent e) { btnLogin.setBackground(new Color(0, 123, 255)); }
            public void mousePressed(MouseEvent e) { checkLogin(); }
        });
        pnlBody.add(btnLogin);

        JLabel lblFooter = new JLabel("Mini Store System", JLabel.CENTER);
        lblFooter.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblFooter.setForeground(Color.GRAY);
        lblFooter.setBounds(0, 360, 400, 20);
        pnlBody.add(lblFooter);

        mainPanel.add(pnlBody, BorderLayout.CENTER);

        KeyAdapter enterKey = new KeyAdapter() {
            public void keyPressed(KeyEvent e) { if(e.getKeyCode() == KeyEvent.VK_ENTER) checkLogin(); }
        };
        txtUser.addKeyListener(enterKey);
        txtPass.addKeyListener(enterKey);
    }

    private void checkLogin() {
        String usercheck = txtUser.getText().trim();
        String passcheck = new String(txtPass.getPassword()).trim();

        if (usercheck.isEmpty() || passcheck.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập đầy đủ thông tin!", "Thông báo", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            AccountDTO ac = AccountDAO.getInstance().selectById(usercheck);
            
            if (ac == null) {
                JOptionPane.showMessageDialog(this, "Tài khoản không tồn tại!", "Lỗi", JOptionPane.ERROR_MESSAGE);
            } else {
                if (BCrypt.checkpw(passcheck, ac.getPassWord())) {
                    if (ac.getStatus() == 1) {
                        
                        if ("Admin".equals(ac.getRole())) {
                            new narbar(ac.getFullName()).setVisible(true);
                            this.dispose();
                        } else {
                            this.setVisible(false); 
                            DialogChonNgay dialogDate = new DialogChonNgay(this);
                            dialogDate.setVisible(true); 
                            
                            String workDate = dialogDate.getSelectedDate();
                            if (workDate != null) {
                                new ModeStaff(ac.getFullName(), workDate).setVisible(true);
                                this.dispose();
                            } else {
                                this.setVisible(true);
                            }
                        }
                    } else {
                        JOptionPane.showMessageDialog(this, "Tài khoản đã bị khóa!", "Thông báo", JOptionPane.WARNING_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(this, "Sai mật khẩu!", "Lỗi", JOptionPane.ERROR_MESSAGE);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi kết nối: " + e.getMessage());
        }
    }

    private JTextField createTextField() {
        JTextField txt = new JTextField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txt.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), 
            new EmptyBorder(5, 10, 5, 10)
        ));
        return txt;
    }

    private JPasswordField createPasswordField() {
        JPasswordField txt = new JPasswordField();
        txt.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txt.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), 
            new EmptyBorder(5, 10, 5, 10)
        ));
        return txt;
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (UnsupportedLookAndFeelException ex) {
            Logger.getLogger(Login.class.getName()).log(Level.SEVERE, null, ex);
        }
        EventQueue.invokeLater(() -> {
            new Login().setVisible(true);
        });
    }
}