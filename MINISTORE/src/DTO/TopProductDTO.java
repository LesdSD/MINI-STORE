package DTO;

public class TopProductDTO {
    private String maSP;
    private int daBan;
    private int donGia; // Hoặc doanhThu tùy logic thống kê

    public TopProductDTO() {
        super();
    }

    public TopProductDTO(String maSP, int daBan, int donGia) {
        this.maSP = maSP;
        this.daBan = daBan;
        this.donGia = donGia;
    }

    public String getMaSP() { return maSP; }
    public void setMaSP(String maSP) { this.maSP = maSP; }

    public int getDaBan() { return daBan; }
    public void setDaBan(int daBan) { this.daBan = daBan; }

    public int getDonGia() { return donGia; }
    public void setDonGia(int donGia) { this.donGia = donGia; }

    @Override
    public String toString() {
        return "TopProductDTO{maSP='" + maSP + "', daBan=" + daBan + ", donGia=" + donGia + "}";
    }
}