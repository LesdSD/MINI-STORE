package GUI;

import BUS.BillBUS;
import BUS.CartBUS;
import BUS.DetailBillBUS;
import BUS.ProductBUS;
import BUS.CustomerBUS;
import DAO.AccountDAO;
import DTO.AccountDTO;
import DTO.BillDTO;
import DTO.CartDTO;
import DTO.CustomerDTO;
import DTO.DetailBillDTO;
import DTO.ProductDTO;

import com.itextpdf.text.BaseColor;
import com.itextpdf.text.Document;
import com.itextpdf.text.Element;
import com.itextpdf.text.Font;
import com.itextpdf.text.Image;
import com.itextpdf.text.PageSize;
import com.itextpdf.text.Paragraph;
import com.itextpdf.text.Phrase;
import com.itextpdf.text.Rectangle;
import com.itextpdf.text.pdf.BaseFont;
import com.itextpdf.text.pdf.PdfPCell;
import com.itextpdf.text.pdf.PdfPTable;
import com.itextpdf.text.pdf.PdfWriter;
import java.io.File;
import java.io.FileOutputStream;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.text.DecimalFormat;
import java.util.ArrayList;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.border.TitledBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

public final class Sales extends JPanel {

    private final ProductBUS productBus = new ProductBUS();
    private final CartBUS cartBus = new CartBUS();
    private final BillBUS billBus = new BillBUS();
    private final DetailBillBUS detailBillBus = new DetailBillBUS();
    private final CustomerBUS customerBus = new CustomerBUS(); 
    
    private final String userName;
    private DefaultTableModel modelProduct;
    private DefaultTableModel modelCart;
    private final DecimalFormat df = new DecimalFormat("#,###");

    private JTable tbProduct, tbCart;
    private JTextField txtTimKiem;
    private JTextField txtBarcode; 
    private JComboBox<String> cbTimKiem;
    private JSpinner jsSoLuong;
    private JLabel lbTongTien;
    private JPanel btnThem, btnXoa, btnThanhToan, btnTimKiem;

    public Sales(String user) {
        this.userName = user;
        initComponents();
        
        jsSoLuong.setValue(1);
        jsSoLuong.setModel(new SpinnerNumberModel(1, 1, 100, 1));
        
        showAll();
        updateTongTien();
        
        txtBarcode.requestFocusInWindow();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(new Color(245, 246, 250));

        JPanel pnlHeader = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 40));
        pnlHeader.setBackground(new Color(0, 123, 255));
        pnlHeader.setPreferredSize(new Dimension(0, 120)); 
        
        JLabel lblTitle = new JLabel("QUẢN LÝ BÁN HÀNG");
        lblTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 36)); 
        lblTitle.setForeground(Color.WHITE);
        pnlHeader.add(lblTitle);
        add(pnlHeader, BorderLayout.NORTH);

        JPanel pnlBody = new JPanel(new GridLayout(1, 2, 30, 0)); 
        pnlBody.setBackground(new Color(245, 246, 250));
        pnlBody.setBorder(new EmptyBorder(30, 30, 30, 30)); 

        JPanel pnlLeft = createCardPanel();
        pnlLeft.setLayout(new BorderLayout(15, 15));
        
        JPanel pnlBarcode = new JPanel(new BorderLayout(10, 0));
        pnlBarcode.setBackground(Color.WHITE);
        pnlBarcode.setBorder(BorderFactory.createTitledBorder(null, "Quét Mã Vạch (Auto)", TitledBorder.DEFAULT_JUSTIFICATION, TitledBorder.DEFAULT_POSITION, new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16), new Color(0, 123, 255)));
        
        txtBarcode = new JTextField();
        txtBarcode.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24)); 
        txtBarcode.setForeground(new Color(192, 57, 43)); 
        
        Timer barcodeTimer = new Timer(300, (ActionEvent e) -> {
            if (!txtBarcode.getText().trim().isEmpty()) xuLyBarcode();
        });
        barcodeTimer.setRepeats(false);

        txtBarcode.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { barcodeTimer.restart(); }
            public void removeUpdate(DocumentEvent e) {}
            public void changedUpdate(DocumentEvent e) {}
        });
        pnlBarcode.add(txtBarcode, BorderLayout.CENTER);
        
        JPanel pnlSearch = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 0));
        pnlSearch.setBackground(Color.WHITE);
        
        cbTimKiem = new JComboBox<>(new String[]{"Mã SP", "Tên SP", "Loại"});
        cbTimKiem.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 18)); 
        cbTimKiem.setBackground(Color.WHITE);
        cbTimKiem.setPreferredSize(new Dimension(120, 45));
        
        txtTimKiem = new JTextField(15);
        txtTimKiem.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 18)); 
        txtTimKiem.setPreferredSize(new Dimension(200, 45));
        
        btnTimKiem = createButton("Tìm", new Color(52, 73, 94));
        btnTimKiem.setPreferredSize(new Dimension(100, 45)); 
        btnTimKiem.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { xuLyTimKiem(); }
        });

        pnlSearch.add(cbTimKiem);
        pnlSearch.add(txtTimKiem);
        pnlSearch.add(btnTimKiem);
        
        JPanel pnlLeftTop = new JPanel(new BorderLayout(0, 15));
        pnlLeftTop.setBackground(Color.WHITE);
        pnlLeftTop.add(pnlBarcode, BorderLayout.NORTH);
        pnlLeftTop.add(pnlSearch, BorderLayout.SOUTH);
        pnlLeft.add(pnlLeftTop, BorderLayout.NORTH);

        String[] headerSP = {"Mã SP", "Tên SP", "Loại", "Đơn Giá", "SL Tồn", "Đơn Vị"};
        modelProduct = new DefaultTableModel(headerSP, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tbProduct = createTable(modelProduct);
        pnlLeft.add(new JScrollPane(tbProduct), BorderLayout.CENTER);

        JPanel pnlAdd = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        pnlAdd.setBackground(Color.WHITE);
        JLabel lblSL = new JLabel("Số lượng:");
        lblSL.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18)); 
        jsSoLuong = new JSpinner();
        jsSoLuong.setPreferredSize(new Dimension(80, 40)); 
        jsSoLuong.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 18));
        
        btnThem = createButton("Thêm thủ công", new Color(46, 204, 113));
        btnThem.setPreferredSize(new Dimension(180, 45)); 
        btnThem.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { themVaoGioTuBang(); }
        });

        pnlAdd.add(lblSL);
        pnlAdd.add(jsSoLuong);
        pnlAdd.add(btnThem);
        pnlLeft.add(pnlAdd, BorderLayout.SOUTH);

        JPanel pnlRight = createCardPanel();
        pnlRight.setLayout(new BorderLayout(15, 15));
        
        JLabel lblCartTitle = new JLabel("GIỎ HÀNG", JLabel.CENTER);
        lblCartTitle.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24)); 
        lblCartTitle.setForeground(new Color(0, 123, 255));
        pnlRight.add(lblCartTitle, BorderLayout.NORTH);

        String[] headerCart = {"Mã SP", "Tên SP", "Số Lượng", "Đơn Giá", "Thành Tiền"};
        modelCart = new DefaultTableModel(headerCart, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        tbCart = createTable(modelCart);
        pnlRight.add(new JScrollPane(tbCart), BorderLayout.CENTER);

        JPanel pnlPay = new JPanel(new BorderLayout());
        pnlPay.setBackground(Color.WHITE);
        pnlPay.setBorder(new EmptyBorder(15, 30, 30, 30));

        JPanel pnlTotal = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        pnlTotal.setBackground(Color.WHITE);
        JLabel lblTotalText = new JLabel("Tổng tiền: ");
        lblTotalText.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 24)); 
        lbTongTien = new JLabel("0 VND");
        lbTongTien.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 28)); 
        lbTongTien.setForeground(new Color(231, 76, 60));
        pnlTotal.add(lblTotalText);
        pnlTotal.add(lbTongTien);

        JPanel pnlAction = new JPanel(new FlowLayout(FlowLayout.CENTER, 30, 0));
        pnlAction.setBackground(Color.WHITE);
        
        btnXoa = createButton("Xóa SP", new Color(231, 76, 60));
        btnXoa.setPreferredSize(new Dimension(150, 50)); 
        btnXoa.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { xoaKhoiGio(); }
        });
        
        btnThanhToan = createButton("Thanh Toán & In Bill", new Color(0, 123, 255));
        btnThanhToan.setPreferredSize(new Dimension(250, 50)); 
        btnThanhToan.addMouseListener(new MouseAdapter() {
            public void mousePressed(MouseEvent e) { thanhToan(); }
        });

        pnlAction.add(btnXoa);
        pnlAction.add(btnThanhToan);

        pnlPay.add(pnlTotal, BorderLayout.NORTH);
        pnlPay.add(pnlAction, BorderLayout.CENTER);
        pnlRight.add(pnlPay, BorderLayout.SOUTH);

        pnlBody.add(pnlLeft);
        pnlBody.add(pnlRight);
        add(pnlBody, BorderLayout.CENTER);
        
        InputMap inputMap = this.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap actionMap = this.getActionMap();
        inputMap.put(KeyStroke.getKeyStroke(KeyEvent.VK_F1, 0), "focusBarcode");
        actionMap.put("focusBarcode", new AbstractAction() {
            public void actionPerformed(ActionEvent e) {
                txtBarcode.requestFocusInWindow();
                txtBarcode.selectAll();
            }
        });
    }

    public void showAll() {
        modelProduct.setRowCount(0);
        if (productBus.dssp == null) productBus.docSP();
        for (ProductDTO sp : productBus.dssp) {
            modelProduct.addRow(new Object[]{
                sp.getMaSP(), sp.getTenSP(), sp.getLoaiSP(), 
                df.format(sp.getDonGia()), sp.getSoLuong(), sp.getDonVi()
            });
        }

        modelCart.setRowCount(0);
        if (cartBus.dsspCart == null) cartBus.docCart();
        for (CartDTO c : cartBus.dsspCart) {
            modelCart.addRow(new Object[]{
                c.getMaSP(), c.getTenSP(), c.getSoLuong(), 
                df.format(c.getDonGia()), df.format(c.getThanhTien())
            });
        }
        updateTongTien();
    }

    private void updateTongTien() {
        int total = cartBus.getTongTien();
        lbTongTien.setText(df.format(total) + " VND");
    }

    private void xuLyBarcode() {
        String code = txtBarcode.getText().trim();
        if (code.isEmpty()) return;
        ProductDTO foundProduct = productBus.getByMaSP(code);
        if (foundProduct == null) {
            JOptionPane.showMessageDialog(this, "Không tìm thấy sản phẩm mã: " + code);
            txtBarcode.setText("");
            return;
        }
        if (foundProduct.getSoLuong() < 1) {
            JOptionPane.showMessageDialog(this, "Sản phẩm đã hết hàng!");
            txtBarcode.setText("");
            return;
        }
        addToCartLogic(foundProduct, 1);
        txtBarcode.setText("");
        txtBarcode.requestFocus(); 
    }

    private void themVaoGioTuBang() {
        int row = tbProduct.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Vui lòng chọn sản phẩm!");
            return;
        }
        String maSP = tbProduct.getValueAt(row, 0).toString();
        int slThem = (int) jsSoLuong.getValue();
        ProductDTO sp = productBus.getByMaSP(maSP);
        if (slThem > sp.getSoLuong()) {
            JOptionPane.showMessageDialog(this, "Số lượng tồn kho không đủ!");
            return;
        }
        addToCartLogic(sp, slThem);
    }

    private void addToCartLogic(ProductDTO sp, int slThem) {
        CartDTO existingCart = null;
        for (CartDTO c : cartBus.dsspCart) {
            if (c.getMaSP().equals(sp.getMaSP())) {
                existingCart = c;
                break;
            }
        }
        if (existingCart != null) {
            int slMoi = existingCart.getSoLuong() + slThem;
            existingCart.setSoLuong(slMoi);
            existingCart.setThanhTien(slMoi * existingCart.getDonGia());
            cartBus.updateCart(existingCart);
        } else {
            CartDTO newCart = new CartDTO();
            newCart.setMaSP(sp.getMaSP());
            newCart.setTenSP(sp.getTenSP());
            newCart.setSoLuong(slThem);
            newCart.setDonGia(sp.getDonGia());
            newCart.setThanhTien(slThem * sp.getDonGia());
            cartBus.insertCart(newCart);
        }
        productBus.updateSoLuong(sp.getMaSP(), -slThem);
        showAll();
    }

    private void xoaKhoiGio() {
        int row = tbCart.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Chọn sản phẩm trong giỏ để xóa!");
            return;
        }
        String maSP = tbCart.getValueAt(row, 0).toString();
        int currentQtyInCart = Integer.parseInt(tbCart.getValueAt(row, 2).toString().replace(".", "").replace(",", ""));
        
        String input = JOptionPane.showInputDialog(this, 
                "Nhập số lượng muốn xóa (Hiện có: " + currentQtyInCart + "):", 
                "Điều chỉnh số lượng", JOptionPane.QUESTION_MESSAGE);
        if (input == null || input.trim().isEmpty()) return;
        try {
            int qtyToRemove = Integer.parseInt(input.trim());
            if (qtyToRemove <= 0) {
                JOptionPane.showMessageDialog(this, "Số lượng xóa phải lớn hơn 0!");
                return;
            }
            if (qtyToRemove >= currentQtyInCart) {
                cartBus.deleteCart(maSP);
                productBus.updateSoLuong(maSP, currentQtyInCart); 
            } else {
                CartDTO currentCartItem = null;
                for (CartDTO c : cartBus.dsspCart) {
                    if (c.getMaSP().equals(maSP)) {
                        currentCartItem = c;
                        break;
                    }
                }
                if (currentCartItem != null) {
                    int newQty = currentQtyInCart - qtyToRemove; 
                    currentCartItem.setSoLuong(newQty);
                    currentCartItem.setThanhTien(newQty * currentCartItem.getDonGia()); 
                    cartBus.updateCart(currentCartItem); 
                    productBus.updateSoLuong(maSP, qtyToRemove); 
                }
            }
            showAll(); 
            txtBarcode.requestFocusInWindow(); 
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Vui lòng nhập số nguyên hợp lệ!");
        }
    }

    private void thanhToan() {
        if (cartBus.dsspCart.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Giỏ hàng trống!");
            return;
        }

        long tongTienHang = cartBus.getTongTien();
        AccountDTO ac = AccountDAO.getInstance().selectById(userName);
        
        BillDTO bill = new BillDTO();
        bill.setMaKH("KhachLe"); 
        bill.setNgayTao(new java.sql.Date(System.currentTimeMillis()));
        bill.setNguoiTao(ac != null ? ac.getFullName() : "Unknown");
        bill.setTongTien((int) tongTienHang);
        bill.setTienMat(0); 
        bill.setTienCK(0);   
        
        billBus.insertHD(bill);
        int maHD = getLastMaHD(); 
        
        for (CartDTO c : cartBus.dsspCart) {
            DetailBillDTO dt = new DetailBillDTO();
            dt.setMaHD(maHD);
            dt.setMaSP(c.getMaSP());
            dt.setSoLuong(c.getSoLuong());
            dt.setDonGia(c.getDonGia());
            dt.setThanhTien(c.getThanhTien());
            detailBillBus.insertCTHD(dt);
        }

        checkKhachHang checkGUI = new checkKhachHang(maHD);
        checkGUI.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosed(java.awt.event.WindowEvent windowEvent) {
                if (checkGUI.isConfirmed) {
                    tiepTucTinhTien(maHD);
                } else {
                    huyGiaoDich(maHD);
                }
            }
        });
        checkGUI.setVisible(true);
    }

    private void tiepTucTinhTien(int maHD) {
        BillBUS busBill = new BillBUS();
        busBill.docHD(); 
        BillDTO bill = null;
        for(BillDTO b : busBill.dshd) if(b.getMaHD() == maHD) { bill = b; break; }
        
        if (bill == null) return;
        long tongTienGoc = bill.getTongTien();

        customerBus.docDSKH(); 
        CustomerDTO khachHang = customerBus.getByMaKH(bill.getMaKH()); 
        
        ArrayList<DetailBillDTO> listGioHang = new ArrayList<>();
        for (CartDTO c : cartBus.dsspCart) {
            DetailBillDTO d = new DetailBillDTO();
            d.setMaSP(c.getMaSP());
            d.setSoLuong(c.getSoLuong());
            d.setDonGia(c.getDonGia());
            d.setThanhTien(c.getThanhTien());
            listGioHang.add(d);
        }

        JFrame parentFrame = (JFrame) SwingUtilities.getWindowAncestor(this);
        DialogThanhToan dialog = new DialogThanhToan(parentFrame, tongTienGoc, khachHang, listGioHang);
        dialog.setVisible(true); 

        if (dialog.isConfirmed()) {
            bill.setTongTien((int) dialog.getTongPhaiTra());
            bill.setTienMat(dialog.getTienMat());
            bill.setTienCK(dialog.getTienCK());
            bill.setTienGiam(dialog.getTienGiam());
            bill.setMaKM(dialog.getMaKM());

            billBus.updateHD(bill); 
            
            if (khachHang != null) {
                customerBus.capNhatChiTieu(khachHang.getMaKH(), bill.getTongTien());
            }

            hoanTatGiaoDich(maHD);
        } else {
            huyGiaoDich(maHD);
        }
    }

    private void hoanTatGiaoDich(int maHD) {
        cartBus.deleteAll();
        showAll(); 
        
        int confirm = JOptionPane.showConfirmDialog(null, "Thanh toán xong! Bạn có muốn in hóa đơn không?", "Xác nhận", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            printBill(maHD);
        }
        txtBarcode.requestFocusInWindow();
    }

    private void printBill(int maHD) {
        billBus.docHD();
        BillDTO bill = null;
        for(BillDTO b : billBus.dshd) if(b.getMaHD() == maHD) { bill = b; break; }
        if (bill == null) return;

        detailBillBus.docCTHD(maHD);

        try {
            File tempFile = File.createTempFile("Bill_" + maHD + "_", ".pdf");
            
            Document document = new Document(PageSize.A5, 30, 30, 20, 20); 
            PdfWriter.getInstance(document, new FileOutputStream(tempFile));
            document.open();

            String fontPath = "C:\\Windows\\Fonts\\segoeui.ttf"; 
            BaseFont bf = BaseFont.createFont(fontPath, BaseFont.IDENTITY_H, BaseFont.EMBEDDED);
            
            Font fTitle = new Font(bf, 20, Font.BOLD, BaseColor.BLUE);
            Font fInfo = new Font(bf, 10, Font.NORMAL, BaseColor.DARK_GRAY);
            Font fHeaderTable = new Font(bf, 10, Font.BOLD, BaseColor.WHITE);
            Font fRowTable = new Font(bf, 10, Font.NORMAL, BaseColor.BLACK);
            Font fTotalLabel = new Font(bf, 12, Font.NORMAL, BaseColor.BLACK);
            Font fTotalValue = new Font(bf, 12, Font.BOLD, BaseColor.BLACK);
            Font fBigTotal = new Font(bf, 16, Font.BOLD, BaseColor.RED);
            Font fFooter = new Font(bf, 10, Font.ITALIC, BaseColor.BLACK);

            PdfPTable headerTable = new PdfPTable(2);
            headerTable.setWidthPercentage(100);
            headerTable.setWidths(new float[]{60f, 40f});

            PdfPCell cellStore = new PdfPCell();
            cellStore.setBorder(Rectangle.NO_BORDER);
            cellStore.addElement(new Paragraph("MINI STORE", fTitle));
            cellStore.addElement(new Paragraph("28 Lê Văn Linh, Quận Cẩm Lệ, TP.Đà Nẵng", fInfo));
            cellStore.addElement(new Paragraph("otline: 0702-334-509", fInfo));
            headerTable.addCell(cellStore);

            PdfPCell cellInv = new PdfPCell();
            cellInv.setBorder(Rectangle.NO_BORDER);
            cellInv.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph pInv = new Paragraph("HÓA ĐƠN", new Font(bf, 16, Font.BOLD, BaseColor.BLACK));
            pInv.setAlignment(Element.ALIGN_RIGHT);
            cellInv.addElement(pInv);
            
            Paragraph pMeta = new Paragraph();
            pMeta.setAlignment(Element.ALIGN_RIGHT);
            pMeta.setFont(fInfo);
            pMeta.add("Số: #" + maHD + "\n");
            pMeta.add("Ngày: " + bill.getNgayTao() + "\n");
            pMeta.add("NV: " + bill.getNguoiTao());
            cellInv.addElement(pMeta);
            
            headerTable.addCell(cellInv);
            document.add(headerTable);

            Paragraph line = new Paragraph("__________________________________________________________", fInfo);
            line.setAlignment(Element.ALIGN_CENTER);
            line.setSpacingAfter(10);
            document.add(line);

            Paragraph pCust = new Paragraph("Khách hàng: " + bill.getMaKH(), fRowTable);
            pCust.setSpacingAfter(10);
            document.add(pCust);

            PdfPTable table = new PdfPTable(4);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{45f, 15f, 20f, 20f});
            table.setSpacingBefore(5);
            
            addHeaderCell(table, "Tên SP", fHeaderTable);
            addHeaderCell(table, "SL", fHeaderTable);
            addHeaderCell(table, "Giá", fHeaderTable);
            addHeaderCell(table, "Tiền", fHeaderTable);

            for (DetailBillDTO ct : detailBillBus.dscthd) {
                String tenSP = ct.getMaSP(); 
                ProductDTO p = productBus.getByMaSP(ct.getMaSP());
                if (p != null) tenSP = p.getTenSP();

                PdfPCell cName = new PdfPCell(new Phrase(tenSP, fRowTable));
                cName.setPadding(5); cName.setBorderColor(BaseColor.LIGHT_GRAY);
                table.addCell(cName);

                PdfPCell cSL = new PdfPCell(new Phrase(String.valueOf(ct.getSoLuong()), fRowTable));
                cSL.setHorizontalAlignment(Element.ALIGN_CENTER); cSL.setPadding(5); cSL.setBorderColor(BaseColor.LIGHT_GRAY);
                table.addCell(cSL);

                PdfPCell cGia = new PdfPCell(new Phrase(df.format(ct.getDonGia()), fRowTable));
                cGia.setHorizontalAlignment(Element.ALIGN_RIGHT); cGia.setPadding(5); cGia.setBorderColor(BaseColor.LIGHT_GRAY);
                table.addCell(cGia);

                PdfPCell cTien = new PdfPCell(new Phrase(df.format(ct.getThanhTien()), fRowTable));
                cTien.setHorizontalAlignment(Element.ALIGN_RIGHT); cTien.setPadding(5); cTien.setBorderColor(BaseColor.LIGHT_GRAY);
                table.addCell(cTien);
            }
            document.add(table);

            PdfPTable moneyTable = new PdfPTable(2);
            moneyTable.setWidthPercentage(100);
            moneyTable.setWidths(new float[]{50f, 50f});
            moneyTable.setSpacingBefore(15);

            PdfPCell cellLeft = new PdfPCell();
            cellLeft.setBorder(Rectangle.NO_BORDER);
            try {
                String BANK_ID = "MB"; 
                String ACCOUNT_NO = "0702334509"; 
                String ACCOUNT_NAME = "TRAN ANH HUY"; 
                String TEMPLATE = "compact"; 
                String description = "Thanh toan HD " + maHD;
                String qrURL = "https://img.vietqr.io/image/" + BANK_ID + "-" + ACCOUNT_NO + "-" + TEMPLATE + ".png" +
                               "?amount=" + (bill.getTongTien() - bill.getTienGiam()) +
                               "&addInfo=" + URLEncoder.encode(description, StandardCharsets.UTF_8.toString()) +
                               "&accountName=" + URLEncoder.encode(ACCOUNT_NAME, StandardCharsets.UTF_8.toString());

                Image qrImage = Image.getInstance(new URL(qrURL));
                qrImage.scaleToFit(100, 100); 
                cellLeft.addElement(qrImage);
                cellLeft.addElement(new Phrase("   Quét QR để thanh toán", fFooter));
            } catch (Exception e) {
                cellLeft.addElement(new Phrase(""));
            }
            moneyTable.addCell(cellLeft);

            PdfPCell cellRight = new PdfPCell();
            cellRight.setBorder(Rectangle.NO_BORDER);
            cellRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            
            PdfPTable subTable = new PdfPTable(2);
            subTable.setWidthPercentage(100);
            
            addMoneyRow(subTable, "Tổng tiền hàng:", df.format(bill.getTongTien()), fTotalLabel, fTotalValue);
            addMoneyRow(subTable, "Giảm giá:", "-" + df.format(bill.getTienGiam()), fTotalLabel, fTotalValue);
            addMoneyRow(subTable, "Thực thu:", df.format(bill.getTongTien() - bill.getTienGiam()), fTotalLabel, fTotalValue);
            addMoneyRow(subTable, "Khách đưa:", df.format(bill.getTienMat() + bill.getTienCK()), fTotalLabel, fTotalValue);
            
            cellRight.addElement(subTable);
            
            Paragraph pBigTotal = new Paragraph("\nTỔNG: " + df.format(bill.getTongTien() - bill.getTienGiam()), fBigTotal);
            pBigTotal.setAlignment(Element.ALIGN_RIGHT);
            cellRight.addElement(pBigTotal);
            
            moneyTable.addCell(cellRight);
            document.add(moneyTable);

            Paragraph pFooterPara = new Paragraph("\nCảm ơn quý khách & Hẹn gặp lại!", fFooter);
            pFooterPara.setAlignment(Element.ALIGN_CENTER);
            document.add(pFooterPara);

            document.close();

            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().open(tempFile);
            } else {
                JOptionPane.showMessageDialog(this, "Không hỗ trợ mở file PDF trên hệ thống này!");
            }

        } catch (Exception e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Lỗi in ấn: " + e.getMessage());
        }
    }

    private void addHeaderCell(PdfPTable table, String text, Font font) {
        PdfPCell cell = new PdfPCell(new Phrase(text, font));
        cell.setBackgroundColor(new BaseColor(0, 123, 255)); 
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(6);
        cell.setBorderColor(BaseColor.WHITE);
        table.addCell(cell);
    }

    private void addMoneyRow(PdfPTable table, String label, String value, Font fLabel, Font fValue) {
        PdfPCell cLabel = new PdfPCell(new Phrase(label, fLabel));
        cLabel.setBorder(Rectangle.NO_BORDER);
        cLabel.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cLabel);
        
        PdfPCell cValue = new PdfPCell(new Phrase(value, fValue));
        cValue.setBorder(Rectangle.NO_BORDER);
        cValue.setHorizontalAlignment(Element.ALIGN_RIGHT);
        table.addCell(cValue);
    }

    private void huyGiaoDich(int maHD) {
        try {
             billBus.deleteHD(maHD); 
        } catch (Exception e) {
            System.out.println("Lỗi xóa hóa đơn tạm: " + e.getMessage());
        }
    }

    private int getLastMaHD() {
        billBus.docHD();
        if (billBus.dshd.isEmpty()) return 0;
        return billBus.dshd.get(billBus.dshd.size() - 1).getMaHD();
    }

    private void xuLyTimKiem() {
        String input = txtTimKiem.getText().toLowerCase();
        String type = cbTimKiem.getSelectedItem().toString();
        modelProduct.setRowCount(0);
        if (productBus.dssp == null) productBus.docSP();
        for (ProductDTO sp : productBus.dssp) {
            boolean match = false;
            switch (type) {
                case "Mã SP": if (sp.getMaSP().toLowerCase().contains(input)) match = true; break;
                case "Tên SP": if (sp.getTenSP().toLowerCase().contains(input)) match = true; break;
                case "Loại": if (sp.getLoaiSP().toLowerCase().contains(input)) match = true; break;
            }
            if (match) {
                modelProduct.addRow(new Object[]{
                    sp.getMaSP(), sp.getTenSP(), sp.getLoaiSP(), 
                    df.format(sp.getDonGia()), sp.getSoLuong(), sp.getDonVi()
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
        table.setFont(new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 18)); 
        table.getTableHeader().setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18)); 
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
        btn.setPreferredSize(new Dimension(100, 35));
        btn.setBackground(bg);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        JLabel lbl = new JLabel(text);
        lbl.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 16)); 
        lbl.setForeground(Color.WHITE);
        btn.add(lbl);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setBackground(bg.darker()); }
            public void mouseExited(MouseEvent e) { btn.setBackground(bg); }
        });
        return btn;
    }
}