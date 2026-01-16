package DAO;

import DTO.DetailSupplierDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DetailSupplierDAO {

    public static DetailSupplierDAO getInstance() {
        return new DetailSupplierDAO();
    }

    public ArrayList<DetailSupplierDTO> selectAll() {
        ArrayList<DetailSupplierDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM nhacungcap";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                DetailSupplierDTO ncc = new DetailSupplierDTO(
                    rs.getString("ID"),
                    rs.getString("Ten"),
                    rs.getString("Diachi"),
                    rs.getString("SDT")
                );
                result.add(ncc);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int insert(DetailSupplierDTO ncc) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "INSERT INTO nhacungcap(ID, Ten, Diachi, SDT) VALUES (?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ncc.getId());
            ps.setString(2, ncc.getTen());
            ps.setString(3, ncc.getDiaChi());
            ps.setString(4, ncc.getSdt());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int update(DetailSupplierDTO ncc) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "UPDATE nhacungcap SET Ten=?, Diachi=?, SDT=? WHERE ID=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ncc.getTen());
            ps.setString(2, ncc.getDiaChi());
            ps.setString(3, ncc.getSdt());
            ps.setString(4, ncc.getId());
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int delete(String id) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "DELETE FROM nhacungcap WHERE ID = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, id);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
}