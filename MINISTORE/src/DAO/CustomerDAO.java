package DAO;

import DTO.CustomerDTO;
import java.sql.*;
import java.util.ArrayList;

public class CustomerDAO {
    public static CustomerDAO getInstance() { return new CustomerDAO(); }

    public ArrayList<CustomerDTO> selectAll() {
        ArrayList<CustomerDTO> result = new ArrayList<>();
        try (Connection conn = ConnectDB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM khachhang");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // Database lưu số (int), nhưng DTO dùng String nên ta ép kiểu sang String
                // String.valueOf(rs.getInt("makh")) giúp lấy số 1, 2... thành chuỗi "1", "2"
                result.add(new CustomerDTO(
                    String.valueOf(rs.getInt("makh")), 
                    rs.getString("hokh"), rs.getString("tenkh"), 
                    rs.getString("sdt"), rs.getLong("tongchitieu"), rs.getString("loaiKH")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    public CustomerDTO selectById(String id) {
        try (Connection conn = ConnectDB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM khachhang WHERE makh=?");
            ps.setInt(1, Integer.parseInt(id)); // Chuyển chuỗi id thành số để tìm
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new CustomerDTO(
                    String.valueOf(rs.getInt("makh")), 
                    rs.getString("hokh"), rs.getString("tenkh"), 
                    rs.getString("sdt"), rs.getLong("tongchitieu"), rs.getString("loaiKH")
                );
            }
        } catch (Exception e) { e.printStackTrace(); }
        return null;
    }

    // --- SỬA LẠI HÀM INSERT (QUAN TRỌNG) ---
    public int insert(CustomerDTO kh) {
        try (Connection conn = ConnectDB.getConnection()) {
            // Bỏ cột 'makh' trong câu lệnh INSERT
            String sql = "INSERT INTO khachhang(hokh, tenkh, sdt, tongchitieu, loaiKH) VALUES (?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kh.getHoKH()); 
            ps.setString(2, kh.getTenKH());
            ps.setString(3, kh.getSdt()); 
            ps.setLong(4, kh.getTongChiTieu()); 
            ps.setString(5, kh.getLoaiKH());
            return ps.executeUpdate();
        } catch (Exception e) { 
            e.printStackTrace();
            return 0; 
        }
    }

    public int update(CustomerDTO kh) {
        try (Connection conn = ConnectDB.getConnection()) {
            String sql = "UPDATE khachhang SET hokh=?, tenkh=?, sdt=?, tongchitieu=?, loaiKH=? WHERE makh=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kh.getHoKH()); 
            ps.setString(2, kh.getTenKH()); 
            ps.setString(3, kh.getSdt());
            ps.setLong(4, kh.getTongChiTieu()); 
            ps.setString(5, kh.getLoaiKH()); 
            
            // Chuyển mã KH về số nguyên để tìm
            ps.setInt(6, Integer.parseInt(kh.getMaKH()));
            return ps.executeUpdate();
        } catch (Exception e) { return 0; }
    }
    
    public int delete(String maKH) {
        try (Connection conn = ConnectDB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM khachhang WHERE makh=?");
            ps.setInt(1, Integer.parseInt(maKH));
            return ps.executeUpdate();
        } catch (Exception e) { return 0; }
    }
}