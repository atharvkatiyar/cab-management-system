package cabmanagement;

public class Customer extends User {

    private static final long serialVersionUID = 2L;

    private String customerId;

    public Customer(String customerId, String name, String phone, String email) {
        super(name, phone, email);
        this.customerId = customerId;
    }

    public String getCustomerId() {
        return customerId;
    }

    public void setCustomerId(String customerId) {
        this.customerId = customerId;
    }

    @Override
    public String getRole() {
        return "Customer";
    }

    @Override
    public String toString() {
        return customerId + " - " + getName();
    }
}
