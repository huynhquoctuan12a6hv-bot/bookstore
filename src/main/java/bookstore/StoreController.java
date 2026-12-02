package bookstore;

import java.util.List;
import java.util.Map;

import jakarta.validation.Valid;

import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
public class StoreController {

    private final BookCatalog books;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final CheckoutService checkout;

    public StoreController(
            BookCatalog books,
            UniqueInventory<UniqueInventoryItem> inventory,
            CheckoutService checkout) {
        this.books = books;
        this.inventory = inventory;
        this.checkout = checkout;
    }

    @GetMapping("/api/books")
    public List<BookView> listBooks() {
        return books.findAll().stream()
            .map(book -> new BookView(
                book.getId().toString(),
                book.getName(),
                book.getAuthor(),
                book.getPrice().getNumber().longValueExact(),
                inventory.findByProduct(book)
                    .map(item -> item.getQuantity().getAmount().intValueExact())
                    .orElse(0)
            ))
            .toList();
    }

    @GetMapping("/api/csrf")
    public Map<String, String> csrf(CsrfToken token) {
        return Map.of(
            "headerName", token.getHeaderName(),
            "token", token.getToken()
        );
    }

    @PostMapping("/api/orders")
    public synchronized ResponseEntity<OrderView> place(
            @Valid @RequestBody CheckoutRequest request) {
        var receipt = checkout.place(request);
        var status = receipt.created() ? HttpStatus.CREATED : HttpStatus.OK;

        return ResponseEntity.status(status)
            .body(new OrderView(receipt.id(), receipt.total()));
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<Map<String, String>> checkoutError(
            ResponseStatusException error) {
        return ResponseEntity.status(error.getStatusCode())
            .body(Map.of("error", error.getReason()));
    }

    @ExceptionHandler({
        MethodArgumentNotValidException.class,
        HttpMessageNotReadableException.class
    })
    public ResponseEntity<Map<String, String>> invalidRequest() {
        return ResponseEntity.badRequest().body(Map.of(
            "error", "Vui lòng kiểm tra thông tin giao hàng và giỏ hàng."
        ));
    }

    public record BookView(
        String id, String title, String author, long price, int stock
    ) {}

    public record OrderView(String id, long total) {}
}