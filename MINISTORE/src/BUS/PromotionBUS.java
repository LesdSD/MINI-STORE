package BUS;

import DAO.PromotionDAO;
import DTO.PromotionDTO;
import DTO.CustomerDTO;
import DTO.DetailBillDTO;
import java.util.ArrayList;
import java.util.Date;

public class PromotionBUS {
    
    public ArrayList<PromotionDTO> dskm;
    private final PromotionDAO kmDAO = PromotionDAO.getInstance();
    private final ProductBUS productBus = new ProductBUS(); 

    public PromotionBUS() { docKM(); }
    public void docKM() { if(dskm==null) dskm=new ArrayList<>(); dskm=kmDAO.selectAll(); }
    
    public boolean insertKM(PromotionDTO km) { if(kmDAO.insert(km)>0){dskm.add(km); return true;} return false;}
    public boolean updateKM(PromotionDTO km) { if(kmDAO.update(km)>0){docKM(); return true;} return false;}
    public boolean deleteKM(String maKM) { if(kmDAO.delete(maKM)>0){dskm.removeIf(x->x.getMaKM().equals(maKM)); return true;} return false;}
    public boolean checkMaKM(String ma) { if(dskm==null) docKM(); for(PromotionDTO k:dskm) if(k.getMaKM().equals(ma)) return false; return true;}
    public PromotionDTO getPromotionByMaKM(String ma) { if(dskm==null) docKM(); for(PromotionDTO k:dskm) if(k.getMaKM().equals(ma)) return k; return null;}

    // --- LOGIC LỌC KHUYẾN MÃI ---
    public ArrayList<PromotionDTO> filterApplicablePromotions(long tongTien, CustomerDTO customer, ArrayList<DetailBillDTO> gioHang) {
        ArrayList<PromotionDTO> valid = new ArrayList<>();
        Date today = new Date();
        if (dskm == null) docKM();

        for (PromotionDTO km : dskm) {
            // 1. Check Ngày
            if (km.getTinhTrang().equals("Đang diễn ra") && 
               (km.getNgayBD().before(today) || isSameDay(km.getNgayBD(), today)) && 
               (km.getNgayKT().after(today) || isSameDay(km.getNgayKT(), today))) {
                
                // 2. Check Tiền
                if (tongTien >= km.getDieuKien()) {
                    // 3. Check Hạng KH & Sản phẩm
                    // QUAN TRỌNG: Gọi hàm checkProduct (tên ngắn gọn)
                    if (checkCustomer(km.getDieuKienDoiTuong(), customer) && checkProduct(km.getDieuKienSanPham(), km.getDieuKienCombo(), gioHang)) {
                        valid.add(km);
                    }
                }
            }
        }
        return valid;
    }
    
    private boolean isSameDay(Date d1, Date d2) {
        java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("yyyyMMdd");
        return fmt.format(d1).equals(fmt.format(d2));
    }

    private boolean checkCustomer(String reqRank, CustomerDTO cus) {
        if (reqRank == null || reqRank.equals("TẤT CẢ")) return true;
        if (cus == null) return false; 
        
        String curRank = cus.getLoaiKH(); 
        if (curRank == null) curRank = "THÀNH VIÊN";

        if (reqRank.equalsIgnoreCase("BẠC") && (curRank.equalsIgnoreCase("VÀNG") || curRank.equalsIgnoreCase("KIM CƯƠNG"))) return true;
        if (reqRank.equalsIgnoreCase("VÀNG") && curRank.equalsIgnoreCase("KIM CƯƠNG")) return true;
        
        return curRank.equalsIgnoreCase(reqRank);
    }

    // ĐÃ ĐỔI TÊN HÀM TỪ checkProductCondition THÀNH checkProduct ĐỂ KHỚP VỚI LỜI GỌI
    private boolean checkProduct(String reqCat, String reqCombo, ArrayList<DetailBillDTO> gioHang) {
        // Combo
        if (reqCombo != null && !reqCombo.equals("NONE") && !reqCombo.isEmpty()) {
            String[] reqProds = reqCombo.split("\\+");
            for (String reqMa : reqProds) {
                boolean found = false;
                for (DetailBillDTO dt : gioHang) if (dt.getMaSP().trim().equalsIgnoreCase(reqMa.trim())) { found = true; break; }
                if (!found) return false;
            }
            return true;
        }
        // Loại Sản Phẩm
        if (reqCat == null || reqCat.equals("TẤT CẢ")) return true;
        
        for (DetailBillDTO dt : gioHang) {
            String cat = productBus.getProductCategory(dt.getMaSP());
            if (cat.equalsIgnoreCase(reqCat.trim())) return true;
        }
        return false; 
    }
}