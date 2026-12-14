import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataManager {
    private static final String DB_FILE = "database.txt";

    // Ensures database.txt exists with a default admin
    private static void initDatabase() {
        File file = new File(DB_FILE);
        if (!file.exists()) {
            List<User> users = new ArrayList<>();
            users.add(new User("admin", "admin123", "ADMIN"));
            saveDatabase(users, new ArrayList<>());
        }
    }

    // Saves everything into one readable central file
    private static void saveDatabase(List<User> users, List<Booking> bookings) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(DB_FILE))) {
            bw.write("=== USERS (USER|username|password|role) ===");
            bw.newLine();
            for (User u : users) {
                bw.write("USER|" + u.getUsername() + "|" + u.getPassword() + "|" + u.getRole());
                bw.newLine();
            }
            bw.newLine();
            bw.write("=== BOOKINGS (BOOKING|id|user|package|guests|base|discount%|final|payment|status) ===");
            bw.newLine();
            for (Booking b : bookings) {
                bw.write(b.toFileString());
                bw.newLine();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // --- USER METHODS ---
    public static List<User> loadUsers() {
        initDatabase();
        List<User> users = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DB_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("USER|")) {
                    String[] p = line.split("\\|");
                    if (p.length == 4) {
                        users.add(new User(p[1], p[2], p[3]));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return users;
    }

    public static void saveUser(User user) {
        List<User> users = loadUsers();
        List<Booking> bookings = loadBookings();
        users.add(user);
        saveDatabase(users, bookings);
    }

    public static User authenticate(String username, String password) {
        for (User u : loadUsers()) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                return u;
            }
        }
        return null;
    }

    // --- BOOKING METHODS ---
    public static List<Booking> loadBookings() {
        initDatabase();
        List<Booking> bookings = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(DB_FILE))) {
            String line;
            while ((line = br.readLine()) != null) {
                if (line.startsWith("BOOKING|")) {
                    String[] p = line.split("\\|");
                    if (p.length == 10) {
                        bookings.add(new Booking(
                                p[1], p[2], p[3],
                                Integer.parseInt(p[4]),
                                Double.parseDouble(p[5]),
                                Double.parseDouble(p[6]),
                                p[8], p[9]
                        ));
                    }
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return bookings;
    }

    public static void saveAllBookings(List<Booking> bookings) {
        List<User> users = loadUsers();
        saveDatabase(users, bookings);
    }

    public static void addBooking(Booking booking) {
        List<Booking> bookings = loadBookings();
        bookings.add(booking);
        saveAllBookings(bookings);
    }
}
