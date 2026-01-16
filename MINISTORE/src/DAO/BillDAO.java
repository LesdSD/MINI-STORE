package DAO;

import DTO.BillDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class BillDAO {

    public static BillDAO getInstance() {
        return new BillDAO();
    }

    public ArrayList<BillDTO> selectAll() {
        ArrayList<BillDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // Lấy thêm 2 cột mới tienGiam, maKM
            String sql = "SELECT * FROM bill"; 
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // SỬ DỤNG CONSTRUCTOR ĐẦY ĐỦ (9 THAM SỐ)
                BillDTO bill = new BillDTO(
                    rs.getInt("mahd"),
                    rs.getString("makh"),
                    rs.getDate("ngaytao"),
                    rs.getString("nguoitao"),
                    rs.getInt("tongtien"),
                    rs.getLong("tienMat"), 
                    rs.getLong("tienCK"),
                    rs.getLong("tienGiam"), // Lấy tiền giảm
                    rs.getString("maKM")    // Lấy mã khuyến mãi
                );
                result.add(bill);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
    
    public BillDTO selectById(int maHD) {
        BillDTO result = null;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM bill WHERE mahd = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, maHD);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                // SỬ DỤNG CONSTRUCTOR ĐẦY ĐỦ (9 THAM SỐ)
                result = new BillDTO(
                    rs.getInt("mahd"),
                    rs.getString("makh"),
                    rs.getDate("ngaytao"),
                    rs.getString("nguoitao"),
                    rs.getInt("tongtien"),
                    rs.getLong("tienMat"),
                    rs.getLong("tienCK"),
                    rs.getLong("tienGiam"), // Lấy tiền giảm
                    rs.getString("maKM")    // Lấy mã khuyến mãi
                );
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    // --- INSERT (ĐÃ CHUẨN) ---
    public int insert(BillDTO bill) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // Thêm tienMat, tienCK, tienGiam, maKM vào SQL
            String sql = "INSERT INTO bill(mahd, makh, ngaytao, nguoitao, tongtien, tienMat, tienCK, tienGiam, maKM) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bill.getMaHD());
            ps.setString(2, bill.getMaKH());
            ps.setDate(3, new java.sql.Date(bill.getNgayTao().getTime()));
            ps.setString(4, bill.getNguoiTao());
            ps.setInt(5, bill.getTongTien());
            ps.setLong(6, bill.getTienMat()); 
            ps.setLong(7, bill.getTienCK());  
            ps.setLong(8, bill.getTienGiam()); // Mới
            ps.setString(9, bill.getMaKM());   // Mới
            
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    // --- UPDATE (ĐÃ CHUẨN) ---
    public int update(BillDTO bill) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "UPDATE bill SET makh=?, tongtien=?, tienMat=?, tienCK=?, tienGiam=?, maKM=? WHERE mahd=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, bill.getMaKH());
            ps.setInt(2, bill.getTongTien());
            ps.setLong(3, bill.getTienMat());
            ps.setLong(4, bill.getTienCK());
            ps.setLong(5, bill.getTienGiam()); // Mới
            ps.setString(6, bill.getMaKM());   // Mới
            ps.setInt(7, bill.getMaHD());
            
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
            String sql = "DELETE FROM bill WHERE mahd = ?";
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
}