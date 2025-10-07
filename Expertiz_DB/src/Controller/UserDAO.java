package Controller;

import model.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    // Kullanıcıları filtreli listeleme
    public List<User> getUsers(String search, String roleFilter, String is_activiteFilter) throws SQLException {
        List<User> list = new ArrayList<>();
        StringBuilder query = new StringBuilder("SELECT * FROM users WHERE 1=1");

        if (search != null && !search.trim().isEmpty()) {
            query.append(" AND ( username ILIKE ? OR full_name ILIKE ?)");
        }
        if (roleFilter != null && !roleFilter.equalsIgnoreCase("ALL")) {
            query.append(" AND role = ?");
        }
        if (is_activiteFilter != null && !is_activiteFilter.equalsIgnoreCase("ALL")) {
            query.append(" AND is_activite = ?");
        }

        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query.toString())) {

            int index = 1;
            if (search != null && !search.trim().isEmpty()) {
                ps.setString(index++, "%" + search + "%");
                ps.setString(index++, "%" + search + "%");
            }
            if (roleFilter != null && !roleFilter.equalsIgnoreCase("ALL")) {
                ps.setString(index++, roleFilter);
            }
            if (is_activiteFilter != null && !is_activiteFilter.equalsIgnoreCase("ALL")) {
                ps.setString(index++, is_activiteFilter);
            }

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                User u = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("tc_no"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("role"),
                        rs.getBoolean("is_activite"),
                        rs.getTimestamp("created_at")
                );
                list.add(u);
            }
        }
        return list;
    }

    public User getUserById(int id) {
        User user = null;
        String query = "SELECT id, username, full_name, tc_no, email, phone, role, is_activite, created_at FROM users WHERE id = ?";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                user = new User(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("full_name"),   
                        rs.getString("tc_no"),
                        rs.getString("email"),
                        rs.getString("phone"),
                        rs.getString("role"),
                        rs.getBoolean("is_activite"),
                        rs.getTimestamp("created_at")
                );
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return user;
    }

    public boolean isUsernameUnique(String username, Integer excludeId) throws SQLException {
        String query = "SELECT id FROM users WHERE username = ?";
        if (excludeId != null) {
            query += " AND id <> ?";
        }

        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, username);
            if (excludeId != null) {
                ps.setInt(2, excludeId);
            }
            ResultSet rs = ps.executeQuery();
            return !rs.next();
        }
    }

    public int insertUser(User user, String passwordHash, String salt) throws SQLException {
        String query = "INSERT INTO users ( username, full_name, tc_no, email, phone, password, salt, role, is_activite) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

        	ps.setString(1, user.getusername());
            ps.setString(2, user.getfullname());
            ps.setString(3, user.gettcno());
            ps.setString(4, user.getposta());
            ps.setString(5, user.gettel());
            ps.setString(6, passwordHash);
            ps.setString(7, salt);
            ps.setString(8, user.getrole());
            ps.setBoolean(9, user.getis_activite()); // personel için false gönderilmeli

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                } else {
                    throw new SQLException("Kullanıcı eklenmesine rağmen ID alınamadı.");
                }
            }
        }
    }

    public boolean updateUser(User user) throws SQLException {
        String query = "UPDATE users SET username=?, full_name=?, email=?, phone=?, role=?, is_activite=? WHERE id=?";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
        	 ps.setString(1, user.getusername());
            ps.setString(2, user.getfullname());
            ps.setString(3, user.getposta());
            ps.setString(4, user.gettel());
            ps.setString(5, user.getrole());
            ps.setBoolean(6, user.getis_activite());
            ps.setInt(7, user.getid());
            return ps.executeUpdate() > 0;
        }
    }


    public boolean deleteUser(int id) {
        String query = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {

            ps.setInt(1, id);
            return ps.executeUpdate() > 0;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }


    public boolean resetPassword(int id, String newPasswordHash, String salt) throws SQLException {
        String query = "UPDATE users SET password=?, salt=? WHERE id=?";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setString(1, newPasswordHash);
            ps.setString(2, salt);
            ps.setInt(3, id);
            return ps.executeUpdate() > 0;
        }
    }


    public boolean updateStatus(int id, boolean isActive) {
        String query = "UPDATE users SET is_activite=? WHERE id=?";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(query)) {
            ps.setBoolean(1, isActive);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }



    public User login(String username, String passwordHash) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ? AND is_activite = true";
        try (Connection conn = DB_Connection.connect();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, passwordHash);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                    rs.getInt("id"),
                    rs.getString("username"),
                    rs.getString("full_name"),
                    rs.getString("tc_no"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("role"),
                    rs.getBoolean("is_activite"),
                    rs.getTimestamp("created_at")
                );
            }
        }
        return null;
    }
}
