package bookstore;

import java.util.TreeMap;
import java.util.UUID;

import org.salespointframework.catalog.Product.ProductIdentifier;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.order.Cart;
import org.salespointframework.order.Order;
import org.salespointframework.order.OrderManagement;
import org.salespointframework.payment.Cash;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

@Service
class CheckoutService {

    private final BookCatalog books;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final UserAccountManagement users;
    private final OrderManagement<Order> orders;
    private final DeliveryRepository deliveries;

    CheckoutService(BookCatalog books,
                    UniqueInventory<UniqueInventoryItem> inventory,
                    UserAccountManagement users,
                    OrderManagement<Order> orders,
                    DeliveryRepository deliveries) {
        this.books = books;
        this.inventory = inventory;
        this.users = users;
        this.orders = orders;
        this.deliveries = deliveries;
    }

    @Transactional
    public Receipt place(CheckoutRequest request) {
        String customer = request.customer().strip();
        String address = request.address().strip();

        if (customer.length() < 2 || address.length() < 8) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                "Vui lòng kiểm tra họ tên và địa chỉ."
            );
        }

        var quantities = new TreeMap<UUID, Integer>();

        for (var item : request.items()) {
            if (quantities.putIfAbsent(item.bookId(), item.quantity()) != null) {
                throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sách bị trùng trong giỏ hàng."
                );
            }
        }

        String items = quantities.toString();
        var duplicate = deliveries.findById(request.requestId());

        if (duplicate.isPresent()) {
            Delivery existing = duplicate.get();

            if (!existing.matches(customer, request.phone(), address, items)) {
                throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Mã yêu cầu đã dùng cho đơn khác."
                );
            }

            return new Receipt(existing.orderId(), existing.total(), false);
        }

        var cart = new Cart();

        for (var entry : quantities.entrySet()) {
            Book book = books.findById(ProductIdentifier.of(entry.getKey().toString()))
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Sách không tồn tại."
                ));

            Quantity amount = Quantity.of(entry.getValue().longValue());

            var stock = inventory.findByProduct(book)
                .filter(item -> item.hasSufficientQuantity(amount))
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Không đủ tồn kho cho sách “" + book.getName() + "”."
                ));

            cart.addOrUpdateItem(book, amount);
            inventory.save(stock.decreaseQuantity(amount));
        }

        var guest = users.findByUsername(BookstoreData.GUEST).orElseThrow();
        Order order = cart.createOrderFor(guest.getId());
        order.setPaymentMethod(Cash.CASH);
        orders.save(order);

        String id = order.getId().toString();

        // Giỏ đã xác thực có giá bằng VND.
        long total = cart.getPrice().getNumber().longValueExact();

        deliveries.save(new Delivery(
            request.requestId(),
            id,
            total,
            customer,
            request.phone(),
            address,
            items
        ));

        return new Receipt(id, total, true);
    }

    record Receipt(String id, long total, boolean created) {}
}