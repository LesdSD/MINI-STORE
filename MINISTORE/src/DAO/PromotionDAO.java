package DAO;

import DTO.PromotionDTO;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.sql.Date;

public class PromotionDAO {

    // Giả định bạn có lớp DatabaseConnect với phương thức getConnection và closeConnection
    // và ConnectDB là tên lớp kết nối CSDL của bạn.

    public static PromotionDAO getInstance() {
        return new PromotionDAO();
    }

    // Hàm đọc ResultSet (ReadResultSet)
    private PromotionDTO readResultSet(ResultSet rs) throws SQLException {
        PromotionDTO p = new PromotionDTO();
        p.setMaKM(rs.getString("makm"));
        p.setChuongTrinh(rs.getString("chuongtrinh"));
        
        // Đọc 2 trường LONG (Đã có ở lần sửa trước)
        p.setDieuKien(rs.getLong("dieukien"));
        p.setGiamToiDa(rs.getLong("giamtoida")); 
        
        // CẬP NHẬT 1: Đọc 3 trường String mới (Đối tượng, Sản phẩm, Combo)
        p.setDieuKienDoiTuong(rs.getString("dieuKienDoiTuong"));
        p.setDieuKienSanPham(rs.getString("dieuKienSanPham"));
        p.setDieuKienCombo(rs.getString("dieuKienCombo"));
        
        p.setPhanTram(rs.getInt("phantram"));
        p.setNgayBD(rs.getDate("ngaybd"));
        p.setNgayKT(rs.getDate("ngaykt"));
        p.setTinhTrang(rs.getString("tinhtrang"));
        return p;
    }
    
    // CẬP NHẬT: Hàm selectAll()
    public ArrayList<PromotionDTO> selectAll() {
        ArrayList<PromotionDTO> result = new ArrayList<>();
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // CẬP NHẬT SQL: Thêm 3 cột mới vào câu lệnh SELECT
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

    // CẬP NHẬT: Hàm selectById()
    public PromotionDTO selectById(String maKMCheck) {
        PromotionDTO result = null;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // CẬP NHẬT SQL: Thêm 3 cột mới vào câu lệnh SELECT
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

    // CẬP NHẬT: Hàm insert() (Tổng 11 tham số)
    public int insert(PromotionDTO km) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // CẬP NHẬT SQL: Thêm 3 cột mới vào danh sách INSERT (tổng 11 cột)
            String sql = "INSERT INTO promotion(makm, chuongtrinh, dieukien, giamtoida, phantram, ngaybd, ngaykt, tinhtrang, dieuKienDoiTuong, dieuKienSanPham, dieuKienCombo) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, km.getMaKM());
            ps.setString(2, km.getChuongTrinh());
            
            // Tham số 3, 4 (Long)
            ps.setLong(3, km.getDieuKien()); 
            ps.setLong(4, km.getGiamToiDa()); 
            
            ps.setInt(5, km.getPhanTram());
            ps.setDate(6, new java.sql.Date(km.getNgayBD().getTime()));
            ps.setDate(7, new java.sql.Date(km.getNgayKT().getTime()));
            ps.setString(8, km.getTinhTrang());
            
            // CẬP NHẬT 2: Tham số 9, 10, 11 (String)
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

    // CẬP NHẬT: Hàm update() (Tổng 10 trường set + 1 trường WHERE)
    public int update(PromotionDTO km) {
        int result = 0;
        Connection conn = null;
        try {
            conn = ConnectDB.getConnection();
            // CẬP NHẬT SQL: Thêm 3 cột mới vào lệnh SET (tổng 10 trường set)
            String sql = "UPDATE promotion SET chuongtrinh=?, dieukien=?, giamtoida=?, phantram=?, ngaybd=?, ngaykt=?, tinhtrang=?, dieuKienDoiTuong=?, dieuKienSanPham=?, dieuKienCombo=? WHERE makm=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            
            ps.setString(1, km.getChuongTrinh());
            
            // Tham số 2, 3 (Long)
            ps.setLong(2, km.getDieuKien());
            ps.setLong(3, km.getGiamToiDa());
            
            ps.setInt(4, km.getPhanTram());
            ps.setDate(5, new java.sql.Date(km.getNgayBD().getTime()));
            ps.setDate(6, new java.sql.Date(km.getNgayKT().getTime()));
            ps.setString(7, km.getTinhTrang());
            
            // CẬP NHẬT 3: Tham số 8, 9, 10 (String)
            ps.setString(8, km.getDieuKienDoiTuong());
            ps.setString(9, km.getDieuKienSanPham());
            ps.setString(10, km.getDieuKienCombo());

            ps.setString(11, km.getMaKM()); // Tham số cuối cùng: WHERE MaKM
            
            result = ps.executeUpdate();
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            ConnectDB.closeConnection(conn);
        }
        return result;
    }

    // Hàm delete() (Giữ nguyên)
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