public class Booking {
    private String bookingId;
    private String username;
    private String packageName;
    private int guests;
    private double baseCost;
    private double discountPercent;
    private double finalCost;
    private String paymentMethod;
    private String status;

    public Booking(String bookingId, String username, String packageName, int guests,
                   double baseCost, double discountPercent, String paymentMethod, String status) {
        this.bookingId = bookingId;
        this.username = username;
        this.packageName = packageName;
        this.guests = guests;
        this.baseCost = baseCost;
        this.discountPercent = discountPercent;
        this.finalCost = baseCost - (baseCost * discountPercent / 100.0);
        this.paymentMethod = paymentMethod;
        this.status = status;
    }

    public String getBookingId() {
        return bookingId;
    }
    public String getUsername() {
        return username;
    }
    public String getPackageName() {
        return packageName;
    }
    public int getGuests() {
        return guests;
    }
    public double getBaseCost() {
        return baseCost;
    }
    public double getDiscountPercent() {
        return discountPercent;
    }
    public double getFinalCost() {
        return finalCost;
    }
    public String getPaymentMethod() {
        return paymentMethod;
    }
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public void setDiscountPercent(double discountPercent) {
        this.discountPercent = discountPercent;
        this.finalCost = baseCost - (baseCost * discountPercent / 100.0);
    }

    public String toFileString() {
        return "BOOKING|" + bookingId + "|" + username + "|" + packageName + "|" + guests + "|"
                + baseCost + "|" + discountPercent + "|" + finalCost + "|" + paymentMethod + "|" + status;
    }
}
