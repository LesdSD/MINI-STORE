package DTO;

import java.util.Date;

public class ReceiptDTO {
    private String maPN;
    private Date ngayTao;
    private String nguoiTao;
    private String maNCC; // Thêm trường này vì trong DB có cột 'mancc'
    private int tongTien;

    public ReceiptDTO() {
        super();
    }

    public ReceiptDTO(String maPN, Date ngayTao, String nguoiTao, String maNCC, int tongTien) {
        this.maPN = maPN;
        this.ngayTao = ngayTao;
        this.nguoiTao = nguoiTao;
        this.maNCC = maNCC;
        this.tongTien = tongTien;
    }

    public String getMaPN() { return maPN; }
    public void setMaPN(String maPN) { this.maPN = maPN; }

    public Date getNgayTao() { return ngayTao; }
    public void setNgayTao(Date ngayTao) { this.ngayTao = ngayTao; }

    public String getNguoiTao() { return nguoiTao; }
    public void setNguoiTao(String nguoiTao) { this.nguoiTao = nguoiTao; }

    public String getMaNCC() { return maNCC; }
    public void setMaNCC(String maNCC) { this.maNCC = maNCC; }

    public int getTongTien() { return tongTien; }
    public void setTongTien(int tongTien) { this.tongTien = tongTien; }

    @Override
    public String toString() {
        return "ReceiptDTO{maPN='" + maPN + "', maNCC='" + maNCC + "', tongTien=" + tongTien + "}";
    }
}