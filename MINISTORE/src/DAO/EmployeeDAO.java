package DAO;

import DTO.EmployeeDTO;
import java.sql.*;
import java.util.ArrayList;

public class EmployeeDAO {
    
    public ArrayList<EmployeeDTO> selectAll() {
        ArrayList<EmployeeDTO> result = new ArrayList<>();
        try (Connection conn = ConnectDB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("SELECT * FROM nhanvien");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                // Chuyển int từ DB thành String cho DTO
                String maNV = String.valueOf(rs.getInt("manv"));
                result.add(new EmployeeDTO(
                    maNV, 
                    rs.getString("ho"), 
                    rs.getString("ten"), 
                    rs.getString("gioitinh"), 
                    rs.getString("sdt"), 
                    rs.getString("diachi")
                ));
            }
        } catch (Exception e) { e.printStackTrace(); }
        return result;
    }

    // --- SỬA INSERT: KHÔNG TRUYỀN MÃ NV ---
    public int insert(EmployeeDTO nv) {
        try (Connection conn = ConnectDB.getConnection()) {
            String sql = "INSERT INTO nhanvien(ho, ten, gioitinh, sdt, diachi) VALUES (?,?,?,?,?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nv.getHo());
            ps.setString(2, nv.getTen());
            ps.setString(3, nv.getGioiTinh());
            ps.setString(4, nv.getSDT());
            ps.setString(5, nv.getDiaChi());
            return ps.executeUpdate();
        } catch (Exception e) { return 0; }
    }

    public int update(EmployeeDTO nv) {
        try (Connection conn = ConnectDB.getConnection()) {
            String sql = "UPDATE nhanvien SET ho=?, ten=?, gioitinh=?, sdt=?, diachi=? WHERE manv=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nv.getHo());
            ps.setString(2, nv.getTen());
            ps.setString(3, nv.getGioiTinh());
            ps.setString(4, nv.getSDT());
            ps.setString(5, nv.getDiaChi());
            // Chuyển String mã NV về int để tìm trong DB
            ps.setInt(6, Integer.parseInt(nv.getMaNV()));
            return ps.executeUpdate();
        } catch (Exception e) { return 0; }
    }

    public int delete(String maNV) {
        try (Connection conn = ConnectDB.getConnection()) {
            PreparedStatement ps = conn.prepareStatement("DELETE FROM nhanvien WHERE manv=?");
            ps.setInt(1, Integer.parseInt(maNV));
            return ps.executeUpdate();
        } catch (Exception e) { return 0; }
    }
}