package DAO;

import DTO.CartDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class CartDAO {

    public static CartDAO getInstance() {
        return new CartDAO();
    }

    public ArrayList<CartDTO> selectAll() {
        ArrayList<CartDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM cart";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                CartDTO p = new CartDTO(
                    rs.getString("masp"),
                    rs.getString("tensp"),
                    rs.getInt("soluong"),
                    rs.getInt("dongia"),
                    rs.getInt("thanhtien")
                );
                result.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int insert(CartDTO cart) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "INSERT INTO cart(masp, tensp, soluong, dongia, thanhtien) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, cart.getMaSP());
            ps.setString(2, cart.getTenSP());
            ps.setInt(3, cart.getSoLuong());
            ps.setInt(4, cart.getDonGia());
            ps.setInt(5, cart.getThanhTien());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int update(CartDTO cart) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "UPDATE cart SET tensp=?, soluong=?, dongia=?, thanhtien=? WHERE masp=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, cart.getTenSP());
            ps.setInt(2, cart.getSoLuong());
            ps.setInt(3, cart.getDonGia());
            ps.setInt(4, cart.getThanhTien());
            ps.setString(5, cart.getMaSP());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int deleteAll() {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "DELETE FROM cart";
            PreparedStatement ps = conn.prepareStatement(sql);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int delete(String maSP) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "DELETE FROM cart WHERE masp = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maSP);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
}