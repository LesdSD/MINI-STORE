package BUS;

import DAO.BillDAO;
import DTO.BillDTO;
import DTO.PromotionDTO; // Cần import để dùng object PromotionDTO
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

    // ==========================================================================
    // --- BỔ SUNG LOGIC TÍNH TIỀN GIẢM GIÁ (QUAN TRỌNG CHO THANH TOÁN) ---
    // ==========================================================================
    
    /**
     * Tính số tiền giảm giá dựa trên Khuyến mãi và Tổng tiền hàng
     * @param km Chương trình khuyến mãi được áp dụng (có thể null)
     * @param tongTienHang Tổng tiền đơn hàng trước khi giảm
     * @return Số tiền được giảm (long)
     */
    public long tinhTienGiam(PromotionDTO km, long tongTienHang) {
        // 1. Nếu không có mã khuyến mãi -> Giảm 0đ
        if (km == null) return 0;
        
        // 2. Tính tiền giảm theo phần trăm
        // Ví dụ: 1.000.000 * 10 / 100 = 100.000
        long tienGiam = (tongTienHang * km.getPhanTram()) / 100;
        
        // 3. Kiểm tra Giảm Tối Đa (Cap)
        // Nếu chương trình có quy định mức giảm tối đa (> 0)
        // Ví dụ: Giảm 10% nhưng tối đa 50k. Nếu tính ra 100k thì chỉ giảm 50k.
        if (km.getGiamToiDa() > 0 && tienGiam > km.getGiamToiDa()) {
            tienGiam = km.getGiamToiDa();
        }
        
        return tienGiam;
    }
}