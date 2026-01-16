package BUS;

import DAO.ProductDAO;
import DTO.ProductDTO;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;

public class ProductBUS {
    
    public ArrayList<ProductDTO> dssp;
    private final ProductDAO productDAO = ProductDAO.getInstance();

    public ProductBUS() {
        docSP();
    }

    public void docSP() {
        if (dssp == null) {
            dssp = new ArrayList<>();
        }
        dssp = productDAO.selectAll();
    }

    public void insertSP(ProductDTO sp) {
        productDAO.insert(sp);
        dssp.add(sp);
    }
    
    public void updateSP(ProductDTO sp) {
        productDAO.update(sp);
        for (int i = 0; i < dssp.size(); i++) {
            if (dssp.get(i).getMaSP().equals(sp.getMaSP())) {
                dssp.set(i, sp);
                break;
            }
        }
    }

    public void deleteSP(String maSP) {
        productDAO.delete(maSP);
        dssp.removeIf(sp -> sp.getMaSP().equals(maSP));
    }
    
    public ProductDTO getByMaSP(String maSP) {
        if (dssp == null) docSP();
        for (ProductDTO sp : dssp) {
            if (sp.getMaSP().equalsIgnoreCase(maSP)) {
                return sp;
            }
        }
        return null;
    }
    
    public boolean checkMaSP(String maSP) {
        if (dssp == null) docSP();
        for (ProductDTO sp : dssp) {
            if (sp.getMaSP().equalsIgnoreCase(maSP)) {
                return false; 
            }
        }
        return true; 
    }
    public void updateSoLuong(String maSP, int slThayDoi) {
        for (ProductDTO sp : dssp) {
            if (sp.getMaSP().equals(maSP)) {
                int slMoi = sp.getSoLuong() + slThayDoi;
                sp.setSoLuong(slMoi);
                productDAO.updateSoLuong(maSP, slMoi);
                break;
            }
        }
    }
    
    public String[] getDSLoai() {
        if (dssp == null) docSP();
        Set<String> listLoai = new HashSet<>();
        listLoai.add("TẤT CẢ"); 
        for (ProductDTO sp : dssp) {
            if (sp.getLoaiSP() != null && !sp.getLoaiSP().trim().isEmpty()) {
                listLoai.add(sp.getLoaiSP().trim().toUpperCase()); 
            }
        }
        return listLoai.toArray(new String[0]);
    }
    
    public String getProductCategory(String maSP) {
        ProductDTO sp = getByMaSP(maSP);
        if (sp != null && sp.getLoaiSP() != null) {
            return sp.getLoaiSP().trim().toUpperCase(); 
        }
        return "";
    }
}