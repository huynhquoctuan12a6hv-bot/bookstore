package bookstore;

import jakarta.persistence.Entity;
import org.javamoney.moneta.Money;
import org.salespointframework.catalog.Product;

@Entity
public class Book extends Product {

    private String author;

    protected Book() {
    }

    public Book(String title, String author, long price) {
        super(title, Money.of(price, "VND"));
        this.author = author;
    }

    public String getAuthor() {
        return author;
    }
}