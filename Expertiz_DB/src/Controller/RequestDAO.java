package Controller;
import java.sql.*;
import java.util.*;


public class RequestDAO {

	private Connection conn;
	
	public RequestDAO() {
	this.conn = conn;	
	}
	
	// tüm talepleri listeleme
	
	public List<Object[]> getAllRequests() {
	    List<Object[]> list = new ArrayList<>();
	    String query = "SELECT id, customer_id, title, status,created_at FROM expertise_requests";

	    try (Connection conn = DB_Connection.connect();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(query)) {

	        while (rs.next()) {
	            Object[] row = new Object[5];
	            row[0] = rs.getInt("id");
	            row[1] = rs.getString("customer_id");
	            row[2] = rs.getString("title");
	            row[3] = rs.getString("status");
	            row[4] = rs.getTimestamp("created_at");
	            list.add(row);
	        }

	    } catch (Exception e) {
	        e.printStackTrace();
	    }

	    return list;
	}

	public static String getDescriptionById(int requestId) {
        String description = "";
        String sql = "SELECT description FROM expertise_requests WHERE id = ?"; 
        try (Connection conn = DB_Connection.connect();
             PreparedStatement pst = conn.prepareStatement(sql)) {
            pst.setInt(1, requestId);
            ResultSet rs = pst.executeQuery();
            if (rs.next()) {
                description = rs.getString("description");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return description;
    }

	
	public static void updateStatus(int requestId, String newStatus) {
		String sql = "Update expertise_requests set status =? where id=?";
		try(Connection conn = DB_Connection.connect();
				PreparedStatement stmt = conn.prepareStatement(sql)){
			stmt.setString(1, newStatus);
			stmt.setInt(2, requestId);
			stmt.executeUpdate();
			System.out.println("Durum güncellendi: "+  newStatus);
		}catch(SQLException e) {
			e.printStackTrace();
		}
	}
}
