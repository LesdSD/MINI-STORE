package GUI;

import BUS.EmployeeBUS;
import DTO.EmployeeDTO;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public class NhanVien extends JPanel {

    private final EmployeeBUS bus = new EmployeeBUS();
    private DefaultTableModel tableModel;

    private JTextField txtTimKiem;
    private JComboBox<String> cbTimKiem;
    private JTable tbNhanVien;
    private JPanel btnThem, btnSua, btnXoa, btnLamMoi, btnTimKiem;

    public NhanVien() {
        initComponents();
        showAll();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 40));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setPreferredSize(new Dimension(0, 120));
        
        JLabel lblTitle = new JLabel("QUẢN LÝ NHÂN VIÊN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 36));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlBody = createCardPanel();
        pnlBody.setLayout(new BorderLayout(15, 15));
        pnlBody.setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel pnlToolBar = new JPanel(new BorderLayout());
        pnlToolBar.setBackground(Color.WHITE);

        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlSearch.setBackground(Color.WHITE);
        
        cbTimKiem = new JComboBox<>(new String[]{"Mã NV", "Họ", "Tên", "SĐT", "Địa Chỉ"});
        cbTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        cbTimKiem.setBackground(Color.WHITE);
        cbTimKiem.setPreferredSize(new Dimension(120, 45));
        
        txtTimKiem = new JTextField(15);
        txtTimKiem.setFont(new Font("Segoe UI", Font.PLAIN, 18));
        txtTimKiem.setPreferredSize(new Dimension(200, 45));
        
        btnTimKiem = createButton("Tìm", new Color(52, 73, 94));
        btnTimKiem.setPreferredSize(new Dimension(100, 45));
        btnTimKiem.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { timKiem(); } });
        
        btnLamMoi = createButton("Làm Mới", new Color(241, 196, 15));
        btnLamMoi.setPreferredSize(new Dimension(120, 45));
        btnLamMoi.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { showAll(); txtTimKiem.setText(""); } });

        pnlSearch.add(cbTimKiem);
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);
        pnlSearch.add(btnLamMoi);
        pnlToolBar.add(pnlSearch, BorderLayout.WEST);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        pnlAction.setBackground(Color.WHITE);

        btnThem = createButton("Thêm NV", new Color(46, 204, 113));
        btnThem.setPreferredSize(new Dimension(150, 45));
        btnThem.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { openAddEditForm(null); } });

        btnSua = createButton("Sửa", new Color(52, 152, 219));
        btnSua.setPreferredSize(new Dimension(100, 45));
        btnSua.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { openEditForm(); } });

        btnXoa = createButton("Xóa", new Color(231, 76, 60));
        btnXoa.setPreferredSize(new Dimension(100, 45));
        btnXoa.addMouseListener(new MouseAdapter() { public void mousePressed(MouseEvent e) { xoaNV(); } });

        pnlAction.add(btnThem);
        pnlAction.add(btnSua);
        pnlAction.add(btnXoa);
        pnlToolBar.add(pnlAction, BorderLayout.EAST);

        pnlBody.add(pnlToolBar, BorderLayout.NORTH);

        String[] headers = {"Mã NV", "Họ", "Tên", "Giới Tính", "SĐT", "Địa Chỉ"};
        tableModel = new DefaultTableModel(headers, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        }; 
        tbNhanVien = createTable(tableModel);
        
        tbNhanVien.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) { 
                if(e.getClickCount() == 2) openEditForm(); 
            }
        });

        pnlBody.add(new JScrollPane(tbNhanVien), BorderLayout.CENTER);
        add(pnlBody, BorderLayout.CENTER);
    }

    public void showAll() {
        tableModel.setRowCount(0);
        bus.docNV(); 
        
        for (EmployeeDTO nv : bus.dsnv) {
            tableModel.addRow(new Object[]{
                nv.getMaNV(), nv.getHo(), nv.getTen(), nv.getGioiTinh(), nv.getSDT(), nv.getDiaChi()
            });
        }
    }

    private void openAddEditForm(EmployeeDTO nv) {
        JFrame parent = (JFrame) SwingUtilities.getWindowAncestor(this);
        NhanVien_AddEdit dialog = new NhanVien_AddEdit(parent, this, nv);
        dialog.setVisible(true);
    }

    private void openEditForm() {
        int row = tbNhanVien.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn nhân viên cần sửa!");
            return;
        }
        String maNV = tbNhanVien.getValueAt(row, 0).toString();
        EmployeeDTO nv = bus.getByMaNV(maNV);
        if (nv != null) {
            openAddEditForm(nv);
        }
    }

    private void xoaNV() {
        int row = tbNhanVien.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn nhân viên để xóa!");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(this, "Bạn chắc chắn muốn xóa?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            String maNV = tbNhanVien.getValueAt(row, 0).toString();
            bus.deleteNV(maNV);
            JOptionPane.showMessageDialog(this, "Đã xóa!");
            showAll();
        }
    }

    private void timKiem() {
        String input = txtTimKiem.getText().toLowerCase();
        String type = cbTimKiem.getSelectedItem().toString();
        tableModel.setRowCount(0);
        
        if (bus.dsnv == null) bus.docNV();

        for (EmployeeDTO nv : bus.dsnv) {
            boolean match = false;
            switch (type) {
                case "Mã NV": if (nv.getMaNV().toLowerCase().contains(input)) match = true; break;
                case "Họ": if (nv.getHo().toLowerCase().contains(input)) match = true; break;
                case "Tên": if (nv.getTen().toLowerCase().contains(input)) match = true; break;
                case "SĐT": if (nv.getSDT().contains(input)) match = true; break;
                case "Địa Chỉ": if (nv.getDiaChi().toLowerCase().contains(input)) match = true; break;
            }
            if (match) {
                tableModel.addRow(new Object[]{
                    nv.getMaNV(), nv.getHo(), nv.getTen(), nv.getGioiTinh(), nv.getSDT(), nv.getDiaChi()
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

    private JPanel createButton(String text, Color bg) {
        JPanel btn = new JPanel(new GridBagLayout());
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
}