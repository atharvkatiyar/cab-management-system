package cabmanagement;

public class Driver extends User {

    private static final long serialVersionUID = 2L;

    private String driverId;
    private String licenseNumber;

    public Driver(String driverId, String name, String phone, String email, String licenseNumber) {
        super(name, phone, email);
        this.driverId = driverId;
        this.licenseNumber = licenseNumber;
    }

    public String getDriverId() {
        return driverId;
    }

    public void setDriverId(String driverId) {
        this.driverId = driverId;
    }

    public String getLicenseNumber() {
        return licenseNumber;
    }

    public void setLicenseNumber(String licenseNumber) {
        this.licenseNumber = licenseNumber;
    }

    @Override
    public String getRole() {
        return "Driver";
    }

    @Override
    public String toString() {
        return driverId + " - " + getName();
    }
}
