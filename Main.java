import java.util.ArrayList;
import java.util.Scanner;
import org.communityapp.data.SecurityUtils;

public class Main {

    public static void main(String[] args) {
        UserDAO dao = new UserDAO();
        Scanner scanner = new Scanner(System.in);
        LegacyUser currentUser = null;

        while (true) {
            System.out.print("\nChoose ('login', 'register', 'volumes', 'setrole', or 'quit'): ");
            String action = scanner.nextLine().trim().toLowerCase();

            if (action.equals("quit")) {
                break;
            }

            if (action.equals("volumes")) {
                if (currentUser == null) {
                    System.out.println("You must be signed in to view the Blue Lock volume lineup.");
                } else {
                    ArrayList<String> volumes = dao.getAllVolumes(currentUser);
                    System.out.println("=== BLUE LOCK VOLUME LINEUP ===");
                    for (String v : volumes) {
                        System.out.println(v);
                    }
                }

            } else if (action.equals("setrole")) {
                String callerRole = (currentUser != null) ? currentUser.getUserRole() : "guest";
                System.out.print("Target username: ");
                String targetUser = scanner.nextLine();
                System.out.print("New role (admin / volunteer / user): ");
                String newRole = scanner.nextLine();

                boolean updated = dao.updateUserRole(callerRole, targetUser, newRole);
                System.out.println(updated ? "Role updated!" : "Role update blocked or failed.");

            } else if (action.equals("login")) {
                System.out.print("Username: ");
                String username = scanner.nextLine();
                System.out.print("Password: ");
                String password = scanner.nextLine();

                currentUser = dao.authenticateUser(username, password);
                System.out.println(currentUser != null
                    ? "Logged in as: " + currentUser
                    : "Login failed.");

            } else if (action.equals("register")) {
                System.out.print("Username: ");
                String username = scanner.nextLine();
                System.out.print("Password / hash: ");
                String passwordHash = scanner.nextLine();
                System.out.print("Email: ");
                String email = scanner.nextLine();
                System.out.print("Role (user / volunteer / admin): ");
                String role = scanner.nextLine();

                boolean created = dao.registerUser(new LegacyUser(username, passwordHash, email, role));
                System.out.println(created ? "Registered!" : "Registration rejected/failed.");
            }
        }

        scanner.close();
        System.out.println("Exiting.");
    }
}