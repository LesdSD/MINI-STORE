package DAO;

import DTO.PromotionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class PromotionDAO {

    public static PromotionDAO getInstance() {
        return new PromotionDAO();
    }

    private PromotionDTO readResultSet(ResultSet rs) throws SQLException {
        PromotionDTO p = new PromotionDTO();
        p.setMaKM(rs.getString("makm"));
        p.setChuongTrinh(rs.getString("chuongtrinh"));
        
        p.setDieuKien(rs.getLong("dieukien"));
        p.setGiamToiDa(rs.getLong("giamtoida")); 
        
        p.setDieuKienDoiTuong(rs.getString("dieuKienDoiTuong"));
        p.setDieuKienSanPham(rs.getString("dieuKienSanPham"));
        p.setDieuKienCombo(rs.getString("dieuKienCombo"));
        
        p.setPhanTram(rs.getInt("phantram"));
        p.setNgayBD(rs.getDate("ngaybd"));
        p.setNgayKT(rs.getDate("ngaykt"));
        p.setTinhTrang(rs.getString("tinhtrang"));
        return p;
    }
    
    public ArrayList<PromotionDTO> selectAll() {
        ArrayList<PromotionDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT makm, chuongtrinh, dieukien, giamtoida, phantram, ngaybd, ngaykt, tinhtrang, dieuKienDoiTuong, dieuKienSanPham, dieuKienCombo FROM promotion";
            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                result.add(readResultSet(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public PromotionDTO selectById(String maKMCheck) {
        PromotionDTO result = null;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "SELECT makm, chuongtrinh, dieukien, giamtoida, phantram, ngaybd, ngaykt, tinhtrang, dieuKienDoiTuong, dieuKienSanPham, dieuKienCombo FROM promotion WHERE makm = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maKMCheck);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                result = readResultSet(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int insert(PromotionDTO km) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "INSERT INTO promotion(makm, chuongtrinh, dieukien, giamtoida, phantram, ngaybd, ngaykt, tinhtrang, dieuKienDoiTuong, dieuKienSanPham, dieuKienCombo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, km.getMaKM());
            ps.setString(2, km.getChuongTrinh());
            
            ps.setLong(3, km.getDieuKien()); 
            ps.setLong(4, km.getGiamToiDa()); 
            
            ps.setInt(5, km.getPhanTram());
            ps.setDate(6, new java.sql.Date(km.getNgayBD().getTime()));
            ps.setDate(7, new java.sql.Date(km.getNgayKT().getTime()));
            ps.setString(8, km.getTinhTrang());
            
            ps.setString(9, km.getDieuKienDoiTuong());
            ps.setString(10, km.getDieuKienSanPham());
            ps.setString(11, km.getDieuKienCombo());
            
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int update(PromotionDTO km) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "UPDATE promotion SET chuongtrinh=?, dieukien=?, giamtoida=?, phantram=?, ngaybd=?, ngaykt=?, tinhtrang=?, dieuKienDoiTuong=?, dieuKienSanPham=?, dieuKienCombo=? WHERE makm=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, km.getChuongTrinh());
            
            ps.setLong(2, km.getDieuKien());
            ps.setLong(3, km.getGiamToiDa());
            
            ps.setInt(4, km.getPhanTram());
            ps.setDate(5, new java.sql.Date(km.getNgayBD().getTime()));
            ps.setDate(6, new java.sql.Date(km.getNgayKT().getTime()));
            ps.setString(7, km.getTinhTrang());
            
            ps.setString(8, km.getDieuKienDoiTuong());
            ps.setString(9, km.getDieuKienSanPham());
            ps.setString(10, km.getDieuKienCombo());

            ps.setString(11, km.getMaKM()); 
            
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    public int delete(String maKM) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            String sql = "DELETE FROM promotion WHERE makm = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, maKM);
            
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }
}