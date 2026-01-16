package BUS;

import DAO.BillDAO;
import DTO.BillDTO;
import DTO.PromotionDTO;
import java.util.ArrayList;

public class BillBUS {
    
    public ArrayList<BillDTO> dshd; 
    private final BillDAO billDAO = BillDAO.getInstance();

    public BillBUS() {
        docHD();
    }

    public void docHD() {
        if (dshd == null) {
            dshd = new ArrayList<>();
        }
        dshd = billDAO.selectAll();
    }

    public void insertHD(BillDTO hd) {
        billDAO.insert(hd);
        dshd.add(hd);
    }

    public void updateHD(BillDTO hd) {
        billDAO.update(hd);
        for (int i = 0; i < dshd.size(); i++) {
            if (dshd.get(i).getMaHD() == hd.getMaHD()) {
                dshd.set(i, hd);
                break;
            }
        }
    }

    public void deleteHD(int maHD) {
        billDAO.delete(maHD);
        dshd.removeIf(x -> x.getMaHD() == maHD);
    }
    
    public ArrayList<BillDTO> getList() {
        if (dshd == null) docHD();
        return dshd;
    }

    public long tinhTienGiam(PromotionDTO km, long tongTienHang) {
        if (km == null) return 0;
        
        long tienGiam = (tongTienHang * km.getPhanTram()) / 100;
        
        if (km.getGiamToiDa() > 0 && tienGiam > km.getGiamToiDa()) {
            tienGiam = km.getGiamToiDa();
        }
        
        return tienGiam;
    }
}