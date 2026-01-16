/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author tranl
 */
import java.util.Date;

public class PromotionDTO {
    // Attributes
    private String maKM, chuongTrinh, tinhTrang;
    private long dieuKien;    // Số tiền đơn hàng tối thiểu
    private long giamToiDa;   // <--- Số tiền giảm tối đa
    private int phanTram;
    private Date ngayBD, ngayKT;

    // --- THÊM CÁC THUỘC TÍNH ĐIỀU KIỆN MỚI ---
    private String dieuKienDoiTuong; // Ví dụ: BẠC, VÀNG, KIM CƯƠNG
    private String dieuKienSanPham;  // Ví dụ: DO VSCN, NUOC NGOT
    private String dieuKienCombo;    // Ví dụ: SP001+SP002
    // ------------------------------------------

    public PromotionDTO() {
        super();
    }
    
    // Constructors (Đã thêm 3 thuộc tính mới)
    public PromotionDTO(String maKM, String chuongTrinh, long dieuKien, long giamToiDa, int phanTram, Date ngayBD, Date ngayKT, String tinhTrang, String dieuKienDoiTuong, String dieuKienSanPham, String dieuKienCombo) {
        super();
        this.maKM = maKM;
        this.chuongTrinh = chuongTrinh;
        this.dieuKien = dieuKien;
        this.giamToiDa = giamToiDa;
        this.phanTram = phanTram;
        this.ngayBD = ngayBD;
        this.ngayKT = ngayKT;
        this.tinhTrang = tinhTrang;
        
        // Gán giá trị cho 3 thuộc tính mới
        this.dieuKienDoiTuong = dieuKienDoiTuong;
        this.dieuKienSanPham = dieuKienSanPham;
        this.dieuKienCombo = dieuKienCombo;
    }
    
    // Getters, Setters (Các hàm cũ giữ nguyên)
    public String getMaKM() {
        return maKM;
    }

    public void setMaKM(String maKM) {
        this.maKM = maKM;
    }

    public String getChuongTrinh() {
        return chuongTrinh;
    }

    public void setChuongTrinh(String chuongTrinh) {
        this.chuongTrinh = chuongTrinh;
    }

    public long getDieuKien() {
        return dieuKien;
    }

    public void setDieuKien(long dieuKien) {
        this.dieuKien = dieuKien;
    }

    public long getGiamToiDa() {
        return giamToiDa;
    }

    public void setGiamToiDa(long giamToiDa) {
        this.giamToiDa = giamToiDa;
    }
    
    public int getPhanTram() {
        return phanTram;
    }

    public void setPhanTram(int phanTram) {
        this.phanTram = phanTram;
    }

    public Date getNgayBD() {
        return ngayBD;
    }

    public void setNgayBD(Date ngayBD) {
        this.ngayBD = ngayBD;
    }

    public Date getNgayKT() {
        return ngayKT;
    }

    public void setNgayKT(Date ngayKT) {
        this.ngayKT = ngayKT;
    }

    public String getTinhTrang() {
        return tinhTrang;
    }

    public void setTinhTrang(String tinhTrang) {
        this.tinhTrang = tinhTrang;
    }
    
    // --- GETTER/SETTER CHO CÁC THUỘC TÍNH MỚI ---
    
    public String getDieuKienDoiTuong() {
        return dieuKienDoiTuong;
    }

    public void setDieuKienDoiTuong(String dieuKienDoiTuong) {
        this.dieuKienDoiTuong = dieuKienDoiTuong;
    }

    public String getDieuKienSanPham() {
        return dieuKienSanPham;
    }

    public void setDieuKienSanPham(String dieuKienSanPham) {
        this.dieuKienSanPham = dieuKienSanPham;
    }

    public String getDieuKienCombo() {
        return dieuKienCombo;
    }

    public void setDieuKienCombo(String dieuKienCombo) {
        this.dieuKienCombo = dieuKienCombo;
    }
    // -----------------------------------------------
    
    // Method
    @Override
    public String toString() {
        return "PromotionDTO{" + "maKM=" + maKM + ", chuongTrinh=" + chuongTrinh + ", dieuKien=" + dieuKien + ", giamToiDa=" + giamToiDa + ", phanTram=" + phanTram + ", ngayBD=" + ngayBD + ", ngayKT=" + ngayKT + ", tinhTrang=" + tinhTrang + ", dieuKienDoiTuong=" + dieuKienDoiTuong + ", dieuKienSanPham=" + dieuKienSanPham + ", dieuKienCombo=" + dieuKienCombo + '}';
    } 
}