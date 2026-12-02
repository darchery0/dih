
import java.sql.Connection;
import java.sql.Statement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

import org.communityapp.data.DatabaseConnection;

public class UserDAO {

    public static ArrayList<LegacyUser> getAllUsers() {

        ArrayList<LegacyUser> users = new ArrayList<>();

        String sql = "SELECT * FROM users";

        // Lesson 4: Automatically close database resources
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
}
public User authenticateUser(String username, String password) {
    String sql = "SELECT user_id, username, password_hash, email, user_role FROM users WHERE username = ? AND password_hash = ?";

    try (Connection conn = DatabaseConnection.getConnection();
         PreparedStatement pstmt = conn.prepareStatement(sql)) {

        // Bind user inputs safely to '?' placeholders (1-indexed!)
        pstmt.setString(1, username);
        pstmt.setString(2, password);

        try (ResultSet rs = pstmt.executeQuery()) {
            if (rs.next()) {
                return new User(
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("password_hash"),
                    rs.getString("email"),
                    rs.getString("user_role")
                );
            }
        }
    } catch (SQLException e) {
        System.err.println("Authentication Error: " + e.getMessage());
    }
    return null; // Returns null if credentials don't match
}
