package Controller;
import java.sql.*;
import java.util.*;
public class ExpertizDAO {
    private Connection conn;

    public ExpertizDAO(Connection conn) {
        this.conn = conn;
    }

    // Expertiz ekleme
    public boolean ekleExpertiz(Expertiz expertiz) {
        String sql = "INSERT INTO expertise_requests (customer_id, title, description, status, created_at) " +
                     "VALUES (?, ?, ?, ?, ?, ?)";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, expertiz.getCustomerId());
            pstmt.setString(2, expertiz.getTitle());
            pstmt.setString(3, expertiz.getDescription());
            pstmt.setString(3, expertiz.getstatus());
            pstmt.setString(6, expertiz.getCreatedAt());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Expertizleri listeleme
    public List<Expertiz> listeleExpertizler() {
        List<Expertiz> expertizListesi = new ArrayList<>();
        String sql = "SELECT id, customer_id, title, description, status, created_at FROM expertise_requests";

        try (PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Expertiz expertiz = new Expertiz(
                    rs.getInt("id"),
                    rs.getInt("customer_id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getString("status"),
                    rs.getString("created_at")
                );
                expertizListesi.add(expertiz);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return expertizListesi;
    }

    public boolean guncelleExpertiz(Expertiz expertiz) {
        String sql = "UPDATE expertise_requests SET title = ?, description = ?, status = ? WHERE id = ?";
        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, expertiz.getTitle());
            pstmt.setString(2, expertiz.getDescription());
            pstmt.setString(3, expertiz.getstatus());
            pstmt.setInt(5, expertiz.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        } catch (SQLException e) {
            e.printStackTrace();
            return false;
        }
    }
    public boolean silExpertiz(int id) {
    	String sql = "DELETE FROM expertise_requests WHERE id = ?";
    	try(PreparedStatement pstmt = conn.prepareStatement(sql)){
    		pstmt.setInt(1, id);
    		int affectedRows = pstmt.executeUpdate();
    		return affectedRows >0;
    		
    	}catch(SQLException e) {
    		e.printStackTrace();
    		return false;
    	}
    }
}
