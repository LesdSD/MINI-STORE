package GUI;

import BUS.ProductBUS;
import DTO.ProductDTO;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class NhapHang_SelectProduct extends JDialog {

    private final ProductBUS productBus;
    private ProductDTO selectedProduct = null;
    private JTextField txtSearchSP;
    private DefaultTableModel modelSP;
    private JTable tableSP;

    public NhapHang_SelectProduct(JFrame parent, ProductBUS bus) {
        super(parent, true);
        this.productBus = bus;
        initComponents();
        loadData("");
    }

    public ProductDTO getSelectedProduct() {
        return selectedProduct;
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(900, 600);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        
        getRootPane().setBorder(new LineBorder(new Color(0, 123, 255), 2));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(10, 20, 10, 20));

        JLabel lblTitle = new JLabel("CHỌN SẢN PHẨM TỪ KHO", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.CENTER);

        JLabel lblClose = new JLabel("X", SwingConstants.CENTER);
        lblClose.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblClose.setForeground(Color.WHITE);
        lblClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lblClose.setPreferredSize(new Dimension(30, 30));
        lblClose.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { dispose(); }
            public void mouseEntered(MouseEvent e) { lblClose.setForeground(Color.RED); }
            public void mouseExited(MouseEvent e) { lblClose.setForeground(Color.WHITE); }
        });
        pnlHeader.add(lblClose, BorderLayout.EAST);

        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlContent = new JPanel(new BorderLayout(10, 10));
        pnlContent.setBackground(Color.WHITE);
        pnlContent.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pnlSearch.setBackground(Color.WHITE);
        JLabel lblSearch = new JLabel("Tìm kiếm: ");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 14));
        
        txtSearchSP = new JTextField();
        txtSearchSP.setPreferredSize(new Dimension(350, 40));
        txtSearchSP.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtSearchSP.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), new EmptyBorder(5, 10, 5, 10)
        ));
        txtSearchSP.addKeyListener(new KeyAdapter() {
            public void keyReleased(KeyEvent e) { loadData(txtSearchSP.getText().trim()); }
        });

        pnlSearch.add(lblSearch);
        pnlSearch.add(txtSearchSP);
        pnlContent.add(pnlSearch, BorderLayout.NORTH);

        String[] header = {"Mã SP", "Tên SP", "Loại", "SL Tồn", "Đơn Vị"};
        modelSP = new DefaultTableModel(header, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tableSP = new JTable(modelSP);
        tableSP.setRowHeight(35);
        tableSP.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tableSP.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        tableSP.getTableHeader().setBackground(new Color(240, 240, 240));
        tableSP.setSelectionBackground(new Color(0, 123, 255));
        tableSP.setSelectionForeground(Color.WHITE);
        tableSP.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for(int i=0; i<tableSP.getColumnCount(); i++) {
            if (i != 1) tableSP.getColumnModel().getColumn(i).setCellRenderer(centerRenderer); 
        }
        
        tableSP.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) confirmSelection();
            }
        });

        pnlContent.add(new JScrollPane(tableSP), BorderLayout.CENTER);
        
        JLabel lblHint = new JLabel("Nháy đúp chuột vào dòng sản phẩm để chọn", JLabel.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.ITALIC, 13));
        lblHint.setForeground(Color.GRAY);
        pnlContent.add(lblHint, BorderLayout.SOUTH);

        add(pnlContent, BorderLayout.CENTER);
    }

    private void loadData(String keyword) {
        modelSP.setRowCount(0);
        keyword = keyword.toLowerCase();
        if (productBus.dssp == null) productBus.docSP();
        for (ProductDTO p : productBus.dssp) {
            if (keyword.isEmpty() || 
                p.getMaSP().toLowerCase().contains(keyword) || 
                p.getTenSP().toLowerCase().contains(keyword)) {
                
                modelSP.addRow(new Object[]{p.getMaSP(), p.getTenSP(), p.getLoaiSP(), p.getSoLuong(), p.getDonVi()});
            }
        }
    }

    private void confirmSelection() {
        int row = tableSP.getSelectedRow();
        if (row != -1) {
            String maSP = tableSP.getValueAt(row, 0).toString();
            for(ProductDTO p : productBus.dssp) {
                if(p.getMaSP().equals(maSP)) {
                    selectedProduct = p;
                    break;
                }
            }
            dispose();
        }
    }
}