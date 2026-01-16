package GUI;

import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

public class DialogChonNgay extends JDialog {

    private String selectedDate = null;
    private JTextField txtNgay;

    public DialogChonNgay(JFrame parent) {
        super(parent, true);
        initComponents();
    }

    public String getSelectedDate() {
        return selectedDate;
    }

    private void initComponents() {
        setUndecorated(true);
        setSize(400, 250);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout());
        getRootPane().setBorder(new LineBorder(new Color(0, 123, 255), 2));

        JPanel pnlHeader = new JPanel(new BorderLayout());
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setBorder(new EmptyBorder(10, 10, 10, 10));

        JLabel lblTitle = new JLabel("CHỌN NGÀY LÀM VIỆC", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle, BorderLayout.CENTER);

        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlContent = new JPanel(new GridBagLayout());
        pnlContent.setBackground(Color.WHITE);
        
        JLabel lblHD = new JLabel("Ngày hạch toán (yyyy-MM-dd):");
        lblHD.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        
        txtNgay = new JTextField();
        txtNgay.setPreferredSize(new Dimension(250, 40));
        txtNgay.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtNgay.setHorizontalAlignment(JTextField.CENTER);
        txtNgay.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(new Color(200, 200, 200)), new EmptyBorder(5, 10, 5, 10)
        ));
        
        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
        txtNgay.setText(sdf.format(new Date()));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0; gbc.gridy = 0; gbc.insets = new Insets(0, 0, 10, 0);
        pnlContent.add(lblHD, gbc);
        
        gbc.gridy = 1;
        pnlContent.add(txtNgay, gbc);
        add(pnlContent, BorderLayout.CENTER);

        JPanel pnlFooter = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        pnlFooter.setBackground(Color.WHITE);

        JButton btnConfirm = createButton("BẮT ĐẦU", new Color(46, 204, 113));
        btnConfirm.addActionListener(e -> {
            if(txtNgay.getText().trim().matches("\\d{4}-\\d{2}-\\d{2}")) {
                selectedDate = txtNgay.getText().trim();
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Định dạng ngày không hợp lệ (yyyy-MM-dd)");
            }
        });

        JButton btnExit = createButton("THOÁT", new Color(231, 76, 60));
        btnExit.addActionListener(e -> System.exit(0));

        pnlFooter.add(btnConfirm);
        pnlFooter.add(btnExit);
        add(pnlFooter, BorderLayout.SOUTH);
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setPreferredSize(new Dimension(120, 40));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }
}