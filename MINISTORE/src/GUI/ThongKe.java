package GUI;

import BUS.BillBUS;
import BUS.DetailBillBUS;
import BUS.DetailSupplierBUS;
import BUS.ProductBUS;
import BUS.ReceiptBUS;
import DTO.BillDTO;
import DTO.ReceiptDTO;
import DTO.TopProductDTO;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;

import java.awt.*;
import java.text.DecimalFormat;
import java.util.ArrayList;
import java.util.Calendar;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class ThongKe extends JPanel {

    private final ProductBUS productBus = new ProductBUS();
    private final BillBUS billBus = new BillBUS();
    private final ReceiptBUS receiptBus = new ReceiptBUS();
    private final DetailSupplierBUS supplierBus = new DetailSupplierBUS();
    private final DetailBillBUS detailBillBus = new DetailBillBUS(); 

    private DefaultTableModel modelTopProduct;
    private final long[] revenueByQuarter = new long[4];
    private final long[] importByQuarter = new long[4];
    private final DecimalFormat df = new DecimalFormat("#,###");

    private JLabel lblTotalRevenue, lblTotalProduct, lblTotalSupplier;
    private JComboBox<String> cbYear;
    private JPanel pnlChartContainer;

    public ThongKe() {
        initComponents();
        loadCardsData();
        loadChartData("2023"); 
        loadTopProducts();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlTop = new JPanel(new BorderLayout(0, 30));
        pnlTop.setBackground(new Color(245, 246, 250));
        pnlTop.setBorder(new EmptyBorder(30, 30, 15, 30));

        JLabel lblTitle = new JLabel("THỐNG KÊ TỔNG QUÁT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(new Color(0, 123, 255));
        pnlTop.add(lblTitle, BorderLayout.NORTH);

        JPanel pnlCards = new JPanel(new GridLayout(1, 3, 30, 0));
        pnlCards.setBackground(new Color(245, 246, 250));
        
        JPanel card1 = createCard("DOANH THU", new Color(0, 204, 204), "/Image/icons8-profit-80.png");
        lblTotalRevenue = (JLabel) card1.getClientProperty("valLabel");
        
        JPanel card2 = createCard("SẢN PHẨM", Color.ORANGE, "/Image/icons8-product-80.png");
        lblTotalProduct = (JLabel) card2.getClientProperty("valLabel");
        
        JPanel card3 = createCard("NHÀ CUNG CẤP", new Color(255, 102, 0), "/Image/icons8-supplier-80 (1).png");
        lblTotalSupplier = (JLabel) card3.getClientProperty("valLabel");

        pnlCards.add(card1);
        pnlCards.add(card2);
        pnlCards.add(card3);
        pnlTop.add(pnlCards, BorderLayout.CENTER);
        
        add(pnlTop, BorderLayout.NORTH);

        JPanel pnlBody = new JPanel(new GridLayout(1, 2, 30, 0));
        pnlBody.setBackground(new Color(245, 246, 250));
        pnlBody.setBorder(new EmptyBorder(15, 30, 30, 30));

        JPanel pnlLeft = createPanel("BIỂU ĐỒ DOANH THU & NHẬP HÀNG");
        pnlLeft.setLayout(new BorderLayout());
        
        JPanel pnlFilter = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlFilter.setBackground(Color.WHITE);
        
        JLabel lblYear = new JLabel("Năm: ");
        lblYear.setFont(new Font("Segoe UI", Font.BOLD, 18));
        pnlFilter.add(lblYear);
        
        cbYear = new JComboBox<>(new String[]{"2026", "2027"});
        cbYear.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        cbYear.addActionListener(e -> loadChartData((String)cbYear.getSelectedItem()));
        pnlFilter.add(cbYear);
        pnlLeft.add(pnlFilter, BorderLayout.NORTH);

        pnlChartContainer = new JPanel(new BorderLayout());
        pnlChartContainer.setBackground(Color.WHITE);
        pnlLeft.add(pnlChartContainer, BorderLayout.CENTER);

        JPanel pnlRight = createPanel("TOP SẢN PHẨM BÁN CHẠY");
        pnlRight.setLayout(new BorderLayout());
        
        String[] headers = {"Top", "Mã SP", "Đã Bán", "Doanh Thu"};
        modelTopProduct = new DefaultTableModel(headers, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable tbTop = createTable(modelTopProduct);
        pnlRight.add(new JScrollPane(tbTop), BorderLayout.CENTER);

        pnlBody.add(pnlLeft);
        pnlBody.add(pnlRight);
        add(pnlBody, BorderLayout.CENTER);
    }

    private void loadCardsData() {
        if (supplierBus.dsncc == null) supplierBus.docNCC();
        lblTotalSupplier.setText(String.valueOf(supplierBus.dsncc.size()));

        if (productBus.dssp == null) productBus.docSP();
        lblTotalProduct.setText(String.valueOf(productBus.dssp.size()));

        if (billBus.dshd == null) billBus.docHD();
        long totalRev = 0;
        for (BillDTO b : billBus.dshd) {
            totalRev += b.getTongTien();
        }
        
        if (totalRev > 1000000000) {
            lblTotalRevenue.setText((totalRev / 1000000000) + "B");
        } else if (totalRev > 1000000) {
            lblTotalRevenue.setText((totalRev / 1000000) + "M");
        } else {
            lblTotalRevenue.setText(df.format(totalRev));
        }
    }

    private void loadChartData(String yearStr) {
        int year = Integer.parseInt(yearStr);
        
        for (int i = 0; i < 4; i++) {
            revenueByQuarter[i] = 0;
            importByQuarter[i] = 0;
        }

        if (billBus.dshd == null) billBus.docHD();
        for (BillDTO b : billBus.dshd) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(b.getNgayTao());
            if (cal.get(Calendar.YEAR) == year) {
                int month = cal.get(Calendar.MONTH);
                int quarter = month / 3; 
                revenueByQuarter[quarter] += b.getTongTien();
            }
        }

        if (receiptBus.dspn == null) receiptBus.docPN();
        for (ReceiptDTO r : receiptBus.dspn) {
            Calendar cal = Calendar.getInstance();
            cal.setTime(r.getNgayTao());
            if (cal.get(Calendar.YEAR) == year) {
                int month = cal.get(Calendar.MONTH);
                int quarter = month / 3;
                importByQuarter[quarter] += r.getTongTien();
            }
        }

        updateChart();
    }

    private void updateChart() {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        String sRevenue = "Doanh thu";
        String sImport = "Nhập hàng";

        for (int i = 0; i < 4; i++) {
            String q = "Quý " + (i + 1);
            dataset.addValue(revenueByQuarter[i], sRevenue, q);
            dataset.addValue(importByQuarter[i], sImport, q);
        }

        JFreeChart barChart = ChartFactory.createBarChart(
                "", "", "VND",
                dataset, PlotOrientation.VERTICAL, true, true, false);

        barChart.setBackgroundPaint(Color.WHITE);
        CategoryPlot plot = barChart.getCategoryPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
        
        BarRenderer renderer = (BarRenderer) plot.getRenderer();
        renderer.setSeriesPaint(0, new Color(139, 229, 222)); 
        renderer.setSeriesPaint(1, new Color(245, 189, 135)); 

        pnlChartContainer.removeAll();
        ChartPanel chartPanel = new ChartPanel(barChart);
        chartPanel.setDisplayToolTips(true);
        pnlChartContainer.add(chartPanel, BorderLayout.CENTER);
        pnlChartContainer.validate();
        pnlChartContainer.repaint();
    }

    private void loadTopProducts() {
        modelTopProduct.setRowCount(0);
        
        ArrayList<TopProductDTO> listTop = detailBillBus.getTopProduct(); 
        
        if (listTop != null) {
            int rank = 1;
            for (TopProductDTO p : listTop) {
                modelTopProduct.addRow(new Object[]{
                    rank++,
                    p.getMaSP(), 
                    p.getDaBan(),
                    df.format(p.getDonGia()) 
                });
            }
        }
    }

    private JPanel createCard(String title, Color bgColor, String iconPath) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(bgColor);
        p.setBorder(new EmptyBorder(25, 30, 25, 30));

        JLabel lblVal = new JLabel("0", JLabel.RIGHT);
        lblVal.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblVal.setForeground(Color.WHITE);
        p.putClientProperty("valLabel", lblVal); 

        JLabel lblName = new JLabel(title, JLabel.RIGHT);
        lblName.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        lblName.setForeground(Color.WHITE);

        JLabel lblIcon = new JLabel();
        try {
             lblIcon.setIcon(new ImageIcon(getClass().getResource(iconPath)));
        } catch (Exception e) {}

        JPanel pnlText = new JPanel(new GridLayout(2, 1));
        pnlText.setOpaque(false);
        pnlText.add(lblVal);
        pnlText.add(lblName);

        p.add(lblIcon, BorderLayout.WEST);
        p.add(pnlText, BorderLayout.CENTER);
        
        return p;
    }

    private JPanel createPanel(String title) {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        JLabel lbl = new JLabel(title, JLabel.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lbl.setForeground(new Color(100, 100, 100));
        lbl.setBorder(new EmptyBorder(0, 0, 15, 0));
        
        p.add(lbl, BorderLayout.NORTH);
        return p;
    }

    private JTable createTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(45);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 18));
        table.getTableHeader().setBackground(new Color(240, 240, 240));
        table.setSelectionBackground(new Color(0, 123, 255));
        table.setSelectionForeground(Color.WHITE);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<table.getColumnCount(); i++){
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        return table;
    }
    
    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName()); } catch (Exception e) {}
        JFrame f = new JFrame("Thống Kê");
        f.setExtendedState(JFrame.MAXIMIZED_BOTH);
        f.setSize(1920, 1080);
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.add(new ThongKe());
        f.setVisible(true);
    }
}