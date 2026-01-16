package BUS;

import DAO.EmployeeDAO;
import DTO.EmployeeDTO;
import java.util.ArrayList;

public class EmployeeBUS {
    public ArrayList<EmployeeDTO> dsnv;
    private final EmployeeDAO nvDAO = new EmployeeDAO();

    public EmployeeBUS() {
        docNV();
    }

    public void docNV() {
        // Luôn đọc mới từ DB
        dsnv = nvDAO.selectAll();
    }

    public void insertNV(EmployeeDTO nv) {
        nvDAO.insert(nv);
        docNV(); // Reload lại để lấy ID mới
    }

    public void updateNV(EmployeeDTO nv) {
        nvDAO.update(nv);
        docNV();
    }

    public void deleteNV(String maNV) {
        nvDAO.delete(maNV);
        docNV();
    }
    
    public EmployeeDTO getByMaNV(String maNV) {
        if (dsnv == null) docNV();
        for (EmployeeDTO nv : dsnv) {
            if (nv.getMaNV().equals(maNV)) return nv;
        }
        return null;
    }
}