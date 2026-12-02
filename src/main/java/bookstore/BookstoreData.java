package bookstore;

import java.util.UUID;

import org.salespointframework.core.DataInitializer;
import org.salespointframework.inventory.UniqueInventory;
import org.salespointframework.inventory.UniqueInventoryItem;
import org.salespointframework.quantity.Quantity;
import org.salespointframework.useraccount.Password.UnencryptedPassword;
import org.salespointframework.useraccount.UserAccountManagement;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
public class BookstoreData implements DataInitializer {

    static final String GUEST = "bookstore-guest";

    private final BookCatalog books;
    private final UniqueInventory<UniqueInventoryItem> inventory;
    private final UserAccountManagement users;

    public BookstoreData(
            BookCatalog books,
            UniqueInventory<UniqueInventoryItem> inventory,
            UserAccountManagement users) {
        this.books = books;
        this.inventory = inventory;
        this.users = users;
    }

    @Override
    @Transactional
    public void initialize() {
        if (users.findByUsername(GUEST).isEmpty()) {
            users.create(
                GUEST,
                UnencryptedPassword.of(UUID.randomUUID().toString())
            );
        }

        addBookIfMissing("Conan", "TH", 179_000, 6);
        addBookIfMissing("Doraemon", "Fujiko F. Fujio", 35_000, 10);
        addBookIfMissing("One Piece", "Eiichiro Oda", 45_000, 8);
        addBookIfMissing("Dragon Ball", "Akira Toriyama", 42_000, 7);
        addBookIfMissing("Naruto", "Masashi Kishimoto", 40_000, 9);
    }

    private void addBookIfMissing(String title, String author, long price, int stock) {
        boolean exists = books.findAll().stream()
            .anyMatch(book -> book.getName().equalsIgnoreCase(title));

        if (exists) {
            return;
        }

        Book book = books.save(new Book(title, author, price));
        inventory.save(new UniqueInventoryItem(book, Quantity.of(stock)));
    }
}