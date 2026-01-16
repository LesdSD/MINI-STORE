/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author tranl
 */
public class DetailReceiptDTO {
    // Attributes
    private String maPN;
    private String maNCC;
    private String maSP;
    private String tenSP;
    private String loaiSP;
    private String donVi;
    private long donGia;    // Đã là long (Chuẩn)
    private int soLuong;
    private long thanhTien; // Đã là long (Chuẩn)

    public DetailReceiptDTO() {
    }

    // Constructor
    // ĐÃ SỬA: Chuyển tham số donGia và thanhTien từ 'int' sang 'long'
    public DetailReceiptDTO(String maPN, String maNCC, String maSP, String tenSP, String loaiSP, long donGia, int soLuong, String donVi, long thanhTien) {
        this.maPN = maPN;
        this.maNCC = maNCC;
        this.maSP = maSP;
        this.tenSP = tenSP;
        this.loaiSP = loaiSP;
        this.donGia = donGia;
        this.soLuong = soLuong;
        this.donVi = donVi;
        this.thanhTien = thanhTien;
    }

    // Getters, Setters

    public String getMaPN() {
        return maPN;
    }

    public void setMaPN(String maPN) {
        this.maPN = maPN;
    }

    public String getMaNCC() {
        return maNCC;
    }

    public void setMaNCC(String maNCC) {
        this.maNCC = maNCC;
    }

    public String getMaSP() {
        return maSP;
    }

    public void setMaSP(String maSP) {
        this.maSP = maSP;
    }

    public String getTenSP() {
        return tenSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public String getLoaiSP() {
        return loaiSP;
    }

    public void setLoaiSP(String loaiSP) {
        this.loaiSP = loaiSP;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }

    public long getDonGia() {
        return donGia;
    }

    public void setDonGia(long donGia) {
        this.donGia = donGia;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public long getThanhTien() {
        return thanhTien;
    }

    public void setThanhTien(long thanhTien) {
        this.thanhTien = thanhTien;
    }

    // Method
    @Override
    public String toString() {
        // Đã thêm thanhTien vào toString để dễ debug
        return "DetailReceiptDTO{" + "maPN=" + maPN + ", maNCC=" + maNCC + ", maSP=" + maSP + ", tenSP=" + tenSP + ", loaiSP=" + loaiSP + ", donVi=" + donVi + ", donGia=" + donGia + ", soLuong=" + soLuong + ", thanhTien=" + thanhTien + '}';
    }
}