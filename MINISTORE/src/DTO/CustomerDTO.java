/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package DTO;

/**
 *
 * @author tranl
 */
public class CustomerDTO {
    // Attributes
    private String maKH, hoKH, tenKH, sdt;
    private long tongChiTieu;
    private String loaiKH; // Thêm biến này để lưu dữ liệu từ Database
    
    // Constructor không tham số
    public CustomerDTO(){
        super();
    }
    
    // Constructor đầy đủ (6 tham số - Khớp với CustomerDAO)
    public CustomerDTO(String maKH, String hoKH, String tenKH, String sdt, long tongChiTieu, String loaiKH) {
        this.maKH = maKH;
        this.hoKH = hoKH;
        this.tenKH = tenKH;
        this.sdt = sdt;
        this.tongChiTieu = tongChiTieu;
        this.loaiKH = loaiKH;
    }
    
    // --- GETTERS & SETTERS ---

    public String getMaKH() {
        return maKH;
    }

    public void setMaKH(String maKH) {
        this.maKH = maKH;
    }

    public String getHoKH() {
        return hoKH;
    }

    public void setHoKH(String hoKH) {
        this.hoKH = hoKH;
    }

    public String getTenKH() {
        return tenKH;
    }

    public void setTenKH(String tenKH) {
        this.tenKH = tenKH;
    }

    public String getSdt() {
        return sdt;
    }

    public void setSdt(String sdt) {
        this.sdt = sdt;
    }

    public long getTongChiTieu() {
        return tongChiTieu;
    }

    // Khi set Tổng chi tiêu, ta có thể tự động cập nhật luôn Loại KH
    public void setTongChiTieu(long tongChiTieu) {
        this.tongChiTieu = tongChiTieu;
        // Tự động tính hạng khi tiền thay đổi (Giữ logic thông minh của bạn)
        this.loaiKH = tinhHangThanhVien(tongChiTieu);
    }

    // Getter cho loại KH (Lấy giá trị đã lưu)
    public String getLoaiKH() {
        // Nếu null (trường hợp mới tạo), tự tính lại cho chắc
        if (loaiKH == null || loaiKH.isEmpty()) {
            return tinhHangThanhVien(this.tongChiTieu);
        }
        return loaiKH;
    }

    // Setter cho loại KH (Để DAO có thể set giá trị từ DB)
    public void setLoaiKH(String loaiKH) {
        this.loaiKH = loaiKH;
    }
    
    // --- SỬA LẠI LOGIC TÍNH HẠNG THEO YÊU CẦU MỚI ---
    private String tinhHangThanhVien(long tongTien) {
        if (tongTien >= 30000000) { // 30 triệu đổ lên -> Kim Cương
            return "KIM CƯƠNG";
        } else if (tongTien >= 10000000) { // 10tr đến dưới 30tr -> Vàng
            return "VÀNG";
        } else if (tongTien >= 5000000) { // 5tr đến dưới 10tr -> Bạc
            return "BẠC";
        } else {
            return "THÀNH VIÊN"; // Chuẩn hóa về chữ in hoa để dễ so sánh
        }
    }

    // Method toString
    @Override
    public String toString() {
        return "CustomerDTO{" + "maKH=" + maKH + ", hoKH=" + hoKH + ", tenKH=" + tenKH + ", sdt=" + sdt + ", tongChiTieu=" + tongChiTieu + ", loaiKH=" + loaiKH + "}";
    } 
}