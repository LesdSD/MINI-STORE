package DAO;

import DTO.ReceiptDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Date; 

public class ReceiptDAO {

    public static ReceiptDAO getInstance() {
        return new ReceiptDAO();
    }

    public ArrayList<ReceiptDTO> selectAll() {
        ArrayList<ReceiptDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM receipt";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                ReceiptDTO p = new ReceiptDTO(
                    rs.getString("mapn"),
                    rs.getDate("ngaytao"),
                    rs.getString("nguoitao"),
                    rs.getString("mancc"), // Đã thêm lấy mã NCC
                    rs.getInt("tongtien")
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

    public ReceiptDTO selectById(String maPNCheck) {
        ReceiptDTO result = null;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM receipt WHERE mapn = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maPNCheck);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                result = new ReceiptDTO(
                    rs.getString("mapn"),
                    rs.getDate("ngaytao"),
                    rs.getString("nguoitao"),
                    rs.getString("mancc"),
                    rs.getInt("tongtien")
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int insert(ReceiptDTO pn) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // Đã thêm mancc vào câu lệnh INSERT
            String sql = "INSERT INTO receipt(mapn, ngaytao, nguoitao, mancc, tongtien) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, pn.getMaPN());
            ps.setDate(2, new java.sql.Date(pn.getNgayTao().getTime()));
            ps.setString(3, pn.getNguoiTao());
            ps.setString(4, pn.getMaNCC());
            ps.setInt(5, pn.getTongTien());
            
            result = ps.executeUpdate();
            System.out.println("Đã thêm phiếu nhập: " + pn.getMaPN());
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int update(ReceiptDTO pn) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // Đã thêm mancc vào câu lệnh UPDATE
            String sql = "UPDATE receipt SET ngaytao=?, nguoitao=?, mancc=?, tongtien=? WHERE mapn=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setDate(1, new java.sql.Date(pn.getNgayTao().getTime()));
            ps.setString(2, pn.getNguoiTao());
            ps.setString(3, pn.getMaNCC());
            ps.setInt(4, pn.getTongTien());
            ps.setString(5, pn.getMaPN()); // Điều kiện WHERE
            
            result = ps.executeUpdate();
            System.out.println("Đã cập nhật phiếu nhập: " + pn.getMaPN());
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int delete(String maPN) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "DELETE FROM receipt WHERE mapn = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maPN);
            
            result = ps.executeUpdate();
            System.out.println("Đã xóa phiếu nhập: " + maPN);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
}