package BUS;

import DAO.ReceiptDAO;
import DTO.ReceiptDTO;
import java.util.ArrayList;

public class ReceiptBUS {
    
    public ArrayList<ReceiptDTO> dspn;
    private final ReceiptDAO receiptDAO = ReceiptDAO.getInstance();

    public ReceiptBUS() {
        docPN();
    }

    public void docPN() {
        if (dspn == null) {
            dspn = new ArrayList<>();
        }
        dspn = receiptDAO.selectAll();
    }

    public void insertPN(ReceiptDTO pn) {
        receiptDAO.insert(pn);
        dspn.add(pn);
    }

    public void updatePN(ReceiptDTO pn) {
        receiptDAO.update(pn);
        for (int i = 0; i < dspn.size(); i++) {
            if (dspn.get(i).getMaPN().equals(pn.getMaPN())) {
                dspn.set(i, pn);
                break;
            }
        }
    }

    public void deletePN(String maPN) {
        receiptDAO.delete(maPN);
        dspn.removeIf(x -> x.getMaPN().equals(maPN));
    }
    
    public ReceiptDTO getByMaPN(String maPN) {
        if (dspn == null) docPN();
        for (ReceiptDTO pn : dspn) {
            if (pn.getMaPN().equals(maPN)) {
                return pn;
            }
        }
        return null;
    }
}