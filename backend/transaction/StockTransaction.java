package backend.transaction;

import java.time.LocalDateTime;

/** A single buy or sell action recorded by the system. */
public record StockTransaction(
    String cropName,
    TransactionType type,
    int quantity,
    double unitPrice,
    LocalDateTime recordedAt
) {
    public StockTransaction {
        if (cropName == null || cropName.isBlank()) {
            throw new IllegalArgumentException("Crop name is required.");
        }
        if (type == null) {
            throw new IllegalArgumentException("Transaction type is required.");
        }
        if (quantity <= 0) {
            throw new IllegalArgumentException("Quantity must be greater than zero.");
        }
        if (unitPrice < 0) {
            throw new IllegalArgumentException("Unit price cannot be negative.");
        }
        if (recordedAt == null) {
            throw new IllegalArgumentException("Transaction date is required.");
        }
    }

    public double getTotalAmount() {
        return quantity * unitPrice;
    }
}
