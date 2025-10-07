package Controller;
import java.sql.*;

public class ReportsDAO {
	public int[] getRequestStatusCounts() {
	    int[] counts = new int[3]; 
	    String query = "SELECT status, COUNT(*) as count FROM expertise_requests GROUP BY status";

	    try (Connection conn = DB_Connection.connect();
	         Statement stmt = conn.createStatement();
	         ResultSet rs = stmt.executeQuery(query)) {

	        while (rs.next()) {
	            String status = rs.getString("status");
	            int count = rs.getInt("count");

	            if ("Onaylandı".equalsIgnoreCase(status)) {
	                counts[0] = count;
	            } else if ("Reddedildi".equalsIgnoreCase(status)) {
	                counts[1] = count;
	            } else if ("Beklemede".equalsIgnoreCase(status)) {
	                counts[2] = count;
	            }
	        }

	    } catch (SQLException e) {
	        e.printStackTrace();
	    }

	    return counts;
	}
}
