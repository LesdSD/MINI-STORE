package BUS;

import DAO.CustomerDAO;
import DTO.CustomerDTO;
import java.util.ArrayList;

public class CustomerBUS {
    
    public ArrayList<CustomerDTO> dskh;
    private final CustomerDAO khDAO = CustomerDAO.getInstance();

    public CustomerBUS() {
        docDSKH();
    }

    public void docDSKH() {
        dskh = khDAO.selectAll();
    }

    public void them(CustomerDTO kh) {
        khDAO.insert(kh);
        docDSKH(); 
    }

    public void sua(CustomerDTO kh) {
        khDAO.update(kh);
        docDSKH();
    }

    public void xoa(String maKH) {
        khDAO.delete(maKH);
        docDSKH();
    }
    
    public CustomerDTO getByMaKH(String maKH) {
        if (dskh == null) docDSKH();
        for (CustomerDTO kh : dskh) {
            if (kh.getMaKH().equals(maKH)) {
                return kh;
            }
        }
        return null;
    }

    public CustomerDTO timKiemTheoSDT(String sdt) {
        if (dskh == null) docDSKH();
        for (CustomerDTO kh : dskh) {
            if (kh.getSdt().equals(sdt)) {
                return kh;
            }
        }
        return null;
    }

    public int getPhanTramGiamGia(String loaiKH) {
        if (loaiKH == null) return 0;
        switch (loaiKH.toUpperCase()) {
            case "KIM CƯƠNG": return 10;
            case "VÀNG":      return 5; 
            case "BẠC":       return 2; 
            default:          return 0; 
        }
    }

    public void capNhatChiTieu(String maKH, long tienThanhToan) {
        CustomerDTO kh = getByMaKH(maKH);
        if (kh == null) return;

        long tongMoi = kh.getTongChiTieu() + tienThanhToan;
        kh.setTongChiTieu(tongMoi); 
        khDAO.update(kh); 
        
        docDSKH();
    }
}