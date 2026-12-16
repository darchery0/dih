import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

import org.communityapp.data.DatabaseConnection;
import org.communityapp.data.SecurityUtils;

public class UserDAO {

    public static ArrayList<LegacyUser> getAllUsers() {
        ArrayList<LegacyUser> users = new ArrayList<>();
        String sql = "SELECT id, username, email, role FROM users";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return users;
            }

            try (
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(sql)
            ) {
                while (rs.next()) {
                    LegacyUser user = new LegacyUser(
                        rs.getInt("id"),
                        rs.getString("username"),
                        rs.getString("email"),
                        rs.getString("role")
                    );
                    users.add(user);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving users: " + e.getMessage());
        }

        return users;
    }

    public LegacyUser authenticateUser(String username, String password) {
        String sql = "SELECT id, username, password_hash, email, role " +
                     "FROM users WHERE username = ? AND password_hash = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                return null;
            }

            try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
                pstmt.setString(1, username);
                pstmt.setString(2, password);

                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        return new LegacyUser(
                            rs.getInt("id"),
                            rs.getString("username"),
                            rs.getString("password_hash"),
                            rs.getString("email"),
                            rs.getString("role")
                        );
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Authentication Error: " + e.getMessage());
        }

        return null;
    }
public boolean registerUser(LegacyUser user) {
    if (user == null) {
        System.err.println("Registration Rejected: User cannot be null.");
        return false;
    }

    String role = SecurityUtils.sanitize(user.getUserRole());
    if (role.isEmpty()) {
        role = "user";
    }

    if (!SecurityUtils.isValidInput(user.getUsername(), 30) ||
        !SecurityUtils.isValidInput(user.getPasswordHash(), 64) ||
        !SecurityUtils.isValidInput(user.getEmail(), 50) ||
        !SecurityUtils.isValidInput(role, 30)) {
        System.err.println("Registration Rejected: Invalid or empty user fields.");
        return false;
    }

    String sql = "INSERT INTO users (username, password_hash, email, role) VALUES (?, ?, ?, ?)";

    try (Connection conn = DatabaseConnection.getConnection()) {
        if (conn == null) {
            return false;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, SecurityUtils.sanitize(user.getUsername()));
            pstmt.setString(2, user.getPasswordHash());
            pstmt.setString(3, SecurityUtils.sanitize(user.getEmail()));
            pstmt.setString(4, role);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    } catch (SQLException e) {
        System.err.println("Registration Error (Duplicate username/email?): " + e.getMessage());
        return false;
    }
}

// Admin-only helper: validates role input before executing parameterized UPDATE
public boolean updateUserRole(String adminRole, String targetUsername, String newRole) {
    if (adminRole == null || !adminRole.trim().equalsIgnoreCase("admin")) {
        System.err.println("Access Denied: Only admins can change user roles.");
        return false;
    }

    String cleanUsername = SecurityUtils.sanitize(targetUsername);
    String cleanRole = SecurityUtils.sanitize(newRole).toLowerCase();

    if (!SecurityUtils.isValidInput(cleanUsername, 30) ||
        !SecurityUtils.isValidInput(cleanRole, 20)) {
        System.err.println("Role Update Rejected: Invalid username or role.");
        return false;
    }

    if (!cleanRole.equals("admin") && !cleanRole.equals("volunteer") && !cleanRole.equals("user")) {
        System.err.println("Role Update Rejected: Role must be admin, volunteer, or user.");
        return false;
    }

    String sql = "UPDATE users SET role = ? WHERE username = ?";

    try (Connection conn = DatabaseConnection.getConnection()) {
        if (conn == null) {
            return false;
        }

        try (PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, cleanRole);
            pstmt.setString(2, cleanUsername);

            int rowsAffected = pstmt.executeUpdate();
            return rowsAffected > 0;
        }
    } catch (SQLException e) {
        System.err.println("Role Update Error: " + e.getMessage());
        return false;
    }
}

// Viewable catalog data for users: returns formatted Blue Lock volume lines
public ArrayList<String> getAllVolumes() {
    ArrayList<String> volumes = new ArrayList<>();
    String sql = "SELECT volume_number, title, arc, status FROM blue_lock_volumes ORDER BY volume_number ASC";

    try (Connection conn = DatabaseConnection.getConnection()) {
        if (conn == null) {
            return volumes;
        }

        try (
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                String line = "Vol. " + rs.getInt("volume_number") +
                              " — \"" + rs.getString("title") + "\"" +
                              " [" + rs.getString("arc") + " | " + rs.getString("status") + "]";
                volumes.add(line);
            }
        }
    } catch (SQLException e) {
        System.err.println("Error loading Blue Lock volumes: " + e.getMessage());
    }

    return volumes;
}

// Viewable catalog data: requires a signed-in user
public ArrayList<String> getAllVolumes(LegacyUser currentUser) {
    ArrayList<String> volumes = new ArrayList<>();

    if (currentUser == null) {
        System.err.println("Access Denied: Please log in first to view manga volumes.");
        return volumes;
    }

    String sql = "SELECT series, volume_number, title, arc, status " +
                 "FROM manga_volumes ORDER BY series ASC, volume_number ASC";

    try (Connection conn = DatabaseConnection.getConnection()) {
        if (conn == null) {
            return volumes;
        }

        try (
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql)
        ) {
            while (rs.next()) {
                String line = "[" + rs.getString("series") + "] Vol. " + rs.getInt("volume_number") +
                              " — \"" + rs.getString("title") + "\"" +
                              " (" + rs.getString("arc") + " | " + rs.getString("status") + ")";
                volumes.add(line);
            }
        }
    } catch (SQLException e) {
        System.err.println("Error loading manga volumes: " + e.getMessage());
    }

    return volumes;
}

}