package BUS;

import DAO.DetailReceiptDAO;
import DTO.DetailReceiptDTO;
import java.util.ArrayList;

public class DetailReceiptBUS {
    
    public ArrayList<DetailReceiptDTO> dsctpn;
    private final DetailReceiptDAO detailDAO = DetailReceiptDAO.getInstance();

    public DetailReceiptBUS() {
        dsctpn = new ArrayList<>();
    }
    
    public void docCTPN(String maPN) {
        dsctpn = detailDAO.selectAll(maPN);
    }

    public void insertCTPN(DetailReceiptDTO ctpn) {
        if (ctpn.getThanhTien() == 0) {
            ctpn.setThanhTien(ctpn.getDonGia() * ctpn.getSoLuong());
        }
        
        detailDAO.insert(ctpn);
    }

    public void deleteCTPN(String maPN) {
        detailDAO.delete(maPN);
        dsctpn.clear();
    }
    
    public void updateCTPN(DetailReceiptDTO ctpn) {
        ctpn.setThanhTien(ctpn.getDonGia() * ctpn.getSoLuong());
        
        detailDAO.update(ctpn);
        
        for (int i = 0; i < dsctpn.size(); i++) {
            if (dsctpn.get(i).getMaPN().equals(ctpn.getMaPN()) && 
                dsctpn.get(i).getMaSP().equals(ctpn.getMaSP())) {
                dsctpn.set(i, ctpn);
                break;
            }
        }
    }
}