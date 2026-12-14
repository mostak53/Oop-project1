import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class AdminDashboard extends JFrame {
    private DefaultTableModel tableModel;
    private JTable table;

    public AdminDashboard(User admin) {
        setTitle("Admin Dashboard - Wedding Management System");
        setSize(850, 450);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));

        JLabel header = new JLabel("All Wedding Bookings (Central Database)", SwingConstants.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 18));
        header.setBorder(BorderFactory.createEmptyBorder(10, 0, 5, 0));
        add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Customer", "Package", "Guests", "Discount", "Final Cost (BDT)", "Payment", "Status"};
        tableModel = new DefaultTableModel(cols, 0);
        table = new JTable(tableModel);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 10));
        JButton approveBtn = new JButton("Approve Selected");
        JButton discountBtn = new JButton("Apply Discount");
        JButton deleteBtn = new JButton("Delete Selected");
        JButton logoutBtn = new JButton("Logout");

        approveBtn.addActionListener(e -> updateStatus("Approved"));
        discountBtn.addActionListener(e -> applyDiscount());
        deleteBtn.addActionListener(e -> deleteSelected());
        logoutBtn.addActionListener(e -> {
            dispose();
            new LoginFrame();
        });

        btnPanel.add(approveBtn);
        btnPanel.add(discountBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(logoutBtn);
        add(btnPanel, BorderLayout.SOUTH);

        loadAllBookings();
        setVisible(true);
    }

    private void loadAllBookings() {
        tableModel.setRowCount(0);
        for (Booking b : DataManager.loadBookings()) {
            tableModel.addRow(new Object[]{
                    b.getBookingId(), b.getUsername(), b.getPackageName(), b.getGuests(),
                    (int) b.getDiscountPercent() + "%",
                    String.format("%.0f", b.getFinalCost()),
                    b.getPaymentMethod(), b.getStatus()
            });
        }
    }

    private void updateStatus(String newStatus) {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking first.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        List<Booking> bookings = DataManager.loadBookings();
        for (Booking b : bookings) {
            if (b.getBookingId().equals(id)) {
                b.setStatus(newStatus);
                break;
            }
        }
        DataManager.saveAllBookings(bookings);
        loadAllBookings();
    }

    private void applyDiscount() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking first.");
            return;
        }
        String input = JOptionPane.showInputDialog(this, "Enter discount percentage (0 - 100):");
        if (input == null || input.trim().isEmpty()) return;

        try {
            double discount = Double.parseDouble(input.trim());
            if (discount < 0 || discount > 100) {
                JOptionPane.showMessageDialog(this, "Discount must be between 0 and 100.");
                return;
            }
            String id = (String) tableModel.getValueAt(row, 0);
            List<Booking> bookings = DataManager.loadBookings();
            for (Booking b : bookings) {
                if (b.getBookingId().equals(id)) {
                    b.setDiscountPercent(discount);
                    break;
                }
            }
            DataManager.saveAllBookings(bookings);
            loadAllBookings();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Please enter a valid number.");
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a booking to delete.");
            return;
        }
        String id = (String) tableModel.getValueAt(row, 0);
        List<Booking> bookings = DataManager.loadBookings();
        bookings.removeIf(b -> b.getBookingId().equals(id));
        DataManager.saveAllBookings(bookings);
        loadAllBookings();
    }
}
