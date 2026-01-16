package BUS;

import DAO.CartDAO;
import DTO.CartDTO;
import java.util.ArrayList;

public class CartBUS {
    public ArrayList<CartDTO> dsspCart;
    private final CartDAO cartDAO = CartDAO.getInstance();

    public CartBUS() {
        docCart();
    }

    public void docCart() {
        if (dsspCart == null) {
            dsspCart = new ArrayList<>();
        }
        dsspCart = cartDAO.selectAll();
    }

    public void insertCart(CartDTO cart) {
        cartDAO.insert(cart);
        dsspCart.add(cart);
    }

    public void updateCart(CartDTO cart) {
        cartDAO.update(cart);
        for (int i = 0; i < dsspCart.size(); i++) {
            if (dsspCart.get(i).getMaSP().equals(cart.getMaSP())) {
                dsspCart.set(i, cart);
                break;
            }
        }
    }

    public void deleteAll() {
        cartDAO.deleteAll();
        dsspCart.clear();
    }

    public void deleteCart(String maSP) {
        cartDAO.delete(maSP);
        dsspCart.removeIf(item -> item.getMaSP().equals(maSP));
    }

    public int getTongTien() {
        int total = 0;
        for (CartDTO c : dsspCart) {
            total += c.getThanhTien();
        }
        return total;
    }
}