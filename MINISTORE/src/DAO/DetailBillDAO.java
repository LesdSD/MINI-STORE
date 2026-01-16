package DAO;

import DTO.DetailBillDTO;
import DTO.TopProductDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DetailBillDAO {

    public static DetailBillDAO getInstance() {
        return new DetailBillDAO();
    }

    public ArrayList<DetailBillDTO> selectAll(int maHD) {
        ArrayList<DetailBillDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM detailbill WHERE mahd = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, maHD);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetailBillDTO ct = new DetailBillDTO(
                    rs.getInt("mahd"),
                    rs.getString("masp"),
                    rs.getInt("soluong"),
                    rs.getInt("dongia"),
                    rs.getInt("thanhtien")
                );
                result.add(ct);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int insert(DetailBillDTO ct) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "INSERT INTO detailbill(mahd, masp, soluong, dongia, thanhtien) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ct.getMaHD());
            ps.setString(2, ct.getMaSP());
            ps.setInt(3, ct.getSoLuong());
            ps.setInt(4, ct.getDonGia());
            ps.setInt(5, ct.getThanhTien());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int update(DetailBillDTO ct) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "UPDATE detailbill SET soluong=?, dongia=?, thanhtien=? WHERE mahd=? AND masp=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, ct.getSoLuong());
            ps.setInt(2, ct.getDonGia());
            ps.setInt(3, ct.getThanhTien());
            ps.setInt(4, ct.getMaHD());
            ps.setString(5, ct.getMaSP());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int delete(int maHD) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "DELETE FROM detailbill WHERE mahd = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, maHD);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    // Hàm cho thống kê Top sản phẩm bán chạy
    public ArrayList<TopProductDTO> getTopProduct() {
        ArrayList<TopProductDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT masp, SUM(soluong) AS daban, MAX(dongia) AS dongia " +
                         "FROM detailbill " +
                         "GROUP BY masp " +
                         "ORDER BY daban DESC " +
                         "LIMIT 5";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                TopProductDTO top = new TopProductDTO(
                    rs.getString("masp"),
                    rs.getInt("daban"),
                    rs.getInt("dongia")
                );
                result.add(top);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
}