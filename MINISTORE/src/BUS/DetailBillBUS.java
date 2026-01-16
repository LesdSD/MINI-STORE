package BUS;

import DAO.DetailBillDAO;
import DTO.DetailBillDTO;
import DTO.TopProductDTO; // Đã đổi tên class
import java.util.ArrayList;

public class DetailBillBUS {
    
    public ArrayList<DetailBillDTO> dscthd;
    private final DetailBillDAO detailDAO = DetailBillDAO.getInstance();

    public DetailBillBUS() {
        dscthd = new ArrayList<>();
    }

    public void docCTHD(int maHD) {
        dscthd = detailDAO.selectAll(maHD);
    }

    public void insertCTHD(DetailBillDTO cthd) {
        detailDAO.insert(cthd);
    }

    public void deleteCTHD(int maHD) {
        detailDAO.delete(maHD);
        // Xóa trong RAM
        dscthd.clear();
    }
    
    public ArrayList<TopProductDTO> getTopProduct() {
        return detailDAO.getTopProduct();
    }
}