package cabmanagement;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public class Booking implements Serializable {

    private static final long serialVersionUID = 2L;
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm");

    public enum BookingStatus {
        BOOKED, IN_PROGRESS, COMPLETED, CANCELLED
    }

    private String bookingId;
    private Customer customer;
    private Cab cab;
    private String assignedDriverId;
    private String assignedDriverName;
    private String pickupLocation;
    private String dropLocation;
    private double distanceKm;
    private double fare;
    private BookingStatus status;
    private String createdAt;

    public Booking(String bookingId, Customer customer, Cab cab,
                   String assignedDriverId, String assignedDriverName,
                   String pickupLocation, String dropLocation,
                   double distanceKm, double fare) {
        this.bookingId = bookingId;
        this.customer = customer;
        this.cab = cab;
        this.assignedDriverId = assignedDriverId;
        this.assignedDriverName = assignedDriverName;
        this.pickupLocation = pickupLocation;
        this.dropLocation = dropLocation;
        this.distanceKm = distanceKm;
        this.fare = fare;
        this.status = BookingStatus.BOOKED;
        this.createdAt = LocalDateTime.now().format(FORMATTER);
    }

    public String getBookingId() {
        return bookingId;
    }

    public void setBookingId(String bookingId) {
        this.bookingId = bookingId;
    }

    public Customer getCustomer() {
        return customer;
    }

    public Cab getCab() {
        return cab;
    }

    public String getAssignedDriverId() {
        return assignedDriverId;
    }

    public String getAssignedDriverName() {
        return (assignedDriverName == null || assignedDriverName.isBlank()) ? "Unassigned" : assignedDriverName;
    }

    public String getPickupLocation() {
        return pickupLocation;
    }

    public String getDropLocation() {
        return dropLocation;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getFare() {
        return fare;
    }

    public BookingStatus getStatus() {
        return status;
    }

    public void setStatus(BookingStatus status) {
        this.status = status;
    }

    public String getCreatedAt() {
        return createdAt;
    }

    public boolean isActive() {
        return status == BookingStatus.BOOKED || status == BookingStatus.IN_PROGRESS;
    }

    @Override
    public String toString() {
        return "Booking ID: " + bookingId
                + " | Customer: " + customer.getName()
                + " | Cab: " + cab.getCabNumber() + " (" + cab.getCabType() + ")"
                + " | Distance: " + String.format("%.1f", distanceKm) + " km"
                + " | Fare: \u20B9" + String.format("%.2f", fare)
                + " | Status: " + status;
    }
}
