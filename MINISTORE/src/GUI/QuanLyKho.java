package GUI;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class QuanLyKho extends JPanel {

    private JTabbedPane tabbedPane;
    private NhapHang tabNhapHang;
    private PhieuNhap tabPhieuNhap;
    private final String userName;

    public QuanLyKho(String user) {
        this.userName = user;
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 40));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setPreferredSize(new Dimension(0, 120));
        
        JLabel lblTitle = new JLabel("HỆ THỐNG QUẢN LÝ KHO");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 16)); 
        tabbedPane.setBackground(Color.WHITE);
        
        tabNhapHang = new NhapHang(userName);
        tabPhieuNhap = new PhieuNhap();

        tabbedPane.addTab("  NHẬP HÀNG MỚI  ", null, tabNhapHang, "Tạo phiếu nhập kho từ nhà cung cấp");
        tabbedPane.addTab("  LỊCH SỬ PHIẾU NHẬP  ", null, tabPhieuNhap, "Tra cứu lịch sử nhập hàng");

        tabbedPane.setBorder(new EmptyBorder(0, 0, 0, 0));

        add(tabbedPane, BorderLayout.CENTER);
    }
}