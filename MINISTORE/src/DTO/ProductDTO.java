/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author tranl
 */
public class ProductDTO {
    // Attributes
    private String maSP, tenSP, loaiSP, donVi;
    private int donGia;
    private int soLuong;
    
    public ProductDTO() {
        super();
    }
    // Constructors
    public ProductDTO(String maSP, String tenSP, String loaiSP, int donGia, int soLuong, String donVi) {
        super();
        this.maSP = maSP;
        this.tenSP = tenSP;
        this.loaiSP = loaiSP;
        this.donGia = donGia;
        this.soLuong = soLuong;
        this.donVi = donVi;
    }
    // Getters, Setters
    public String getMaSP() {
        return maSP;
    }

    public String getTenSP() {
        return tenSP;
    }

    public String getLoaiSP() {
        return loaiSP;
    }

    public int getDonGia() {
        return donGia;
    }

    public int getSoLuong() {
        return soLuong;
    }

    public String getDonVi() {
        return donVi;
    }

    public void setMaSP(String maSP) {
        this.maSP = maSP;
    }

    public void setTenSP(String tenSP) {
        this.tenSP = tenSP;
    }

    public void setLoaiSP(String loaiSP) {
        this.loaiSP = loaiSP;
    }

    public void setDonGia(int donGia) {
        this.donGia = donGia;
    }

    public void setSoLuong(int soLuong) {
        this.soLuong = soLuong;
    }

    public void setDonVi(String donVi) {
        this.donVi = donVi;
    }
    // Method
    @Override
    public String toString() {
        return "ProductDTO{" + "maSP=" + maSP + ", tenSP=" + tenSP + ", loaiSP=" + loaiSP + ", donGia=" + donGia + ", soLuong=" + soLuong + ", donVi=" + donVi + '}';
    }
}