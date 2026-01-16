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

public class BillDTO {
    // Attributes
    private int maHD, tongTien;
    private String maKH, nguoiTao;
    private Date ngayTao;
    private long tienMat, tienCK;
    private long tienGiam; 
    private String maKM; 

    public BillDTO() {
        super();
    }
    // Constructors
    public BillDTO(int maHD, String maKH, Date ngayTao, String nguoiTao, int tongTien, long tienMat, long tienCK, long tienGiam, String maKM) {
        super();
        this.maHD = maHD;
        this.maKH = maKH;
        this.ngayTao = ngayTao;
        this.nguoiTao = nguoiTao;
        this.tongTien = tongTien;
        this.tienMat = tienMat;
        this.tienCK = tienCK;
        this.tienGiam = tienGiam;
        this.maKM = maKM;
    }
    // Getters, setters
    public int getMaHD() {
        return maHD;
    }

    public void setMaHD(int maHD) {
        this.maHD = maHD;
    }

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public Date getNgayTao() {
        return ngayTao;
    }

    public void setNgayTao(Date ngayTao) {
        this.ngayTao = ngayTao;
    }

    public String getNguoiTao() {
        return nguoiTao;
    }

    public void setNguoiTao(String nguoiTao) {
        this.nguoiTao = nguoiTao;
    }

    public int getTongTien() {
        return tongTien;
    }

    public void setTongTien(int tongTien) {
        this.tongTien = tongTien;
    }
    public long getTienMat() { 
        return tienMat; 
    }
    public void setTienMat(long tienMat) { 
        this.tienMat = tienMat; 
    }

    public long getTienCK() { 
        return tienCK; 
    }
    public void setTienCK(long tienCK) { 
        this.tienCK = tienCK; 
    }

    public void setTienGiam(long tienGiam) {
        this.tienGiam = tienGiam;
    }

    public void setMaKM(String maKM) {
        this.maKM = maKM;
    }

    public long getTienGiam() {
        return tienGiam;
    }

    public String getMaKM() {
        return maKM;
    }
    // Method
    @Override
    public String toString() {
        return "BillDTO{" + "maHD=" + maHD + ", maKH=" + maKH + ", ngayTao=" + ngayTao + ", nguoiTao=" + nguoiTao + ", tongTien=" + tongTien + ", tienMat=" + tienMat + ", tienCK=" + tienCK + "}";
    }
}