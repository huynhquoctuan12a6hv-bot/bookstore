package bookstore;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Delivery {

    @Id
    private UUID requestId;

    private String orderId;
    private long total;
    private String customer;
    private String phone;
    private String address;

    @Column(length = 4096)
    private String orderedItems;

    protected Delivery() {
    }

    Delivery(UUID requestId, String orderId, long total, String customer,
             String phone, String address, String orderedItems) {
        this.requestId = requestId;
        this.orderId = orderId;
        this.total = total;
        this.customer = customer;
        this.phone = phone;
        this.address = address;
        this.orderedItems = orderedItems;
    }

    boolean matches(String customer, String phone, String address,
                    String orderedItems) {
        return this.customer.equals(customer)
            && this.phone.equals(phone)
            && this.address.equals(address)
            && this.orderedItems.equals(orderedItems);
    }

    String orderId() {
        return orderId;
    }

    long total() {
        return total;
    }
}