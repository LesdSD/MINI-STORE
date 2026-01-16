package GUI;

import BUS.PromotionBUS;
import DTO.PromotionDTO;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.Collections;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class Promotion extends JPanel {

    private final PromotionBUS bus = new PromotionBUS();
    private DefaultTableModel tableModel;
    private final DecimalFormat df = new DecimalFormat("#,###");

    private JTextField txtTimKiem;
    private JComboBox<String> cbTimKiem;
    private JTable tbKM;
    private JPanel btnTimKiem, btnLamMoi, btnThemChuongTrinh, btnSua, btnXoa;

    public Promotion() {
        initComponents();
        showAll();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 40));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setPreferredSize(new Dimension(0, 120)); 
        JLabel lblTitle = new JLabel("QUẢN LÝ KHUYẾN MÃI");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36)); 
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlBody = createCardPanel();
        pnlBody.setLayout(new BorderLayout(15, 15));
        pnlBody.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel pnlTop = new JPanel(new BorderLayout());
        pnlTop.setBackground(Color.WHITE);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlSearch.setBackground(Color.WHITE);
        
        cbTimKiem = new JComboBox<>(new String[]{"Mã KM", "Tên CT", "Tình Trạng"}); 
        cbTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        cbTimKiem.setBackground(Color.WHITE);
        cbTimKiem.setPreferredSize(new Dimension(120, 45));
        
        txtTimKiem = new JTextField(15);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 18)); 
        txtTimKiem.setPreferredSize(new Dimension(200, 45));
        
        btnTimKiem = createButton("Tìm", new Color(52, 73, 94));
        btnTimKiem.setPreferredSize(new Dimension(100, 45)); 
        btnTimKiem.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { xuLyTimKiem(); }
        });
        
        btnLamMoi = createButton("Làm Mới", new Color(241, 196, 15));
        btnLamMoi.setPreferredSize(new Dimension(120, 45)); 
        btnLamMoi.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { refresh(); }
        });

        pnlSearch.add(cbTimKiem);
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);
        pnlSearch.add(btnLamMoi);
        pnlTop.add(pnlSearch, BorderLayout.WEST);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlAction.setBackground(Color.WHITE);

        btnThemChuongTrinh = createButton("Thêm Chương Trình", new Color(46, 204, 113));
        btnThemChuongTrinh.setPreferredSize(new Dimension(220, 45)); 
        btnThemChuongTrinh.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { 
                moFormQuanLy(null);
            }
        });
        
        btnSua = createButton("Sửa", new Color(52, 152, 219));
        btnSua.setPreferredSize(new Dimension(100, 45)); 
        btnSua.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { moFormSua(); }
        });
        
        btnXoa = createButton("Xóa", new Color(231, 76, 60));
        btnXoa.setPreferredSize(new Dimension(100, 45)); 
        btnXoa.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { xoaKM(); }
        });
        pnlAction.add(btnThemChuongTrinh);
        pnlAction.add(btnSua);
        pnlAction.add(btnXoa);

        pnlTop.add(pnlAction, BorderLayout.EAST);
        pnlBody.add(pnlTop, BorderLayout.NORTH);

        String[] headers = {"Mã KM", "Tên CT", "% Giảm", "Đơn Min (VND)", "Giảm Max (VND)", "Ngày BĐ", "Ngày KT", "TT"};
        tableModel = new DefaultTableModel(headers, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tbKM = createTable(tableModel);
        pnlBody.add(new JScrollPane(tbKM), BorderLayout.CENTER);

        add(pnlBody, BorderLayout.CENTER);
    }

    private void refresh() {
        txtTimKiem.setText("");
        showAll();
    }

    public void showAll() {
        tableModel.setRowCount(0);
        bus.docKM();
        if (bus.dskm != null) {
            Collections.sort(bus.dskm, (o1, o2) -> o2.getNgayBD().compareTo(o1.getNgayBD()));

            for (PromotionDTO km : bus.dskm) {
                tableModel.addRow(new Object[]{
                    km.getMaKM(), 
                    km.getChuongTrinh(),
                    km.getPhanTram() + "%",
                    df.format(km.getDieuKien()), 
                    df.format(km.getGiamToiDa()),
                    km.getNgayBD(),
                    km.getNgayKT(),
                    km.getTinhTrang()
                });
            }
        }
    }

    private void moFormQuanLy(PromotionDTO kmToEdit) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        Promotion_AddEdit editForm = new Promotion_AddEdit(parent, this, kmToEdit);
        editForm.setVisible(true);
    }

    private void moFormSua() {
        int row = tbKM.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chương trình cần sửa!");
            return;
        }
        String maKM = tbKM.getValueAt(row, 0).toString();
        PromotionDTO kmToEdit = bus.getPromotionByMaKM(maKM); 
        
        if(kmToEdit != null) {
            moFormQuanLy(kmToEdit);
        }
    }

    private void xoaKM() {
        int row = tbKM.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn chương trình cần xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa khuyến mãi này?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String maKM = tbKM.getValueAt(row, 0).toString();
            bus.deleteKM(maKM);
            JOptionPane.showMessageDialog(this, "Đã xóa thành công!");
            showAll();
        }
    }

    private void xuLyTimKiem() {
        String input = txtTimKiem.getText().toLowerCase().trim();
        String type = cbTimKiem.getSelectedItem().toString();
        
        tableModel.setRowCount(0);
        if (bus.dskm == null) bus.docKM();

        for (PromotionDTO km : bus.dskm) {
            boolean match = false;
            switch (type) {
                case "Mã KM":
                    if (km.getMaKM().toLowerCase().contains(input)) match = true;
                    break;
                case "Tên CT":
                    if (km.getChuongTrinh().toLowerCase().contains(input)) match = true;
                    break;
                case "Tình Trạng":
                    if (km.getTinhTrang().toLowerCase().contains(input)) match = true;
                    break;
            }
            
            if (match) {
                tableModel.addRow(new Object[]{
                    km.getMaKM(), 
                    km.getChuongTrinh(),
                    km.getPhanTram() + "%",
                    df.format(km.getDieuKien()), 
                    df.format(km.getGiamToiDa()),
                    km.getNgayBD(),
                    km.getNgayKT(),
                    km.getTinhTrang()
                });
            }
        }
    }

    private JPanel createCardPanel() {
        JPanel p = new JPanel();
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(220, 220, 220), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        return p;
    }

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
        btn.setPreferredSize(new Dimension(130, 45)); 
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16)); 
        lbl.setForeground(Color.WHITE);
        btn.add(lbl);
        
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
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
}