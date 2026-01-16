package GUI;

import com.formdev.flatlaf.FlatLightLaf;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class ModeStaff extends JFrame {

    private final String userName;
    
    public static String ngayLamViec; 

    private JPanel pnlContent;
    private JPanel pnlMenu;
    private ArrayList<JPanel> menuButtons = new ArrayList<>();

    private final Color colorMenuBG = new Color(0, 123, 255);
    private final Color colorItemNormal = new Color(0, 123, 255);
    private final Color colorItemHover = new Color(0, 105, 217);
    private final Color colorItemSelected = Color.WHITE;
    
    private final Color colorTextNormal = Color.WHITE;
    private final Color colorTextSelected = new Color(0, 123, 255);

    public ModeStaff() {
        this("Staff", "2025-01-01");
    }

    public ModeStaff(String user) {
        this(user, new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date()));
    }

    public ModeStaff(String user, String date) {
        this.userName = user;
        ModeStaff.ngayLamViec = date; 
        
        initUI();
        
        if (!menuButtons.isEmpty()) {
            menuButtons.get(0).dispatchEvent(new MouseEvent(menuButtons.get(0), MouseEvent.MOUSE_PRESSED, System.currentTimeMillis(), 0, 10, 10, 1, false));
        }
    }

    private void initUI() {
        setTitle("HỆ THỐNG QUẢN LÝ - NV: " + userName.toUpperCase() + " | NGÀY: " + ngayLamViec);
        
        setExtendedState(JFrame.MAXIMIZED_BOTH); 
        setSize(1920, 1080);
        
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        pnlMenu = new JPanel();
        pnlMenu.setBackground(colorMenuBG);
        pnlMenu.setPreferredSize(new Dimension(350, 0)); 
        pnlMenu.setLayout(new BorderLayout());

        JPanel pnlLogo = new JPanel(new GridLayout(2, 1));
        pnlLogo.setBackground(colorMenuBG); 
        pnlLogo.setPreferredSize(new Dimension(350, 200)); 
        pnlLogo.setBorder(new EmptyBorder(30, 40, 30, 20));

        JLabel lblLogo = new JLabel("MINI STORE", JLabel.LEFT);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 45));
        lblLogo.setForeground(Color.WHITE);
        lblLogo.setIcon(new JLabel("🛒").getIcon()); 

        JLabel lblUser = new JLabel("Hi, " + userName, JLabel.LEFT);
        lblUser.setFont(new Font("Segoe UI", Font.ITALIC, 20));
        lblUser.setForeground(new Color(230, 230, 230));

        pnlLogo.add(lblLogo);
        pnlLogo.add(lblUser);
        pnlMenu.add(pnlLogo, BorderLayout.NORTH);

        JPanel pnlItems = new JPanel();
        pnlItems.setBackground(colorMenuBG);
        pnlItems.setLayout(new BoxLayout(pnlItems, BoxLayout.Y_AXIS));

        addMenuItem(pnlItems, "Bán Hàng", new Sales(userName));
        addMenuItem(pnlItems, "Hóa Đơn", new Bills());
        addMenuItem(pnlItems, "Khuyến Mãi", new Promotion());
        addMenuItem(pnlItems, "Sản Phẩm", new Product());
        addMenuItem(pnlItems, "Khách Hàng", new Customerform());
        
        addMenuItem(pnlItems, "Kho Hàng", new QuanLyKho(userName)); 
        
        addMenuItem(pnlItems, "Nhà Cung Cấp", new Supplier());

        pnlItems.add(Box.createVerticalStrut(50));
        addLogoutItem(pnlItems);

        pnlMenu.add(new JScrollPane(pnlItems, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER), BorderLayout.CENTER);

        pnlContent = new JPanel(new BorderLayout());
        pnlContent.setBackground(new Color(245, 246, 250)); 
        pnlContent.setBorder(new EmptyBorder(20, 20, 20, 20));

        add(pnlMenu, BorderLayout.WEST);
        add(pnlContent, BorderLayout.CENTER);
    }

    private void addMenuItem(JPanel parent, String name, JPanel panelInstance) {
        JPanel btn = new JPanel(new BorderLayout());
        btn.setMaximumSize(new Dimension(350, 80));
        btn.setBackground(colorItemNormal);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(0, 40, 0, 10)); 

        JLabel lbl = new JLabel(name);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbl.setForeground(colorTextNormal);
        btn.add(lbl, BorderLayout.CENTER);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                switchPage(panelInstance);
                setButtonActive(btn);
            }
            @Override
            public void mouseEntered(MouseEvent e) {
                if (btn.getBackground() != colorItemSelected) {
                    btn.setBackground(colorItemHover);
                }
            }
            @Override
            public void mouseExited(MouseEvent e) {
                if (btn.getBackground() != colorItemSelected) {
                    btn.setBackground(colorItemNormal);
                }
            }
        });

        menuButtons.add(btn);
        parent.add(btn);
    }

    private void addLogoutItem(JPanel parent) {
        JPanel btn = new JPanel(new BorderLayout());
        btn.setMaximumSize(new Dimension(350, 80)); 
        btn.setBackground(new Color(192, 57, 43));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(0, 40, 0, 10));

        JLabel lbl = new JLabel("Đăng Xuất");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lbl.setForeground(Color.WHITE);
        btn.add(lbl, BorderLayout.CENTER);

        btn.addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                int input = JOptionPane.showConfirmDialog(ModeStaff.this, "Bạn muốn đăng xuất?", "Xác nhận", JOptionPane.YES_NO_OPTION);
                if(input == JOptionPane.YES_OPTION){
                    new Login().setVisible(true);
                    dispose();
                }
            }
            @Override
            public void mouseEntered(MouseEvent e) { btn.setBackground(new Color(231, 76, 60)); }
            @Override
            public void mouseExited(MouseEvent e) { btn.setBackground(new Color(192, 57, 43)); }
        });
        parent.add(btn);
    }

    private void switchPage(JPanel panel) {
        pnlContent.removeAll();
        pnlContent.add(panel, BorderLayout.CENTER);
        pnlContent.revalidate();
        pnlContent.repaint();
    }

    private void setButtonActive(JPanel activeBtn) {
        for (JPanel btn : menuButtons) {
            btn.setBackground(colorItemNormal);
            for (Component c : btn.getComponents()) {
                if (c instanceof JLabel) c.setForeground(colorTextNormal);
            }
        }
        
        activeBtn.setBackground(colorItemSelected);
        for (Component c : activeBtn.getComponents()) {
            if (c instanceof JLabel) c.setForeground(colorTextSelected);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception ex) {
            ex.printStackTrace();
        }
        SwingUtilities.invokeLater(() -> new ModeStaff("Staff", "2025-01-01").setVisible(true));
    }
}