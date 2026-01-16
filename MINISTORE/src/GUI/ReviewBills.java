package GUI;

import BUS.DetailBillBUS;
import DTO.DetailBillDTO;
import com.formdev.flatlaf.FlatLightLaf;

import java.awt.*;
import java.text.DecimalFormat;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ReviewBills extends JFrame {

    private final int maHD;
    private final DetailBillBUS detailBus = new DetailBillBUS();
    private DefaultTableModel tableModel;
    private JLabel lblTongTien;

    // Constructor nhận Mã Hóa Đơn
    public ReviewBills(int maHD) {
        this.maHD = maHD;
        initComponents();
        loadData();
    }

    // Constructor mặc định
    public ReviewBills() {
        this(0);
    }

    private void initComponents() {
        setTitle("Chi Tiết Hóa Đơn #" + maHD);
        // Tăng kích thước cửa sổ lên 1000x800
        setSize(1000, 800); 
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        setContentPane(mainPanel);

        // --- HEADER ---
        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 25)); // Tăng khoảng cách
        pnlHeader.setBackground(new Color(0, 123, 255)); 
        pnlHeader.setPreferredSize(new Dimension(0, 100)); // Tăng chiều cao header
        
        JLabel lblTitle = new JLabel("CHI TIẾT HÓA ĐƠN " + (maHD != 0 ? "#" + maHD : ""));
        // Tăng font tiêu đề
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32)); 
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        
        mainPanel.add(pnlHeader, BorderLayout.NORTH);

        // --- BODY (TABLE) ---
        JPanel pnlBody = new JPanel(new BorderLayout());
        pnlBody.setBackground(Color.WHITE);
        pnlBody.setBorder(new EmptyBorder(20, 20, 20, 20)); // Tăng padding

        String[] headers = {"Mã SP", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        tableModel = new DefaultTableModel(headers, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        
        JTable table = new JTable(tableModel);
        // Tăng chiều cao hàng
        table.setRowHeight(45); 
        // Tăng font chữ trong bảng
        table.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        
        // Căn giữa
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++){
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }

        pnlBody.add(new JScrollPane(table), BorderLayout.CENTER);
        mainPanel.add(pnlBody, BorderLayout.CENTER);

        // --- FOOTER (TOTAL) ---
        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.RIGHT, 30, 25)); // Tăng khoảng cách
        pnlFooter.setBackground(Color.WHITE);
        pnlFooter.setPreferredSize(new Dimension(0, 100)); // Tăng chiều cao footer
        pnlFooter.setBorder(new MatteBorder(2, 0, 0, 0, new Color(220, 220, 220)));

        JLabel lblText = new JLabel("Tổng Cộng:");
        // Tăng font label tổng cộng
        lblText.setFont(new Font("Segoe UI", Font.BOLD, 24)); 
        
        lblTongTien = new JLabel("0 VND");
        // Tăng font số tiền
        lblTongTien.setFont(new Font("Segoe UI", Font.BOLD, 28)); 
        lblTongTien.setForeground(new Color(231, 76, 60)); 

        pnlFooter.add(lblText);
        pnlFooter.add(lblTongTien);
        
        mainPanel.add(pnlFooter, BorderLayout.SOUTH);
    }

    private void loadData() {
        if (maHD == 0) return;

        detailBus.docCTHD(maHD); 
        
        tableModel.setRowCount(0);
        DecimalFormat df = new DecimalFormat("#,###");
        long total = 0;

        if (detailBus.dscthd != null) {
            for (DetailBillDTO dt : detailBus.dscthd) {
                if (dt.getMaHD() == maHD) {
                    tableModel.addRow(new Object[]{
                        dt.getMaSP(),
                        dt.getSoLuong(),
                        df.format(dt.getDonGia()),
                        df.format(dt.getThanhTien())
                    });
                    total += dt.getThanhTien();
                }
            }
        }
        lblTongTien.setText(df.format(total) + " VND");
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
        } catch (Exception e) {}
        
        java.awt.EventQueue.invokeLater(() -> {
            new ReviewBills().setVisible(true); 
        });
    }
}