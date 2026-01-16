package BUS;

import DAO.AccountDAO;
import DTO.AccountDTO;
import java.util.ArrayList;
import org.mindrot.jbcrypt.BCrypt;

public class AccountBUS {
    
    public ArrayList<AccountDTO> dsac;
    private final AccountDAO accDAO = AccountDAO.getInstance();
    
    public AccountBUS() {
        docAC();
    }
    
    public void docAC() {
        if(dsac == null) {
            dsac = new ArrayList<>();
        }
        dsac = accDAO.selectAll();
    }
    
    public AccountDTO checkLogin(String user, String pass) {
        if (dsac == null) docAC();

        for (AccountDTO acc : dsac) {
            if (acc.getUserName().equals(user)) {
                if (BCrypt.checkpw(pass, acc.getPassWord())) {
                    if (acc.getStatus() == 1) {
                        return acc;
                    }
                }
                return null;
            }
        }
        return null;
    }
    
    public void insertAC(AccountDTO ac) {
        accDAO.insert(ac);
        dsac.add(ac);
    }
    
    public void deleteAC(String userName) {
        accDAO.delete(userName);
        dsac.removeIf(ac -> ac.getUserName().equals(userName));
    }
    
    public void updateAC(AccountDTO ac) {
        accDAO.update(ac);
        for (int i = 0; i < dsac.size(); i++) {
            if (dsac.get(i).getUserName().equals(ac.getUserName())) {
                dsac.set(i, ac);
                break;
            }
        }
    }
}