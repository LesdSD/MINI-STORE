package DAO;

import DTO.DetailReceiptDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class DetailReceiptDAO {

    public static DetailReceiptDAO getInstance() {
        return new DetailReceiptDAO();
    }

    public ArrayList<DetailReceiptDTO> selectAll(String maPN) {
        ArrayList<DetailReceiptDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT * FROM detailreceipt WHERE mapn = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maPN);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                String maPNCu = rs.getString("mapn");
                String maNCC = rs.getString("mancc");
                String maSP = rs.getString("masp");
                String tenSP = rs.getString("tensp");
                String loaiSP = rs.getString("loaisp");
                
                // --- SỬA ĐỔI TẠI ĐÂY (INT -> LONG) ---
                long donGia = rs.getLong("dongia"); // Lấy BIGINT từ DB
                int soLuong = rs.getInt("soluong");
                String donVi = rs.getString("donvi");
                
                // Tính thành tiền (long * int = long)
                long thanhTien = donGia * soLuong;
                
                // Constructor này phải khớp với DTO bạn vừa sửa (có long)
                DetailReceiptDTO p = new DetailReceiptDTO(maPNCu, maNCC, maSP, tenSP, loaiSP, donGia, soLuong, donVi, thanhTien);
                result.add(p);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int insert(DetailReceiptDTO detailReceipt) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "INSERT INTO detailreceipt(mapn, mancc, masp, tensp, loaisp, dongia, soluong, donvi) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, detailReceipt.getMaPN());
            ps.setString(2, detailReceipt.getMaNCC());
            ps.setString(3, detailReceipt.getMaSP());
            ps.setString(4, detailReceipt.getTenSP());
            ps.setString(5, detailReceipt.getLoaiSP());
            
            // --- SỬA ĐỔI TẠI ĐÂY (setLong) ---
            ps.setLong(6, detailReceipt.getDonGia()); 
            
            ps.setInt(7, detailReceipt.getSoLuong());
            ps.setString(8, detailReceipt.getDonVi());
            
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int update(DetailReceiptDTO detailReceipt) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "UPDATE detailreceipt SET mancc=?, tensp=?, loaisp=?, dongia=?, soluong=?, donvi=? WHERE mapn=? AND masp=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, detailReceipt.getMaNCC());
            ps.setString(2, detailReceipt.getTenSP());
            ps.setString(3, detailReceipt.getLoaiSP());
            
            // --- SỬA ĐỔI TẠI ĐÂY (setLong) ---
            ps.setLong(4, detailReceipt.getDonGia());
            
            ps.setInt(5, detailReceipt.getSoLuong());
            ps.setString(6, detailReceipt.getDonVi());
            
            // WHERE clause
            ps.setString(7, detailReceipt.getMaPN());
            ps.setString(8, detailReceipt.getMaSP());
            
            result = ps.executeUpdate();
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
            String sql = "DELETE FROM detailreceipt WHERE mapn = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maPN);
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
}