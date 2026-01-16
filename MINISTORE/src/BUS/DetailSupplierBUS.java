package BUS;

import DAO.DetailSupplierDAO;
import DTO.DetailSupplierDTO;
import java.util.ArrayList;

public class DetailSupplierBUS {
    
    public ArrayList<DetailSupplierDTO> dsncc;
    private final DetailSupplierDAO nccDAO = DetailSupplierDAO.getInstance();

    public DetailSupplierBUS() {
        docNCC();
    }

    public void docNCC() {
        if (dsncc == null) {
            dsncc = new ArrayList<>();
        }
        dsncc = nccDAO.selectAll();
    }

    public void insertNCC(DetailSupplierDTO ncc) {
        nccDAO.insert(ncc);
        dsncc.add(ncc); 
    }

    public void updateNCC(DetailSupplierDTO ncc) {
        nccDAO.update(ncc); 
        for (int i = 0; i < dsncc.size(); i++) {
            if (dsncc.get(i).getId().equals(ncc.getId())) {
                dsncc.set(i, ncc);
                break;
            }
        }
    }

    public void deleteNCC(String id) {
        nccDAO.delete(id); 
        // Sử dụng .getId()
        dsncc.removeIf(ncc -> ncc.getId().equals(id));
    }
    
    public DetailSupplierDTO getByID(String id) {
        if (dsncc == null) docNCC();
        for (DetailSupplierDTO ncc : dsncc) {
            if (ncc.getId().equals(id)) {
                return ncc;
            }
        }
        return null;
    }
}