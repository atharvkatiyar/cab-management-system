package cabmanagement;

import java.io.*;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class DataManager {

    public static final String DEFAULT_DB_PATH = "data/cab_data.obj";

    private static final List<Customer> customers = new ArrayList<>();
    private static final List<Driver> drivers = new ArrayList<>();
    private static final List<Cab> cabs = new ArrayList<>();
    private static final List<Booking> bookings = new ArrayList<>();

    private static final Pattern ID_PATTERN = Pattern.compile("([A-Za-z]+)(\\d+)");
    private static boolean initialized = false;

    private DataManager() {
    }

    public static synchronized void initialize() {
        if (initialized) {
            return;
        }
        File file = new File(DEFAULT_DB_PATH);
        if (file.exists()) {
            try {
                loadDatabase(DEFAULT_DB_PATH);
                initialized = true;
                return;
            } catch (Exception ex) {
                System.err.println("Failed to load existing database (" + ex.getMessage() + "). Seeding fresh demo data.");
            }
        }
        seedDemoData();
        initialized = true;
        trySaveSilently();
    }

    public static synchronized void seedDemoData() {
        customers.clear();
        drivers.clear();
        cabs.clear();
        bookings.clear();

        Customer c1 = new Customer("C001", "Aarav Sharma", "9876543210", "aarav.sharma@example.com");
        Customer c2 = new Customer("C002", "Meera Nair", "9812345678", "meera.nair@example.com");
        customers.add(c1);
        customers.add(c2);

        Driver d1 = new Driver("D001", "Vikram Singh", "9765432109", "vikram.singh@example.com", "RJ14 20210045210");
        Driver d2 = new Driver("D002", "Rohan Verma", "9654321098", "rohan.verma@example.com", "RJ14 20200018742");
        drivers.add(d1);
        drivers.add(d2);

        Cab cab1 = new Cab(1, "RJ14 TA 4821", "Sedan", "Busy", d1.getDriverId());
        Cab cab2 = new Cab(2, "RJ14 TB 1904", "Mini", "Available", d2.getDriverId());
        Cab cab3 = new Cab(3, "RJ14 TC 7750", "SUV", "Available", d1.getDriverId());
        cabs.add(cab1);
        cabs.add(cab2);
        cabs.add(cab3);

        Booking sampleActive = new Booking(
                "B001",
                c1,
                cab1,
                d1.getDriverId(),
                d1.getName(),
                "MUJ Campus Gate 1",
                "Jaipur Junction",
                28.0,
                calculateFare("Sedan", 28.0)
        );
        bookings.add(sampleActive);

        Booking sampleCompleted = new Booking(
                "B002",
                c2,
                cab2,
                d2.getDriverId(),
                d2.getName(),
                "Vaishali Nagar",
                "Jaipur Airport",
                14.0,
                calculateFare("Mini", 14.0)
        );
        sampleCompleted.setStatus(Booking.BookingStatus.COMPLETED);
        bookings.add(sampleCompleted);
    }

    public static double getBaseFare(String cabType) {
        if ("Sedan".equalsIgnoreCase(cabType)) {
            return 80.0;
        } else if ("SUV".equalsIgnoreCase(cabType)) {
            return 120.0;
        }
        return 50.0;
    }

    public static double getRatePerKm(String cabType) {
        if ("Sedan".equalsIgnoreCase(cabType)) {
            return 18.0;
        } else if ("SUV".equalsIgnoreCase(cabType)) {
            return 24.0;
        }
        return 12.0;
    }

    public static double calculateFare(String cabType, double distanceKm) {
        double safeDistance = Math.max(0.0, distanceKm);
        return getBaseFare(cabType) + (safeDistance * getRatePerKm(cabType));
    }

    public static synchronized List<Customer> getCustomers() {
        return new ArrayList<>(customers);
    }

    public static synchronized List<Driver> getDrivers() {
        return new ArrayList<>(drivers);
    }

    public static synchronized List<Cab> getCabs() {
        return new ArrayList<>(cabs);
    }

    public static synchronized List<Booking> getBookings() {
        return new ArrayList<>(bookings);
    }

    public static synchronized Customer getCustomer(int index) {
        if (index >= 0 && index < customers.size()) {
            return customers.get(index);
        }
        return null;
    }

    public static synchronized Driver getDriver(int index) {
        if (index >= 0 && index < drivers.size()) {
            return drivers.get(index);
        }
        return null;
    }

    public static synchronized Cab getCab(int index) {
        if (index >= 0 && index < cabs.size()) {
            return cabs.get(index);
        }
        return null;
    }

    public static synchronized Booking getBooking(int index) {
        if (index >= 0 && index < bookings.size()) {
            return bookings.get(index);
        }
        return null;
    }

    public static synchronized int getCustomerCount() {
        return customers.size();
    }

    public static synchronized int getDriverCount() {
        return drivers.size();
    }

    public static synchronized int getCabCount() {
        return cabs.size();
    }

    public static synchronized int getAvailableCabCount() {
        int count = 0;
        for (Cab cab : cabs) {
            if (cab.isAvailable()) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int getBookingCount() {
        return bookings.size();
    }

    public static synchronized int getActiveBookingCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.isActive()) {
                count++;
            }
        }
        return count;
    }

    public static synchronized int getCompletedBookingCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.getStatus() == Booking.BookingStatus.COMPLETED) {
                count++;
            }
        }
        return count;
    }

    public static synchronized double getTotalCompletedEarnings() {
        double total = 0.0;
        for (Booking b : bookings) {
            if (b.getStatus() == Booking.BookingStatus.COMPLETED) {
                total += b.getFare();
            }
        }
        return total;
    }

    public static synchronized Customer findCustomerById(String customerId) {
        if (customerId == null) {
            return null;
        }
        for (Customer c : customers) {
            if (customerId.equals(c.getCustomerId())) {
                return c;
            }
        }
        return null;
    }

    public static synchronized int findCustomerIndexById(String customerId) {
        if (customerId == null) {
            return -1;
        }
        for (int i = 0; i < customers.size(); i++) {
            if (customerId.equals(customers.get(i).getCustomerId())) {
                return i;
            }
        }
        return -1;
    }

    public static synchronized Driver findDriverById(String driverId) {
        if (driverId == null) {
            return null;
        }
        for (Driver d : drivers) {
            if (driverId.equals(d.getDriverId())) {
                return d;
            }
        }
        return null;
    }

    public static synchronized int findDriverIndexById(String driverId) {
        if (driverId == null) {
            return -1;
        }
        for (int i = 0; i < drivers.size(); i++) {
            if (driverId.equals(drivers.get(i).getDriverId())) {
                return i;
            }
        }
        return -1;
    }

    public static synchronized String getDriverDisplayName(String driverId) {
        Driver d = findDriverById(driverId);
        return (d == null) ? "Unassigned" : d.getName();
    }

    public static synchronized Cab findCabById(int cabId) {
        for (Cab c : cabs) {
            if (c.getCabId() == cabId) {
                return c;
            }
        }
        return null;
    }

    public static synchronized int findCabIndexById(int cabId) {
        for (int i = 0; i < cabs.size(); i++) {
            if (cabs.get(i).getCabId() == cabId) {
                return i;
            }
        }
        return -1;
    }

    public static synchronized Booking findBookingById(String bookingId) {
        if (bookingId == null) {
            return null;
        }
        for (Booking b : bookings) {
            if (bookingId.equals(b.getBookingId())) {
                return b;
            }
        }
        return null;
    }

    public static synchronized boolean isCustomerInActiveBooking(String customerId) {
        if (customerId == null) {
            return false;
        }
        for (Booking b : bookings) {
            if (b.isActive() && customerId.equals(b.getCustomer().getCustomerId())) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean isCabInActiveBooking(int cabId) {
        for (Booking b : bookings) {
            if (b.isActive() && b.getCab().getCabId() == cabId) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean isDriverInActiveBooking(String driverId) {
        if (driverId == null) {
            return false;
        }
        for (Booking b : bookings) {
            if (b.isActive() && driverId.equals(b.getAssignedDriverId())) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean hasDuplicateCabNumber(String cabNumber, int excludeCabId) {
        String normalized = normalizeKey(cabNumber);
        for (Cab cab : cabs) {
            if (cab.getCabId() != excludeCabId && normalizeKey(cab.getCabNumber()).equals(normalized)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean hasDuplicateCustomerEmailOrPhone(String email, String phone, String excludeId) {
        for (Customer c : customers) {
            if (c.getCustomerId().equals(excludeId)) {
                continue;
            }
            if (c.getEmail().equalsIgnoreCase(email) || c.getPhone().equals(phone)) {
                return true;
            }
        }
        return false;
    }

    public static synchronized boolean hasDuplicateDriverContactOrLicense(String email, String phone, String license, String excludeId) {
        String normLicense = normalizeKey(license);
        for (Driver d : drivers) {
            if (d.getDriverId().equals(excludeId)) {
                continue;
            }
            if (d.getEmail().equalsIgnoreCase(email)
                    || d.getPhone().equals(phone)
                    || normalizeKey(d.getLicenseNumber()).equals(normLicense)) {
                return true;
            }
        }
        return false;
    }

    public static String normalizeKey(String value) {
        return value == null ? "" : value.replaceAll("[\\s-]+", "").toUpperCase();
    }

    private static int extractNextSuffix(String prefix, List<?> list) {
        int max = 0;
        for (Object obj : list) {
            String id;
            if (obj instanceof Customer c) {
                id = c.getCustomerId();
            } else if (obj instanceof Driver d) {
                id = d.getDriverId();
            } else if (obj instanceof Booking b) {
                id = b.getBookingId();
            } else {
                continue;
            }
            if (id != null && id.startsWith(prefix)) {
                Matcher m = ID_PATTERN.matcher(id);
                if (m.matches() && m.group(1).equalsIgnoreCase(prefix)) {
                    try {
                        int num = Integer.parseInt(m.group(2));
                        if (num > max) {
                            max = num;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        return max + 1;
    }

    public static synchronized String generateNextCustomerId() {
        return String.format("C%03d", extractNextSuffix("C", customers));
    }

    public static synchronized String generateNextDriverId() {
        return String.format("D%03d", extractNextSuffix("D", drivers));
    }

    public static synchronized String generateNextBookingId() {
        return String.format("B%03d", extractNextSuffix("B", bookings));
    }

    public static synchronized int generateNextCabId() {
        int max = 0;
        for (Cab cab : cabs) {
            if (cab.getCabId() > max) {
                max = cab.getCabId();
            }
        }
        return max + 1;
    }

    public static synchronized void addCustomer(Customer customer) {
        customers.add(customer);
    }

    public static synchronized void updateCustomer(int index, Customer customer) {
        if (index >= 0 && index < customers.size()) {
            customers.set(index, customer);
        }
    }

    public static synchronized void deleteCustomer(int index) {
        if (index >= 0 && index < customers.size()) {
            customers.remove(index);
        }
    }

    public static synchronized void addDriver(Driver driver) {
        drivers.add(driver);
    }

    public static synchronized void updateDriver(int index, Driver driver) {
        if (index >= 0 && index < drivers.size()) {
            drivers.set(index, driver);
        }
    }

    public static synchronized void deleteDriver(int index) {
        if (index >= 0 && index < drivers.size()) {
            Driver removed = drivers.remove(index);
            for (Cab cab : cabs) {
                if (removed.getDriverId().equals(cab.getAssignedDriverId())) {
                    cab.setAssignedDriverId(null);
                }
            }
        }
    }

    public static synchronized void addCab(Cab cab) {
        cabs.add(cab);
    }

    public static synchronized void updateCab(int index, Cab cab) {
        if (index >= 0 && index < cabs.size()) {
            cabs.set(index, cab);
        }
    }

    public static synchronized void deleteCab(int index) {
        if (index >= 0 && index < cabs.size()) {
            cabs.remove(index);
        }
    }

    public static synchronized void addBooking(Booking booking) {
        bookings.add(booking);
    }

    public static synchronized boolean updateBookingStatus(String bookingId, Booking.BookingStatus newStatus) {
        Booking booking = findBookingById(bookingId);
        if (booking == null) {
            return false;
        }
        booking.setStatus(newStatus);
        if (newStatus == Booking.BookingStatus.COMPLETED || newStatus == Booking.BookingStatus.CANCELLED) {
            Cab cab = findCabById(booking.getCab().getCabId());
            if (cab != null) {
                cab.setStatus("Available");
            }
        } else if (newStatus == Booking.BookingStatus.IN_PROGRESS || newStatus == Booking.BookingStatus.BOOKED) {
            Cab cab = findCabById(booking.getCab().getCabId());
            if (cab != null) {
                cab.setStatus("Busy");
            }
        }
        return true;
    }

    public static synchronized void saveDatabase() throws IOException {
        saveDatabase(DEFAULT_DB_PATH);
    }

    public static synchronized void saveDatabase(String filePath) throws IOException {
        File file = new File(filePath);
        File parent = file.getParentFile();
        if (parent != null && !parent.exists()) {
            parent.mkdirs();
        }
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(file))) {
            oos.writeObject(new ArrayList<>(customers));
            oos.writeObject(new ArrayList<>(drivers));
            oos.writeObject(new ArrayList<>(cabs));
            oos.writeObject(new ArrayList<>(bookings));
        }
    }

    public static void trySaveSilently() {
        try {
            saveDatabase();
        } catch (IOException ex) {
            System.err.println("Auto-save failed: " + ex.getMessage());
        }
    }

    public static synchronized void loadDatabase() throws IOException, ClassNotFoundException {
        loadDatabase(DEFAULT_DB_PATH);
    }

    @SuppressWarnings("unchecked")
    public static synchronized void loadDatabase(String filePath) throws IOException, ClassNotFoundException {
        File file = new File(filePath);
        if (!file.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            List<Customer> loadedCustomers = (List<Customer>) ois.readObject();
            List<Driver> loadedDrivers = (List<Driver>) ois.readObject();
            List<Cab> loadedCabs = (List<Cab>) ois.readObject();
            List<Booking> loadedBookings = (List<Booking>) ois.readObject();

            customers.clear();
            drivers.clear();
            cabs.clear();
            bookings.clear();

            customers.addAll(loadedCustomers);
            drivers.addAll(loadedDrivers);
            cabs.addAll(loadedCabs);
            bookings.addAll(loadedBookings);
        }
    }
}
