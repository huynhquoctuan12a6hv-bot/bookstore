package bookstore;

import java.util.UUID;

import org.springframework.data.repository.CrudRepository;

public interface DeliveryRepository extends CrudRepository<Delivery, UUID> {
}