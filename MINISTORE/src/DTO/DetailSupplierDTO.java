package DTO;

public class DetailSupplierDTO {
    private String id;
    private String ten;
    private String diaChi;
    private String sdt;

    public DetailSupplierDTO() {
        super();
    }

    public DetailSupplierDTO(String id, String ten, String diaChi, String sdt) {
        this.id = id;
        this.ten = ten;
        this.diaChi = diaChi;
        this.sdt = sdt;
    }

    // // Getters, Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTen() { return ten; }
    public void setTen(String ten) { this.ten = ten; }

    public String getDiaChi() { return diaChi; }
    public void setDiaChi(String diaChi) { this.diaChi = diaChi; }

    public String getSdt() { return sdt; }
    public void setSdt(String sdt) { this.sdt = sdt; }

    @Override
    public String toString() {
        return "DetailSupplierDTO{id='" + id + "', ten='" + ten + "'}";
    }
}