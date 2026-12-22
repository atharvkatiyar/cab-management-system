package cabmanagement;

import java.io.Serializable;

public class Cab implements Serializable {

    private static final long serialVersionUID = 2L;

    private int cabId;
    private String cabNumber;
    private String cabType;
    private String status;
    private String assignedDriverId;

    public Cab(int cabId, String cabNumber, String cabType, String status) {
        this(cabId, cabNumber, cabType, status, null);
    }

    public Cab(int cabId, String cabNumber, String cabType, String status, String assignedDriverId) {
        this.cabId = cabId;
        this.cabNumber = cabNumber;
        this.cabType = cabType;
        this.status = status;
        this.assignedDriverId = (assignedDriverId == null || assignedDriverId.isBlank()) ? null : assignedDriverId;
    }

    public int getCabId() {
        return cabId;
    }

    public void setCabId(int cabId) {
        this.cabId = cabId;
    }

    public String getCabNumber() {
        return cabNumber;
    }

    public void setCabNumber(String cabNumber) {
        this.cabNumber = cabNumber;
    }

    public String getCabType() {
        return cabType;
    }

    public void setCabType(String cabType) {
        this.cabType = cabType;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getAssignedDriverId() {
        return assignedDriverId;
    }

    public void setAssignedDriverId(String assignedDriverId) {
        this.assignedDriverId = (assignedDriverId == null || assignedDriverId.isBlank()) ? null : assignedDriverId;
    }

    public boolean isAvailable() {
        return "Available".equalsIgnoreCase(status);
    }

    @Override
    public String toString() {
        return "Cab #" + cabId + " - " + cabNumber + " (" + cabType + ")";
    }
}
