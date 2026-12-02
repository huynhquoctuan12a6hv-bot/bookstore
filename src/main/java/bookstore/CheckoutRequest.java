package bookstore;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

record CheckoutRequest(
    @NotBlank @Size(max = 100) String customer,
    @NotBlank @Pattern(regexp = "0[0-9]{9}") String phone,
    @NotBlank @Size(max = 250) String address,
    @NotNull UUID requestId,
    @NotNull @Size(min = 1, max = 50) List<@NotNull @Valid Item> items
) {
    record Item(
        @NotNull UUID bookId,
        @NotNull @Positive @Max(1000) Integer quantity
    ) {}
}