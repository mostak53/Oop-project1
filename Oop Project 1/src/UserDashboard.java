import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class UserDashboard extends JFrame {
    private User currentUser;
    private JComboBox<String> packageBox;
    private JTextField guestsField;
    private JComboBox<String> discountBox;
    private JComboBox<String> paymentBox;
    private JLabel costLabel;
    private DefaultTableModel tableModel;

    public UserDashboard(User user) {
        this.currentUser = user;
        setTitle("User Dashboard - Welcome " + user.getUsername());
        setSize(800, 520);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        // Top Booking Form
        JPanel formPanel = new JPanel(new GridLayout(6, 2, 10, 8));
        formPanel.setBorder(BorderFactory.createTitledBorder("Book a Wedding Event"));

        String[] packages = {
                "Holud Night (50,000 BDT)",
                "Wedding Ceremony (100,000 BDT)",
                "Reception (80,000 BDT)",
                "Full Wedding Package (200,000 BDT)"
        };
        String[] discounts = {
                "No Discount (0%)",
                "Early Bird (10%)",
                "Seasonal Offer (15%)",
                "VIP Member (20%)"
        };

        packageBox = new JComboBox<>(packages);
        guestsField = new JTextField("100");
        discountBox = new JComboBox<>(discounts);
        paymentBox = new JComboBox<>(new String[]{"bKash", "Nagad", "Rocket"});
        costLabel = new JLabel("Final Cost: 0 BDT");
        costLabel.setFont(new Font("Arial", Font.BOLD, 14));

        formPanel.add(new JLabel("Select Package:"));
        formPanel.add(packageBox);
        formPanel.add(new JLabel("Number of Guests (500 BDT/guest):"));
        formPanel.add(guestsField);
        formPanel.add(new JLabel("Discount Offer:"));
        formPanel.add(discountBox);
        formPanel.add(new JLabel("Payment Method:"));
        formPanel.add(paymentBox);

        JButton calcBtn = new JButton("Calculate Cost");
        JButton bookBtn = new JButton("Pay & Book");
        calcBtn.addActionListener(e -> updateCost());
        bookBtn.addActionListener(e -> handleBooking());

        formPanel.add(calcBtn);
        formPanel.add(costLabel);
        formPanel.add(bookBtn);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });
        formPanel.add(logoutBtn);

        add(formPanel, BorderLayout.NORTH);

        // Bottom Table: User's Bookings
        String[] cols = {"ID", "Package", "Guests", "Discount", "Final Cost (BDT)", "Payment", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        JTable table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        updateCost();
        loadUserBookings();
        setVisible(true);
    }

    private double getBaseCost() {
        int basePrice = switch (packageBox.getSelectedIndex()) {
            case 0 -> 50000;
            case 1 -> 100000;
            case 2 -> 80000;
            default -> 200000;
        };
        int guests;
        try {
            guests = Integer.parseInt(guestsField.getText().trim());
            if (guests < 0) guests = 0;
        } catch (NumberFormatException e) {
            guests = 0;
        }
        return basePrice + (guests * 500.0);
    }

    private double getDiscountPercent() {
        return switch (discountBox.getSelectedIndex()) {
            case 1 -> 10.0;
            case 2 -> 15.0;
            case 3 -> 20.0;
            default -> 0.0;
        };
    }

    private void updateCost() {
        double base = getBaseCost();
        double disc = getDiscountPercent();
        double finalCost = base - (base * disc / 100.0);
        costLabel.setText("Final Cost: " + String.format("%.0f", finalCost) + " BDT (" + (int) disc + "% off)");
    }

    private void handleBooking() {
        int guests;
        try {
            guests = Integer.parseInt(guestsField.getText().trim());
            if (guests <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Enter a valid number of guests.");
            return;
        }

        double base = getBaseCost();
        double disc = getDiscountPercent();
        double finalCost = base - (base * disc / 100.0);

        String method = (String) paymentBox.getSelectedItem();
        String phone = JOptionPane.showInputDialog(this,
                "Enter your " + method + " account number to pay " + String.format("%.0f", finalCost) + " BDT:");
        if (phone == null || phone.trim().isEmpty()) return;

        String otp = JOptionPane.showInputDialog(this, "Enter OTP sent to " + phone + ":");
        if (otp == null || otp.trim().isEmpty()) return;

        String id = "BK" + (System.currentTimeMillis() % 10000);
        String pkg = ((String) packageBox.getSelectedItem()).split(" \\(")[0];

        Booking booking = new Booking(id, currentUser.getUsername(), pkg, guests, base, disc, method, "Pending");
        DataManager.addBooking(booking);

        JOptionPane.showMessageDialog(this, "Payment successful via " + method + "! Booking ID: " + id);
        loadUserBookings();
    }

    private void loadUserBookings() {
        tableModel.setRowCount(0);
        List<Booking> all = DataManager.loadBookings();
        for (Booking b : all) {
            if (b.getUsername().equals(currentUser.getUsername())) {
                tableModel.addRow(new Object[]{
                        b.getBookingId(), b.getPackageName(), b.getGuests(),
                        (int) b.getDiscountPercent() + "%",
                        String.format("%.0f", b.getFinalCost()),
                        b.getPaymentMethod(), b.getStatus()
                });
            }
        }
    }
}
